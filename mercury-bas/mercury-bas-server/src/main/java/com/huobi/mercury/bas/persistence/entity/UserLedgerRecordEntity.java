package com.huobi.mercury.bas.persistence.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;

/**
 * @author 
 * 用户资产流水记录；单币挖矿只有token1
 */
@Data
public class UserLedgerRecordEntity implements Serializable {
    /**
     * 主键
     */
    private Long id;

    /**
     * 用户地址
     */
    private String userAddr;

    /**
     * 项目链
     */
    private String chain;

    /**
     * 所属项目
     */
    private String projectCode;

    /**
     * 交易hash
     */
    private String trxHash;

    /**
     * 操作类型
     */
    private String type;

    /**
     * 方法名
     */
    private String funcName;

    /**
     * token0 地址
     */
    private String token0Addr;

    /**
     * token0币种
     */
    private String token0Symbol;

    /**
     * 操作token0数量
     */
    private BigDecimal token0Amount;

    /**
     * token0 价格
     */
    private BigDecimal token0Price;

    /**
     * token1 地址
     */
    private String token1Addr;

    /**
     * token1币种
     */
    private String token1Symbol;

    /**
     * 操作token1数量
     */
    private BigDecimal token1Amount;

    /**
     * token1 价格
     */
    private BigDecimal token1Price;

    /**
     * lptoken 地址
     */
    private String lpTokenAddr;

    /**
     * 操作lptoken数量
     */
    private BigDecimal lpTokenAmount;

    /**
     * lp 价格
     */
    private BigDecimal lpTokenPrice;

    /**
     * 子索引
     */
    private String subIndex;

    /**
     * 原币gas_fee
     */
    private BigDecimal ethGasFee;

    private BigDecimal usdGasFee;

    /**
     * 秒数
     */
    private Long timeAt;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 编辑者id
     */
    private Long modifier;

    /**
     * 编辑者姓名
     */
    private String modifierName;

    /**
     * 编辑时间
     */
    private Date modifiedTime;

    /**
     * to合约地址
     */
    private String toAddress;

    private static final long serialVersionUID = 1L;
}