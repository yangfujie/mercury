package com.huobi.mercury.dataware.model.po;

import com.baomidou.mybatisplus.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableField;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 借贷项目快照
 *
 * @author cy
 * @since 2022-02-25
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("t_snapshot_lending_project")
public class SnapshotLendingProject implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 自增主键
     */
    @TableId(value = "f_id", type = IdType.AUTO)
    private Long id;

    /**
     * 快照时间,抓取时间
     */
    @TableField("f_snapshot_time")
    private Long snapshotTime;

    /**
     * 支持链
     */
    @TableField("f_chain_type")
    private String chainType;

    /**
     * 所属项目code
     */
    @TableField("f_project_code")
    private String projectCode;

    /**
     * 质押借款币种
     */
    @TableField("f_symbol")
    private String symbol;

    /**
     * token地址
     */
    @TableField("f_token_address")
    private String tokenAddress;

    /**
     * 币价
     */
    @TableField("f_price")
    private BigDecimal price;

    /**
     * supply_apy
     */
    @TableField("f_supply_apy")
    private BigDecimal supplyApy;

    /**
     * borrow_apy
     */
    @TableField("f_borrow_apy")
    private BigDecimal borrowApy;

    /**
     * 奖励apy
     */
    @TableField("f_bonus_apy")
    private String bonusApy;

    /**
     * 质押因子
     */
    @TableField("f_collateral_factor")
    private BigDecimal collateralFactor;

    /**
     * 存款总和
     */
    @TableField("f_total_supply")
    private BigDecimal totalSupply;

    /**
     * 存款价值总和
     */
    @TableField("f_total_supply_value")
    private BigDecimal totalSupplyValue;
    /**
     * 借款总和
     */
    @TableField("f_total_borrow")
    private BigDecimal totalBorrow;

    /**
     * 存款总和价值
     */
    @TableField("f_total_borrow_value")
    private BigDecimal totalBorrowValue;

    /**
     * 记录时间
     */
    @TableField("f_create_time")
    private LocalDateTime createTime;


}
