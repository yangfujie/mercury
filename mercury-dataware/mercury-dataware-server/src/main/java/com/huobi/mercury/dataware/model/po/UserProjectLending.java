package com.huobi.mercury.dataware.model.po;

import com.baomidou.mybatisplus.annotation.TableField;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableField;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 用户借贷项目快照表
 *
 * @author cy
 * @since 2022-02-25
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("t_user_project_lending")
public class UserProjectLending implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 自增主键
     */
    @TableId(value = "f_id", type = IdType.AUTO)
    private Long id;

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
     * 投资项目
     */
    @TableField("f_project_code")
    private String projectCode;

    /**
     * 资金类型：pendingreward、supply、borrow、claimReward、health
     */
    @TableField("f_type")
    private String type;

    /**
     * 数量
     */
    @TableField("f_amount")
    private BigDecimal amount;

    /**
     * 利息
     */
    @TableField("f_interest")
    private BigDecimal interest;

    /**
     * 币种
     */
    @TableField("f_symbol")
    private String symbol;

    /**
     * 价格
     */
    @TableField("f_price")
    private BigDecimal price;

    /**
     * 数据时间
     */
    @TableField("f_data_time")
    private Long dataTime;

    /**
     * 快照时间
     */
    @TableField("f_snapshot_time")
    private Long snapshotTime;

    /**
     * 创建时间
     */
    @TableField("f_create_time")
    private LocalDateTime createTime;

    /**
     * 编辑时间
     */
    @TableField("f_modified_time")
    private LocalDateTime modifiedTime;


}
