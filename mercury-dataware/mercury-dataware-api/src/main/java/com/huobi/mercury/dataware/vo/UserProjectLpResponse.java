package com.huobi.mercury.dataware.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Created on 2022/3/1.
 *
 * @author cy
 */
@Data
public class UserProjectLpResponse {

    /**
     * 自增主键
     */
    private Long id;

    /**
     * 用户地址
     */
    private String userAddr;

    /**
     * 投资链code
     */
    private String chain;

    /**
     * 投资项目code
     */
    private String projectCode;

    /**
     * 矿池地址
     */
    private String poolAddress;

    /**
     * 矿池名称
     */
    private String poolName;


    /**
     * LP token amount
     */
    private BigDecimal lpAmount;

    /**
     * token0投资数量
     */
    private BigDecimal token0Amount;

    /**
     * token0投资币种
     */
    private String token0Symbol;

    /**
     * token0投资币种价格
     */
    private BigDecimal token0Price;

    /**
     * token1投资数量
     */
    private BigDecimal token1Amount;

    /**
     * token1投资币种
     */
    private String token1Symbol;

    /**
     * token1投资币种价格
     */
    private BigDecimal token1Price;

    /**
     * claimed reward
     */
    private BigDecimal claimedReward;

    /**
     * pending reward
     */
    private BigDecimal pendingReward;

    /**
     * reward币种
     */
    private String rewardSymbol;

    /**
     * reward币种价格
     */
    private BigDecimal rewardPrice;

    /**
     * trading fee0
     */
    private BigDecimal tradingFee0;

    /**
     * trading fee1
     */
    private BigDecimal tradingFee1;

    /**
     * 无常损失0
     */
    private BigDecimal impermanentLoss0;

    /**
     * 无常损失1
     */
    private BigDecimal impermanentLoss1;

    /**
     * 数据时间
     */
    private Long dataTime;

    /**
     * 快照时间
     */
    private Long snapshotTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 编辑时间
     */
    private LocalDateTime modifiedTime;

    /**
     * LP本金信息
     */
    private List<TokenInfo> tokenInfo;

    /**
     * 奖励信息
     */
    private List<TokenInfo> pendingRewardInfo;

    /**
     * 奖励信息
     */
    private List<TokenInfo> claimedRewardInfo;

    /**
     * trading fee信息
     */
    private List<TokenInfo> tradingFeeInfo;

    /**
     * 无常损益信息
     */
    private List<TokenInfo> impermanentLossInfo;
    
}
