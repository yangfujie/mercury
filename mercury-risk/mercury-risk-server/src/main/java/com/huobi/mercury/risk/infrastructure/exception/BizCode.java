package com.huobi.mercury.risk.infrastructure.exception;


import com.huobi.mercury.risk.infrastructure.util.JsonUtils;
import org.apache.commons.lang3.RegExUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

/**
 * 业务码
 * 10-00-00
 */
public enum BizCode {

    OK(200, "OK"),
    UNKNOWN_ERROR(999999, "Unknown Server Error."),

    /**
     * 客户端异常 10
     * <p>
     * 参数 01
     * 数据 02
     * 鉴权 03
     * ...
     */
    PARAMETER_INVALID(100100, "Parameter {{name}}:{{value}} is invalid."),
    PARAMETER_MUST_NOT_BE_EMPTY(100101, "Parameter {{name}} must not be empty."),
    PARAMETER_REQUEST_METHOD_NOT_SUPPORT(100102, "Request method not supported"),
    AUTH_ERROR(100103, "auth error, please login first"),
    USERNAME_PASSWORD_ERROR(100104, "auth error, username or password error"),
    PARAMETERS_INVALID(100105, "Invalid parameters"),
    POOL_ID_HAVE_EXIST(100106, "poolId have exist"),
    CHAIN_TYPE_NOT_EXIST(100107, "ChainType {{name}} not exist"),
    TARGET_POOL_NOT_EXIST(100108, "Target pool [{{name}}] not exist"),
    POOL_NOT_EXIST(100109, "Pool [vaultAddr = {{addr}}] not exist"),
    SUB_STRATEGY_NOT_EXIST(100110, "SubStrategy [addr = {{addr}}] not exist"),
    STRATEGY_NOT_EXIST(100111, "Strategy [addr = {{addr}}] not exist"),
    SYMBOL_NOT_EXIST(100112, "Symbol [addr = {{addr}}, chainType = {{chain}}] not exist"),
    SYMBOL_NOT_SUPPORT(100113, "Symbol [{{symbol}}] not support"),
    BIG_RE_FAIL(100114, "{{err}}"),

    DATA_NOT_EXIST(100200, "Data {{name}} not exist."),
    DATA_ALREADY_EXIST(100201, "Data {{name}} already exist."),
    DATA_SAVE_FAILED(100202, "Data {{name}} save failed."),
    DATA_REMOVE_FAILED(100203, "Data {{name}} remove failed."),
    DATA_UPDATE_FAILED(100204, "Data {{name}} update failed."),

    POOL_SAVE_FAILED(100210, "Pool {{name}} save failed."),
    BASE_STRATEGY_NOT_EXIST(100220, "Base strategy of {{name}} not exist."),
    RULE_NOT_MATCH(100230, "Rule {{name}} not match."),

    LEDGER_VAULT_NOT_EXIST(100240, "LedgerVault [symbol = {{symbol}}] not exist"),
    LEDGER_VAULT_USER_NOT_EXIST(100241, "LedgerVault [userAddr = {{user}}, vaultAddr = {{vault}}] not exist"),
    LEDGER_STABLE_COIN_NOT_EXIST(100242, "LedgerStableCoin [symbol = {{symbol}}, chainType = {{chain}}] not exist"),
    LEDGER_RISK_TOKEN_NOT_EXIST(100243, "LedgerRiskToken [symbol = {{symbol}}, chainType = {{chain}}] not exist"),
    LEDGER_LIQUIDITY_PROVIDER_NOT_EXIST(100243, "LedgerLiquidityProvider [lpId = {{id}}, strategyAddr = {{strategy}}] not exist"),
    USER_TRANSACTION_NOT_EXIST(100244, "UserTransaction [userAddr = {{user}}, poolId = {{pool}}, type = {{type}}] not exist"),
    USER_TRANSACTION_NOT_EXIST_BY_TASK_ID(100245, "UserTransaction [taskId = {{taskId}}] not exist"),
    LEDGER_REPLAY_ERROR(100246, "Ledger replay error"),
    /**
     * 交易所类型错误
     */
    LEDGER_VALUE_EMPTY_ERROR(100247, "ledger value empty."),
    /**
     * 不支持的类型
     */
    UNSUPPORTED_TYPES(100248, "Unsupported types {{type}}."),
    /**
     * 获取分布式锁失败
     */
    LOCK_FAILED(100249, "Failed to obtain the distributed lock."),
    /**
     * 余额不足
     */
    LACK_OF_BALANCE(100250, "Lack of balance."),

    /**
     * 确认密码校验错误
     */
    USER_CONFIRM_PASSWORD_ERROR(100300, "Confirm new password check failed."),
    /**
     * 新密码格式错误
     */
    USER_NEW_PASSWORD_FORMAT_ERROR(100301, "New password format error."),
    /**
     * 旧密码错误
     */
    USER_OLD_PASSWORD_ERROR(100302, "Old password error."),

    CHECK_PARAM_ERROR(101101, "{{}}"),

    /**
     * 业务异常 11
     *
     * 数据看板 01
     * 合约设置 02
     * 策略配置 03
     * 矿池配置 04
     * ...
     */

    /**
     * 合约部署失败
     */
    CONTRACT_DEPLOY_FAILED(110200, "Contract create failed: {{error}}."),
    /**
     * 合约执行失败
     */
    CONTRACT_CALL_FAILED(110201, "Contract call failed: {{error}}."),
    /**
     * 签名失败
     */
    CONTRACT_SIGN_FAILED(110202, "Contract sign failed: {{error}}."),

