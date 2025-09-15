package com.huobi.mercury.risk.quantize.dto;


import com.huobi.mercury.risk.quantize.cex.vo.CexAccountBalanceRespVo;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * @author zhouzengbao
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class QuantizeDto {
    /**
     * 相对暴险值
     */
    private BigDecimal relativeRiskValue;
    /**
     * 相对部位
     */
    private BigDecimal relativePosition;
    /**
     * 总部位
     */
    private BigDecimal totalPosition;
    /**
     * 链下U本位部位
     */
    private BigDecimal offLinePositionTokenAmount;
    /**
     * 链下部位
     */
    private BigDecimal offLinePosition;
    /**
     * 链下部位
     */
    private BigDecimal offLineTotalUsd;
    /**
     * 链上U本位部位
     */
    private BigDecimal onChainPositionTokenAmount;
    /**
     * 链上币本位部位
     */
    private BigDecimal onChainPosition;
    /**
     * 链上当前总量
     */
    private BigDecimal onChainCurrentAmount;
    /**
     * 链上初始总量
     */
    private BigDecimal onChainInceptionTokenAmount;
    /**
     * 链下价格
     */
    private BigDecimal offChainPrice;
    /**
     * 链下交易所总数量
     */
    private BigDecimal offLineCurrentAmount;
    /**
     * 链下初始总额
     */
    private BigDecimal offLineInceptionAmount;
    /**
     * 交易所ID
     */
    private Long exchangeId;

    /**
     * cta
     */
    private Integer cta;

    private String riskCurrency;

    /**
     * 价格对冲阈值开关
     */
    private Integer priceHedgeSwitch;

    /**
     * cta任务开关
     */
    private Integer ctaSwitch;

    /**
     * 总开关
     */
    private Integer state;

    /**
     * 暴险值任务开关
     */
    private Integer riskSwitch;

    private Set<String> lp;
    /**
     * 账户信息
     */
    private List<CexAccountBalanceRespVo> accountBalance;

}
