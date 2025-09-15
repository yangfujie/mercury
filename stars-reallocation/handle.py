# -*- coding:utf-8 -*-
from gevent import monkey
monkey.patch_all()

import requests
import yaml
import json
import utils
import logging
from functools import reduce
from decimal import *
from orm import *
import grequests

class CalcException(Exception): # 继承异常类
    def __init__(self, error):
        Exception.__init__(self, error)

# 存储基本usd/dai，其他u一定包含这个
counter_tokens = ["usd", "dai"]


def read_yaml(path):
    with open(path, 'r', encoding='utf8') as f:
        return yaml.safe_load(f.read())


def format_addr(addr):
    if addr.startswith('0x'):
        return addr.lower()
    else:
        return ('0x' + addr).lower()


def format_currency_name(currency_name_set, name):
    for k in currency_name_set:
        if name.lower().find(k) >= 0:
            return True, k

    return False, name.lower()

# 注意：存储的key只是按照一定的规则（len降序），方便读取，具体解析的时候需要按照base，counter区分出来，以便和数据库查找对应
def split_strategy_key(key):
    key_list = key.split('_')

    if len(key_list) == 3:  # 单币
        return key_list[0], key_list[1], key_list[2], ''
    else:
        base_token = counter_token = ""
        for counter in counter_tokens:
            if counter in key_list[2]:
                counter_token = key_list[2]
                base_token = key_list[3]
            elif counter in key_list[3]:
                counter_token = key_list[3]
                base_token = key_list[2]

        return key_list[0], key_list[1], base_token, counter_token

class Project:
    def __init__(self, chain, name, url):
        self.chain = chain
        self.name = name
        self.url = url


def get_info(res, url):
    if not res:
        raise (CalcException('connection error in accessing url: %s'%url))
    else:
        # res = requests.get(self.url)
        if res.status_code != 200:
            raise (CalcException('connection error in accessing url: %s, status_code: %s' %(url, res.status_code)))

        e = json.loads(str(res.content, 'utf-8'))
        if e.get("code", 0) != 200:
            raise (CalcException('connection error in accessing url: %s : code : %s msg: %s' % \
                                                                   (url, e.get("code", 0), e.get("message", ""))))

        return e['data']


def err_handler(request, exception):
    raise (exception)


def parall_requests(projects):
    req_list = [grequests.get(p.url, timeout=30) for p in projects]
    respens_list = grequests.map(req_list, exception_handler=err_handler)
    return [get_info(r, projects[i].url) for i, r in enumerate(respens_list)]


def filter_params_by_strategy(strategy_addresses, daily_reward, apr, tvl):
    daily_reward_new = {}
    apr_new = {}
    tvl_new = {}
    for key in strategy_addresses:
        if key in daily_reward:
            daily_reward_new[key] = daily_reward.get(key)
        if key in apr:
            apr_new[key] = apr.get(key)
        if key in tvl:
            tvl_new[key] = tvl.get(key)
    return daily_reward_new, apr_new, tvl_new


def generate_strategy_key(chain, project, currencies):
    if len(currencies) == 1:  # 单币
        return "{}_{}_{}".format(chain, project, '_'.join(currencies))
    elif len(currencies) == 2:  # 双币
        base_token = currencies[0]
        counter_token = currencies[1]

        for counter in counter_tokens:
            if counter in currencies[0]:
                counter_token = currencies[0]
                base_token = currencies[1]
            elif counter in currencies[1]:
                counter_token = currencies[1]
                base_token = currencies[0]

    return "{}_{}_{}_{}".format(chain, project, base_token, counter_token)


def get_project_info(conf, session, currency_names):
    # 获取apr等信息
    projects = [Project(p['chain'], p['name'], p['url']) for p in conf['project']]

    apr = {}
    price = {}
    daily_reward = {}
    tvl = {}

    for i, info in enumerate(parall_requests(projects)):
        p = projects[i]
        for pool in info:
            for token in pool['rewardTokenList'] + pool['depositTokenList']:
                currency = find_currency_by_address(session, format_addr(token['tokenAddress']))
                if currency is not None and currency not in price:
                    price[currency] = Decimal(str(token['tokenPrice']))

                names = [format_currency_name(currency_names, c)[1] for c in pool['poolName'].split("/")]
                key = generate_strategy_key(p.chain, p.name, names)

                apr[key] = Decimal(str(pool['apr']))
                tvl[key] = Decimal(str(pool['tvl']))
                daily_reward[key] = reduce(lambda x, y: x + y,
                                           map(lambda t: Decimal(str(t['tokenPrice'])) * Decimal(str(t['dayAmount'])),
                                               pool['rewardTokenList']))

    logging.info("apr :{} ".format(apr))
    logging.info("price :{} ".format(price))
    logging.info("daily_reward :{} ".format(daily_reward))
    logging.info("tvl :{} ".format(tvl))

    return apr, price, daily_reward, tvl


