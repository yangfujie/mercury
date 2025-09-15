package com.huobi.mercury.risk.infrastructure.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 钉钉消息组
 *
 * @author zhaoxiangyu
 * @since 2022/6/14 5:08 下午
 */
@AllArgsConstructor
@Getter
public enum DingDingClusterNameEnum {

    INVEST_ALERT("invest-alert", "投资报警"),
    QUANTIZE_RISK_STRATEGY("quantize_risk_strategy", "量化风控"),
    IMPLIED_VOLATILITY("implied-volatility", "隐含波动率"),
    QUANTIZE("quantize", "量化报警"),
    GlobalSymbolMonitor("global-symbol-monitor", "币种监控"),
    CHANGE_RATE_ALERT("change-rate-alert","lp变化率报警"),
    LP_POOL_OFFSET("lp-pool-offset", "LP偏移量监控"),
    MULTI_MONITOR_TRIGGER("multi-monitor-trigger","多币风控报警")
    ;

    private final String name;

    private final String msg;
}
