package com.huobi.mercury.risk.vo;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class LpTargetVo {

    private String tokenSymbol;

    private BigDecimal tradingFee;

    /**
     * 预估tradingFee
     */
    private BigDecimal estimateTradingFee;

    /**
     * 预估损失
     */
    private BigDecimal currentEstimateLoseAmount;

    /**
     * 当前已损失数量
     */
    private BigDecimal currentLoseAmount;

}
