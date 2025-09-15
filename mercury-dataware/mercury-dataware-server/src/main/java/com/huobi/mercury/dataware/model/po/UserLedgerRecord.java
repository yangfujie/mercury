package com.huobi.mercury.dataware.model.po;

import com.baomidou.mybatisplus.annotation.TableField;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableField;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 用户资产流水记录；单币挖矿只有token1
 *
 * @author xpq
 * @since 2022-03-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("t_user_ledger_record")
public class UserLedgerRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "f_id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户地址
     */
    @TableField("f_user_addr")
    private String userAddr;

    /**
     * 项目链
     */
    @TableField("f_chain")
    private String chain;

    /**
     * 所属项目
     */
    @TableField("f_project_code")
    private String projectCode;

    /**
     * 交易hash
     */
    @TableField("f_trx_hash")
    private String trxHash;

    /**
     * 操作类型
     */
    @TableField("f_type")
    private String type;

    /**
     * 方法名
     */
    @TableField("f_func_name")
    private String funcName;

    /**
     * token0 地址
     */
    @TableField("f_token0_addr")
    private String token0Addr;

    /**
     * token0币种
     */
    @TableField("f_token0_symbol")
    private String token0Symbol;

    /**
     * 操作token0数量
     */
    @TableField("f_token0_amount")
    private BigDecimal token0Amount;

    /**
     * token0 价格
     */
    @TableField("f_token0_price")
    private BigDecimal token0Price;

    /**
     * token1 地址
     */
    @TableField("f_token1_addr")
    private String token1Addr;

    /**
     * token1币种
     */
    @TableField("f_token1_symbol")
    private String token1Symbol;

    /**
     * 操作token1数量
     */
    @TableField("f_token1_amount")
    private BigDecimal token1Amount;

    /**
     * token1 价格
     */
    @TableField("f_token1_price")
    private BigDecimal token1Price;

    /**
     * lptoken 地址
     */
    @TableField("f_lp_token_addr")
    private String lpTokenAddr;

    /**
     * lp symbol
     */
    @TableField("f_lp_token_symbol")
    private String lpTokenSymbol;

    /**
     * 操作lptoken数量
     */
    @TableField("f_lp_token_amount")
    private BigDecimal lpTokenAmount;

    /**
     * lp 价格
     */
    @TableField("f_lp_token_price")
    private BigDecimal lpTokenPrice;

    /**
     * 子索引
     */
    @TableField("f_sub_index")
    private String subIndex;

    /**
     * 原币gas_fee
     */
    @TableField("f_eth_gas_fee")
    private BigDecimal ethGasFee;

    @TableField("f_usd_gas_fee")
    private BigDecimal usdGasFee;

    /**
     * 秒数
     */
    @TableField("f_time_at")
    private Long timeAt;

    /**
     * 创建时间
     */
    @TableField("f_create_time")
    private LocalDateTime createTime;

    /**
     * 编辑者id
     */
    @TableField("f_modifier")
    private Long modifier;

    /**
     * 编辑者姓名
     */
    @TableField("f_modifier_name")
    private String modifierName;

    /**
     * 编辑时间
     */
    @TableField("f_modified_time")
    private LocalDateTime modifiedTime;

    /**
     * to合约地址
     */
    @TableField("f_to_address")
    private String toAddress;

    /**
     * 币种流转信息
     */
//    private List<UserLedgerTransfer> transfers = new ArrayList<>();
}