    /**
     * rebalance执行失败
     */
    RE_BALANCE_FAILED(110210, "Rebalance failed {{error}}."),
    /**
     * 提取保证金执行失败
     */
    SURPLUS_WITHDRAW_FAILED(110211, "Rebalance failed {{error}}."),

    /**
     * 删除LP关键交易所记录错误
     */
    ECHANGE_TOKEN_DEL_FAILED(110301, "风险币和交易所关联ID{{id}}尚有配置中的策略."),

    /**
     * 地址不存在
     */
    ADDRESS_NOT_EXIST(110500, "Error not exist, please check your address or contact to administrator."),

    /**
     * 权限对应地址不存在
     */
    ADDRESS_AUTH_NOT_EXIST(110501, "Address auth {{name}} not exist, please check your address or contact to administrator."),

    /**
     * owner地址已经存在
     */
    OWNER_ALREADY_EXIST(110502, "Owner address already exists"),

    /**
     * rebalance参数有误
     */
    RE_BALANCE_PARAM_FAILED(110503, "rebalance python param failed, maybe MDEX api gateway refused."),

    /**
     * 只能删除待关联的策略
     */
    STRATEGY_DELETE_NOT_ALLOWED(110504, "only appending strategy can delete."),

    /**
     * 不允许有池子没钱
     */
    EMPTY_DEPOSIT_AMOUNT_NOT_ALLOWED(110505, "deposit amount must greater than 0 in HBTC ETH WHT USDT vault!"),

    /**
     * owner地址必须唯一
     */
    OWNER_MUST_UNIQUE(110506, "Owner address must unique."),

    /**
     * owner地址无法删除
     */
    OWNER_CANNOT_DELETE(110507, "Owner address cannot delete."),

    /**
     * 无法在owner和其他权限之间修改
     */
    CANNOT_MODIFY_AUTH_WITHIN_OWNER_AND_OTHERS(110508, "Cannot modify auth within owner and others."),

    /**
     * 权限地址已存在
     */
    ADDRESS_AUTH_ALREADY_EXIST(110509, "Auth address already exist."),

    /**
     * 权限地址已删除
     */
    ADDRESS_AUTH_ALREADY_DELETED(110510, "Auth address already deleted."),

    /**
     * 超额领取
     */
    STAKE_AMOUNT_NOT_ENOUGH(110511, "stake amount not enough."),

    /**
     * 低于最小取回比例
     */
    APPLY_LESS_THAN_LIMIT(110512, "apply less than limit."),

    /**
     * 阈值设置失败
     */
    SET_THRESHOLD_ERROR(110513, "set threshold error."),
    /**
     * CTA开关开启未设置阈值
     */
    CTA_VALUE_NOT_EXIST(110514, "cta threshold not exist."),
    /**
     * 暴险值Critical risk value
     */
    CRITICAL_RISK_VALUE_ERROR(110525, "critical risk value error."),
    /**
     * 中价 priceHedge
     */
    PRICE_HEDGE_VALUE_ERROR(110526, "priceHedge value error."),
    /**
     * 交易所不存在
     */
    EXCHANGE_NOT_EXIST(110527, "exchange not exist."),
    /**
     * 交易所类型错误
     */
    EXCHANGE_TYPE_ERROR(110528, "exchange type error."),
    /**
     * 开启任务失败
     */
    ENABLE_FAIL(110529, "该策略执行后会立即触发{{quantize}}规则，当前策略开启不成功请重新配置."),

    /**
     * 中间件异常 12
     *
     * mysql 01
     * redis 02
     * ...
     */

    /**
     * 第三方服务异常 13
     */
    SERVICE_ERROR(130001, "Service unavailable"),
    INNER_SERVICE_ERROR(130005, "Service {{name}} unavailable"),
    SERVICE_ERROR_CTA(130004, "CTA Service unavailable"),

    EXCHANGE_CANCEL_ORDER_FAILED(130002, "Exchange canceled order failed."),

    /**
     * CTA 服务不可用
     */
    QUANTIZE_CTA_RESPONSE_EMPTY(130003, "cta service unavailable");


    public int code;
    public String message;

    BizCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    private static final String PATTERN_REPLACE = "\\{\\{\\w*\\}\\}";

    /**
     * 构造message，可根据传入data数组，对template中{{*}}进行依次替换
     *
     * @param data data数组
     */
    public String buildMessage(Object... data) {
        if (StringUtils.isBlank(message)) {
            return "Message template not defined";
        }
        if (data != null) {
            for (Object value : data) {
                message = RegExUtils.replaceFirst(message, PATTERN_REPLACE, JsonUtils.writeJson(value));
            }
        } else {
            message = RegExUtils.removeAll(message, PATTERN_REPLACE);
        }

        return message;
    }

    /**
     * 构造message，可根据传入data map，将template中{{entry.key}}替换为entry.value
     *
     * @param data data map
     */
    public String buildMessage(Map<String, Object> data) {
        if (StringUtils.isBlank(message)) {
            return "Message template not defined";
        }
        if (data != null) {
            for (Map.Entry<String, Object> entry : data.entrySet()) {
                message = StringUtils.replace(message, "{{" + entry.getKey() + "}}", JsonUtils.writeJson(entry.getValue()));
            }
        } else {
            message = RegExUtils.removeAll(message, PATTERN_REPLACE);
        }

        return message;
    }

}