def filter_aprs(apr, min_apr="0.18"):
    apr_new = {}
    for key, val in apr.items():
        if Decimal(val) < Decimal(min_apr):
            pass
        else:
            apr_new[key] = val
    return apr_new


def get_info_by_strategy_str(lp):
    data = lp.split('_')
    if len(data) < 3:
        return None, None
    elif len(data) == 3:
        return data, data[2], None
    else:
        return data, data[2], data[3]


"""
此策略对于单稳定币的情况符合预期，对于多稳定币的情况，可能求出的解不是最优
"""


def calc_invest(balance_info_dict, price_dict, daily_reward_dict, apr_dict, tvl_dict, min_apr):
    invest_calc_result = {}
    final_apr = {}
    detla = Decimal("0.005")

    while True:
        lpKeys = [k for k in sorted(apr_dict, key=apr_dict.get, reverse=True)]
        if len(lpKeys) <= 0:
            break
        logging.info("lpKeys:{}".format(lpKeys))

        target_apr_down_limit = Decimal(min_apr)
        top = []
        apr1 = apr_dict[lpKeys[0]]
        for key in lpKeys:
            if abs(apr_dict[key] - apr1) < detla:
                top.append(key)
            else:
                target_apr_down_limit = apr_dict[key]
                break

        """如果只有top只有一个值，那么直接下降到排名第二的apr，如果top有多个，就每次进行小量尝试"""
        target_apr = max(target_apr_down_limit, apr1 - detla) if len(top) > 1 else target_apr_down_limit

        logging.info("len(top):{} target_apr:{}".format(len(top), target_apr))
        for key in top:
            filled, vol, changes = fill_cap(key, daily_reward_dict, tvl_dict, balance_info_dict, price_dict,
                                            target_apr)
            logging.info("key:{} filled:{} vol:{} changes:{} ".format(key, filled, vol, changes))
            if key not in invest_calc_result:
                invest_calc_result[key] = {}

            for k, v in changes.items():
                if k not in invest_calc_result[key]:
                    invest_calc_result[key][k] = Decimal(0)

                invest_calc_result[key][k] += v * -1
                balance_info_dict[k] += v

            tvl_dict[key] += vol
            apr_dict[key] = daily_reward_dict[key] * 365 / tvl_dict[key]
            logging.info("tvl:{}, reward:{}".format(tvl_dict[key], daily_reward_dict[key]))

            if len(changes) > 0:
                final_apr[key] = apr_dict[key]

            # 说明没有对应资产了
            if not filled:
                lpKeys.remove(key)
                apr_dict.pop(key)

    for k in [key for key in invest_calc_result.keys()]:
        if len(invest_calc_result[k].keys()) == 0:
            invest_calc_result.pop(k)

    """
    这个时候如果有稳定币和非稳定币同时剩下了，我们要考虑进行调整，比如 bnb busd usdt btc，在上述运行完成后，剩下了busd btc，然而我们没有对应的投资标的
    那么我们这时候可以考虑用busd 替换已经确定的投资组合中的usdt，然后将usdt和btc进行组合，这种情况下，只要新增reward多于 下降的reward就可以
    """

    logging.info('invest info:{}'.format(json.dumps(invest_calc_result, cls=utils.DecimalEncoder)))

    return invest_calc_result, final_apr

#invested_list 每一项是一个dict ，dict里key 是strategy_key， value是两种币的投资额度，
#使用list而不是dict的原因是考虑到key重复时候，是需要回退两次交易的。
def invested_params(quantity, daily_reward_dict, apr_dict, tvl_dict, price_dict, invested_list):
    for invested_dict in invested_list:
        for strategy_key, strategy_value in invested_dict.items():
            if strategy_key not in daily_reward_dict :
                raise(CalcException("strategy_key not found in final daily_reward_dict: {}".format(strategy_key)))
            if strategy_key not in apr_dict :
                raise(CalcException("strategy_key not found in final apr_dict: {}".format(strategy_key)))
            if strategy_key not in tvl_dict :
                raise(CalcException("strategy_key not found in final tvl_dict: {}".format(strategy_key)))

            tvl_delta_list = []
            for token, amount in strategy_value.items():
                if token not in price_dict :
                    raise(CalcException("token not found in final price_dict: {}".format(strategy_key)))
                try:
                    amount = Decimal(amount)
                except :
                    raise(CalcException("amount not correct in rollback invested: {}".format(amount)))
                if amount < Decimal("0") :
                    raise(CalcException("amount not correct in rollback invested: {}".format(amount)))

                tvl_delta_list.append(amount * get_price(price_dict, token))
                if token not in quantity:
                    quantity[token] = amount
                else:
                    quantity[token] += amount

            tvl_delta = sum(tvl_delta_list)
            if tvl_dict[strategy_key] < tvl_delta:
                raise(CalcException("tvl_delta {} not correct in rollback invested on strategy_key: {}".format(tvl_delta, strategy_key)))

            tvl_dict[strategy_key] -= tvl_delta
            apr_dict[strategy_key] = daily_reward_dict[strategy_key] * 365 / tvl_dict[strategy_key]

    return quantity, apr_dict, tvl_dict

