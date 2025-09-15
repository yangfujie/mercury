package com.huobi.mercury.risk.pool_stake.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author zhaoxiangyu
 * @since 2022-03-15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("t_pool_monitor")
public class PoolMonitor implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 自增主键
     */
    @TableId(value = "f_id", type = IdType.AUTO)
    private Long id;

    /**
     * 链
     */
    @TableField("f_chain")
    private String chain;


    /**
     * 项目名称
     */
    @TableField("f_project_name")
    private String projectName;


    /**
     * 矿池项目Id
     */
    @TableField("f_pool_project_id")
    private Long poolProjectId;

    /**
     * 矿池地址
     */
    @TableField("f_pool_address")
    private String poolAddress;

    /**
     * 矿池名称
     */
    @TableField("f_pool_name")
    private String poolName;

    /**
     * 期望值
     */
    @TableField("f_expect_value")
    private String expectValue;

    /**
     * 是否启用
     */
    @TableField("f_enable")
    private Integer enable;

    /**
     * 类型
     */
    @TableField("f_type")
    private String type;

    /**
     * 是否删除
     */
    @TableField("f_is_delete")
    @TableLogic
    private Integer isDelete;

    /**
     * 创建者id
     */
    @TableField("f_creator")
    private Long creator;

    /**
     * 创建者名称
     */
    @TableField("f_creator_name")
    private String creatorName;

    /**
     * 创建时间
     */
    @TableField("f_created_time")
    private LocalDateTime createdTime;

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


}
