package com.huobi.mercury.dataware.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @ClassName UserBalanceResponse
 * @Description 用户余额 response
 * @Author zhaoyangchang
 * @Date 2022/3/25 下午3:50
 * @Version 1.0.0
 */
@Data
public class UserBalanceResponse implements Serializable {
    private static final long serialVersionUID = 2798776887646258559L;
    /**
     * 用户地址
     */
    private String userAddr;

    /**
     * on_chain链上；off_chain链下
     */
    private String exchangetype;

    /**
     * 所属链
     */
    private String chain;

    /**
     * 币种
     */
    private String symbol;

    /**
     * 数量
     */
    private BigDecimal amount;

    /**
     * 精度
     */
    private Long decimals;

    /**
     * 币种价格
     */
    private BigDecimal price;


    /**
     * 交易所子账户类型 01 币币；02 合约； 03 期权
     */
    private String subAccountType;

    /**
     * 交易所余额类型：trade: 交易余额，frozen: 冻结余额, loan: 待还借贷本金, interest: 待还借贷利息, lock: 锁仓, bank: 储蓄
     */
    private String type;

    /**
     * 快照时间，拉取时间
     */
    private Long snapshotTime;

    /**
     * Debak 记录时间
     */
    private Long  logTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

}
