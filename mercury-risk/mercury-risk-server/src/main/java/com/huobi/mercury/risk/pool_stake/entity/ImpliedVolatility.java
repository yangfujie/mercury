package com.huobi.mercury.risk.pool_stake.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 隐含波动率配置表
 *
 * @author zzb
 * @since 2022-06-06
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("t_implied_volatility")
public class ImpliedVolatility implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "f_id", type = IdType.AUTO)
    private Long id;

    /**
     * 锚定币币种
     */
    @TableField("f_anchor_token_symbol")
    private String anchorTokenSymbol;

    /**
     * 锚定币种链
     */
    @TableField("f_anchor_token_chain")
    private String anchorTokenChain;

    /**
     * 锚定币地址
     */
    @TableField("f_anchor_token_address")
    private String anchorTokenAddress;

    /**
     * 时间
     */
    @TableField("f_days")
    private String days;

    /**
     * 阀值
     */
    @TableField("f_thresholds")
    private BigDecimal thresholds;

    /**
     * 撤出比例,以,分割多次重试使用比例
     */
    @TableField("f_ratio")
    private String ratio;

    /**
     * 撤出资金最小阈值
     */
    @TableField("f_min_balance")
    private BigDecimal minBalance;

    /**
     * 状态 0 关闭 1开启
     */
    @TableField("f_status")
    private Integer status;

    /**
     * 状态 0 未执行 1执行中
     */
    @TableField("f_run_status")
    private Integer runStatus;

    /**
     * 当前执行的任务号
     */
    @TableField("f_task_num")
    private String taskNum;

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
