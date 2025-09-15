package com.huobi.mercury.dataware.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 矿池快照
 *
 * @author yfj
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SnapshotResp implements Serializable {

    /**
     * apr
     */
    private BigDecimal poolApr;

    /**
     * farmingApy
     */
    private BigDecimal farmingApy;

    /**
     * trading apy
     */
    private BigDecimal tradingApy;

    /**
     * 锁仓量
     */
    private BigDecimal poolTvl;

}
