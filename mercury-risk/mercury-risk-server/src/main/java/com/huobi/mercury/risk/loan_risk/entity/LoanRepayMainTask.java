package com.huobi.mercury.risk.loan_risk.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 借贷还款任务主表
 *
 * @author wangchong
 * @since 2022-03-31
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("t_loan_repay_main_task")
public class LoanRepayMainTask implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 数据id
     */
    @TableId(value = "f_id", type = IdType.AUTO)
    private Long id;

    /**
     * 任务编号
     */
    @TableField("f_task_no")
    private String taskNo;

    /**
     * 用户地址
     */
    @TableField("f_user_addr")
    private String userAddr;

    /**
     * 交易链
     */
    @TableField("f_chain")
    private String chain;

    /**
     * 投资项目
     */
    @TableField("f_project_code")
    private String projectCode;

    /**
     * 当前健康度
     */
    @TableField("f_current_health_rate")
    private BigDecimal currentHealthRate;

    /**
     * 本次应还价值
     */
    @TableField("f_total_repay_value")
    private BigDecimal totalRepayValue;

    /**
     * 是否指定币种(0:不指定币种;1:指定币种；)
     */
    @TableField("f_appoint_repay_token")
    private Integer appointRepayToken;

    /**
     * 指定币种对应json（币种symbol，还款方式，还款value，单位币价，当前健康度）
     */
    @TableField("f_appoint_json")
    private String appointJson;

    /**
     * 状态（init;pending;processing;ready;repaying;success;failed;）
     */
    @TableField("f_status")
    private String status;

    /**
     * 数据来源（auto:自动流程;front:页面触发）
     */
    @TableField("f_source")
    private String source;

    /**
     * 备注
     */
    @TableField("f_remark")
    private String remark;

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
