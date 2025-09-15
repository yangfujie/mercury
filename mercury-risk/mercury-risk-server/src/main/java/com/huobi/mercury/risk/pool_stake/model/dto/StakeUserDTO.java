package com.huobi.mercury.risk.pool_stake.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * remove lp 类型
 *
 * @author zhaoxiangyu
 * @since 2022/2/27 7:58 下午
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StakeUserDTO {
    /**
     * 链
     */
    private String chain;
    /**
     * 矿池
     */
    private String poolAddress;
    /**
     * 质押
     */
    private String tokenAddress;
    /**
     * 用户地址
     */
    private String userAddress;
    /**
     * 质押余额
     */
    private BigDecimal stakeBalance;

    /**
     * 操作金额
     */
    private BigDecimal amount;
}
