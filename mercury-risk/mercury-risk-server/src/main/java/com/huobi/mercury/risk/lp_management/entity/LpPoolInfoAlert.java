package com.huobi.mercury.risk.lp_management.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * lp矿池信息表(钉钉报警使用)
 *
 * @author wangchong
 * @since 2022-06-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("t_lp_pool_info_alert")
public class LpPoolInfoAlert implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "f_id", type = IdType.AUTO)
    private Integer id;

    /**
     * 链类型
     */
    @TableField("f_chain")
    private String chain;

    /**
     * 所属项目
     */
    @TableField("f_project_code")
    private String projectCode;

    /**
     * 矿池地址
     */
    @TableField("f_pool_address")
    private String poolAddress;

    /**
     * 矿池标识
     */
    @TableField("f_pool_symbol")
    private String poolSymbol;

    /**
     * token symbol
     */
    @TableField("f_token_symbol")
    private String tokenSymbol;

    /**
     * token的合约地址
     */
    @TableField("f_token_address")
    private String tokenAddress;

    /**
     * token reserve
     */
    @TableField("f_token_reserve")
    private BigDecimal tokenReserve;

    /**
     * 快照时间
     */
    @TableField("f_snapshot_time")
    private LocalDateTime snapshotTime;

    /**
     * 是否删除（0:未删除；1:已删除）
     */
    @TableField("f_deleted")
    private Integer deleted;

    /**
     * 创建人id
     */
    @TableField("f_creator_id")
    private Long creatorId;

    /**
     * 创建人姓名
     */
    @TableField("f_creator_name")
    private String creatorName;

    /**
     * 创建时间
     */
    @TableField("f_created_time")
    private LocalDateTime createdTime;

    /**
     * 修改人id
     */
    @TableField("f_modifier_id")
    private Long modifierId;

    /**
     * 修改人姓名
     */
    @TableField("f_modifier_name")
    private String modifierName;

    /**
     * 更新时间
     */
    @TableField("f_modified_time")
    private LocalDateTime modifiedTime;


}
