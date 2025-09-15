package com.huobi.mercury.dataware.model.po;

import com.baomidou.mybatisplus.annotation.TableField;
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
 * token表，币种字典表
 *
 * @author xpq
 * @since 2022-03-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("t_dict_token")
public class DictToken implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 自增主键
     */
    @TableId(value = "f_id", type = IdType.AUTO)
    private Long id;

    /**
     * 交易链
     */
    @TableField("f_chain")
    private String chain;

    /**
     * 交易链类型
     */
    @TableField("f_chain_type")
    private String chainType;

    /**
     * token地址
     */
    @TableField("f_address")
    private String address;

    /**
     * 是否是当前链的wtoken
     */
    @TableField("f_wrapper")
    private Integer wrapper;

    /**
     * 本币symbol
     */
    @TableField("f_wrapper_for")
    private String wrapperFor;

    /**
     * 币种名称
     */
    @TableField("f_symbol")
    private String symbol;

    /**
     * 交易所币种名称
     */
    @TableField("f_cex_symbol")
    private String cexSymbol;

    /**
     * 币种精度
     */
    @TableField("f_decimals")
    private Long decimals;

    /**
     * 币种logo 图片地址
     */
    @TableField("f_logo")
    private String logo;

    /**
     * 创建人id
     */
    @TableField("f_creator")
    private Long creator;

    /**
     * 创建时间
     */
    @TableField("f_creator_name")
    private String creatorName;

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


}