def get_balance(balance_dict, currency):
    if currency not in balance_dict:
        return Decimal(0)
    return Decimal(balance_dict[currency])


def get_price(price_dict, currency):
    if currency not in price_dict:
        return Decimal(0)

    return Decimal(price_dict[currency])


# 返回值 1. 是否填满了，2 填充量是多少 3.资产余额变化
def fill_cap(strategy, daily_reward_dict, tvl_dict, balance_dict, price_dict, target_apr):
    if target_apr == Decimal(0):
        cap = float("inf")
    else:
        cap = (daily_reward_dict[strategy] * Decimal(365) / target_apr - tvl_dict[strategy])
    data, c0, c1 = get_info_by_strategy_str(strategy)
    logging.info("in fill_cap cap/2:{} c0:{} c1:{}".format(cap / 2, c0, c1))
    if c0 is None:
        return False, 0, {}

    # 单币
    if c1 is None:
        if get_price(price_dict, c0) == Decimal(0):
            return False, 0, {}

        vol = min(cap / get_price(price_dict, c0), get_balance(balance_dict, c0))
        if vol <= 0:
            return False, 0, {}

        return cap == vol, vol, {c0: -1 * vol}

    # 双币
    vol = min(get_balance(balance_dict, c0) * get_price(price_dict, c0),
              get_balance(balance_dict, c1) * get_price(price_dict, c1), cap / 2)

    logging.info("vol of c0:{} vol of c1:{}".format(get_balance(balance_dict, c0) * get_price(price_dict, c0),
                                                    get_balance(balance_dict, c1) * get_price(price_dict, c1)))

    if vol <= 0:
        return False, 0, {}

    amount0 = vol / get_price(price_dict, c0)
    amount1 = vol / get_price(price_dict, c1)
    if amount0 > 0 and amount1 > 0:
        return abs(cap - vol * 2) < Decimal("0.001"), vol * 2, {c0: - amount0, c1: -amount1}

    return False, 0, {}


def format_currency_name(currency_name_set, name):
    for k in currency_name_set:
        if name.lower().find(k) >= 0:
            return True, k

    return False, name


def parse_filter_params(currency_names, params, field):
    # 解析params
    quantity = params.get(field)
    res = {}
    # 过滤
    for token in quantity:
        amount = quantity[token]
        _, currency = format_currency_name(currency_names, token)
        res[currency] = amount

    return res


# 配资计算器
def invest(conf, session, currencies, params):
    # 注意usdt与usd的区分，别弄混了
    currency_names = [k for k in sorted(currencies.keys(), key=len, reverse=True)]

    # 过滤参数:如果传入whETH/weWETH-直接存为eth
    quantity = parse_filter_params(currency_names, params, "quantity")

    minimum_apr = str(params.get("minimum_apr", '0.18'))

    invested = params.get("invested", {})

    apr, price, daily_reward, tvl = get_project_info(conf, session, currency_names)
    logging.info("apr before filter : {}".format(apr))

    if invested :
        quantity, apr, tvl = invested_params(quantity, daily_reward, apr, tvl, price, invested)
        logging.info("after rollback invested quantity:{} \n apr:{} \n tvl:{}". format(quantity, apr, tvl))
    
    apr = filter_aprs(apr, minimum_apr)

    logging.info("apr after filter by minimum_apr: {}".format(apr))
    # 直接取db true的策略
    strategy_addresses = []
    strategys = find_strategies_by_enable(session)

    for strategy in strategys:
        if strategy.currency1 is None:
            strategy_addresses.append(
                "{}_{}_{}".format(strategy.chain, strategy.project, strategy.currency0))
        else:
            strategy_addresses.append(
                "{}_{}_{}_{}".format(strategy.chain, strategy.project, strategy.currency0, strategy.currency1))

    # 根据策略过滤daily_reward, apr, tvl
    daily_reward, apr, tvl = filter_params_by_strategy(strategy_addresses, daily_reward, apr, tvl)

    logging.info("filter strategy address info:{}".format(strategy_addresses))
    logging.info("after filter strategy_addresses daily_reward:{} \n filter apr:{} \n filter tvl:{}". \
                 format(daily_reward, apr, tvl))
    logging.info("begin to calc_invest after filter strategy_addresses :{} ".format(strategy_addresses))

    old_apr = apr.copy()

    invest_result, apr = calc_invest(quantity, price, daily_reward, apr, tvl, minimum_apr)
    logging.info("invest_result :{} ".format(invest_result))

    return invest_result, old_apr, apr
