package com.huobi.mercury.risk.pool_stake.entity;

import com.baomidou.mybatisplus.annotation.TableField;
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
 * 隐含波动率配置详情表
 *
 * @author zzb
 * @since 2022-06-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("t_implied_volatility_item")
public class ImpliedVolatilityItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "f_id", type = IdType.AUTO)
    private Long id;

    /**
     * 隐含波动率配置ID
     */
    @TableField("f_implied_volatility_id")
    private Long impliedVolatilityId;

    /**
     * token0 or token1
     */
    @TableField("f_token_name")
    private String tokenName;

    /**
     * 风险币币种
     */
    @TableField("f_token_symbol")
    private String tokenSymbol;

    /**
     * 风险币币种链
     */
    @TableField("f_token_chain")
    private String tokenChain;

    /**
     * 风险币币种地址
     */
    @TableField("f_token_addr")
    private String tokenAddr;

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
