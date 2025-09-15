# -*- coding:utf-8 -*-
from gevent import monkey
monkey.patch_all()

import sys
sys.path.append('../')

import requests, pprint
import yaml
import json
import utils
import logging
from functools import reduce
from decimal import *
from orm import *
import grequests
from rebalance import *

pprint = pprint.PrettyPrinter(indent=4)

def get_main_info(re_balance_input_info, currencies):
    threshold_org = re_balance_input_info['threshold']
    vault_info_list = re_balance_input_info['vaultInfoList']

    # 整理出阈值，当前值 进行比较 {usdt:{bsc:{amount:"1", vaultAddress:""}}}
    threshold_info = {}
    account_info = {}
    strategy_addresses = {}

    currency_names = [k for k in sorted(currencies.keys(), key=len, reverse=True)]

    # 计算跨链的初始状态
    for vault in vault_info_list:
        (ok, currency) = format_currency_name(currency_names, vault['tokenSymbol'])
        if not ok:
            continue

        for chain in vault['activeAmount']:
            if currency not in account_info:
                account_info[currency] = {}

            amt_info = vault['activeAmount'][chain]
            if 'activeAmount' not in amt_info:
                amt_info['activeAmount'] = '0'

            if 'vaultAddress' not in amt_info:
                amt_info['vaultAddress'] = None

            account_info[currency][chain.lower()] = amt_info
            # 下面这个应该将Decimal里面转字串或直接加"
            account_info[currency][chain.lower()]['activeAmount'] = Decimal(
                str(account_info[currency][chain.lower()]['activeAmount']))
            account_info[currency][chain.lower()]['vault'] = account_info[currency][chain.lower()][
                'vaultAddress']

        for chain, proj_dict in vault['strategies'].items():
            for project, st_list in proj_dict.items():
                for st in st_list:
                    tokens = [format_currency_name(currency_names, c)[1] for c in st['tokenSymbol'].split('-')]
                    strategy_addresses[generate_strategy_key(chain.lower(), project.lower(), tokens)] = st[
                        'strategyAddress']
    print("++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++")
    print("account_info:")
    pprint.pprint(account_info)
    print("++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++")
    print("strategy_addresses:")
    pprint.pprint(strategy_addresses)
    print("++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++")

    #对于HBUSD 需要过滤为usd
    for key in list(account_info.keys()):
        if key.lower().endswith("usd"):
            logging.info("key:{} endwith usd".format(key))
            account_info["usd"] = account_info.pop(key)

    for threshold in threshold_org:
        (ok, currency) = format_currency_name(currency_names, threshold['tokenSymbol'])
        if ok:
            threshold_info[currency] = threshold['thresholdAmount']
    logging.info("get threshold info:{}".format(threshold_info))
    print("++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++")
    print("threshold_info:")
    pprint.pprint(threshold_info)
    print("++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++")

    # 比较阈值
    need_re_balance = False
    for currency in threshold_info:
        # 没有发现相关资产
        if currency not in account_info:
            continue

        total = Decimal(0)
        for item in account_info[currency].values():
            total += item['activeAmount']

        if Decimal(threshold_info[currency]) == Decimal(0):
            threshold_info[currency] = float("inf")

        need_re_balance = total >= Decimal(str(threshold_info[currency]))
        if need_re_balance:
            break

    # 没超过阈值
    if not need_re_balance:
        logging.info("not need_re_balance, maybe deposit amount not large enough")
        raise(ValueError("not need_re_balance, maybe deposit amount not large enough"))
		
    account_info = filter_account(currencies, account_info)
	
    return account_info, strategy_addresses

def calc_re_balance_params(conf, session, currencies, re_balance_input_info, account_info, strategy_addresses, apr, price, daily_reward, tvl):
    target_apr = Decimal(str(conf['target_apr']))
    dest_chains = conf['dest_chains']
    logging.info("get target_apr :{} dest_chains:{} from conf ".format(target_apr, dest_chains))
    
    if not account_info or not strategy_addresses:
        logging.info("get re_url balance_input_info :{} ".format(re_balance_input_info))
        account_info, strategy_addresses = get_main_info(re_balance_input_info, currencies)

    logging.info("init balance info for cross:{}".format(account_info))
    logging.info("strategy address info:{}".format(strategy_addresses))

    logging.info("after filter apr :{} ".format(apr))
    logging.info("price :{} ".format(price))
    logging.info("daily_reward :{} ".format(daily_reward))
    logging.info("tvl :{} ".format(tvl))

    account_info, cross_balances, send_to_bridge, receive_from_bridge = calc_cross_params(conf, session, currencies,
                                                                                          account_info,
                                                                                          daily_reward, apr, tvl, target_apr, dest_chains)
    res = {}

    res['send_to_bridge_params'] = send_to_bridge
    res['receive_from_bridge_params'] = receive_from_bridge
    res['cross_balances'] = cross_balances

    res['invest_params'] = []

    for chain in dest_chains:
        invest_result = calc_invest(session, chain, account_info, price, daily_reward, apr, tvl)
        logging.info("chain :{} invest_result :{} ".format(chain, invest_result))

        after_invest = invest_result
        logging.info("after invest_min filter invest :{} ".format(after_invest))
        print("++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++")
        print("chain:" ,chain)
        print("++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++")
        print("after invest_min filter invest:")
        pprint.pprint(after_invest)
        print("++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++")
        invest_param_list = generate_invest_params(conf, session, currencies, account_info, chain, strategy_addresses,
                                                   after_invest)
        logging.info("invest_param_list :{} ".format(invest_param_list))
        res['invest_params'].extend(invest_param_list)

    logging.info("remain account_info :{} ".format(account_info))

    logging.info("re res :{} ".format(res))

    return res


if __name__ == '__main__':
    import sys
    sys.path.append('../')
    from config import Config
    from sqlalchemy.orm import sessionmaker
    from argparse import ArgumentParser

    logging.basicConfig(level=logging.INFO,
                        format='%(asctime)s %(filename)s[line:%(lineno)d] %(levelname)s %(message)s',
                        datefmt='%Y-%m-%d %H:%M:%S')

    p = ArgumentParser(usage="for test of rebalance", description='need input data...')
    p.add_argument('-d', '--data', type=str, required=True, help='the input data ')
    p.add_argument('-t', '--test', type=str, required=False, help='the test env ')
    args = p.parse_args()

    data = eval(args.data)

    for a in ["re_balance_input_info", "account_info", "strategy_addresses", "apr", "price", "daily_reward", "tvl"]:
        if a not in data:
            raise(ValueError("param not found in data : %s"%a ))

    test = args.test
    if not test:
        test = "17"  #default filename is remote_conf_test17.yaml
    if not test.startswith('test'):
        test = 'test' + test

    filename = "remote_conf_%s.yaml"%test

    print("loading conf :", filename)
    config = Config.get_config(filename)

    # to config database
    db_engine = create_engine(config.get('db'),encoding='utf-8', echo=False,  pool_recycle=-1)
    # load currencies and tokens info from db only at start
    db_session_instance = sessionmaker(db_engine)

    session = db_session_instance()
    currencies = {x.name: x for x in session.query(Currency).all()}
    for t in session.query(Token).all():
        curr = currencies[t.currency]
        if not hasattr(curr, 'tokens'):
            curr.tokens = {}
        curr.tokens[t.chain] = t

    params = calc_re_balance_params(config, session, currencies, **data)
    print("++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++")
    print("params:")
    pprint.pprint(params)
    print("++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++")
    session.close()
