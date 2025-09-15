package com.huobi.mercury.risk.quantize.dto;

import com.huobi.mercury.risk.quantize.cex.vo.MarketTickersRespVo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * @author zzb
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CexEstimateTokenAmountDto {
    /**
     * 传入参数
     */
    private String token0;
    /**
     * 传入参数
     */
    private BigDecimal initK;
    /**
     * 解析结果
     */
    private BigDecimal token0Amount;
    /**
     * 单价
     */
    private BigDecimal token0Price;
    /**
     * 总价
     */
    private BigDecimal token0Value;
    /**
     * 传入参数
     */
    private String token1;
    /**
     * 解析结果
     */
    private BigDecimal token1Amount;
    /**
     * 单价
     */
    private BigDecimal token1Price;
    /**
     * 总价
     */
    private BigDecimal token1Value;
    /**
     * token0 使用的 Tickker
     */
    private MarketTickersRespVo token0Ticker;
    /**
     * token1 使用的 Tickker
     */
    private MarketTickersRespVo token1Ticker;

    public BigDecimal getToken0Value() {
        return getToken0Amount().multiply(getToken0Price());
    }

    public BigDecimal getToken1Value() {
        return getToken1Amount().multiply(getToken1Price());
    }

    public BigDecimal getToken0Amount() {
        return Optional.ofNullable(token0Amount).orElse(BigDecimal.ZERO);
    }

    public BigDecimal getToken0Price() {
        return Optional.ofNullable(token0Price).orElse(BigDecimal.ZERO);
    }

    public BigDecimal getToken1Amount() {
        return Optional.ofNullable(token1Amount).orElse(BigDecimal.ZERO);
    }

    public BigDecimal getToken1Price() {
        return Optional.ofNullable(token1Price).orElse(BigDecimal.ZERO);
    }
}
