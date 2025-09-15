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
 * 标地下合约字典表
 *
 * @author xpq
 * @since 2022-03-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("t_dict_contract")
public class DictContract implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 自增id
     */
    @TableId(value = "f_id", type = IdType.AUTO)
    private Long id;

    /**
     * 交易链
     */
    @TableField("f_chain")
    private String chain;

    /**
     * 标的所属项目
     */
    @TableField("f_project_code")
    private String projectCode;

    /**
     * 合约地址
     */
    @TableField("f_contract_addr")
    private String contractAddr;

    /**
     * router,valut,farm,ctoken,lp
     */
    @TableField("f_type")
    private String type;

    /**
     * router,valut,farm,ctoken,lp
     */
    @TableField("f_version")
    private String version;

    /**
     * token0
     */
    @TableField("f_token0")
    private String token0;

    /**
     * token1
     */
    @TableField("f_token1")
    private String token1;

    /**
     * underlying
     */
    @TableField("f_underlying")
    private String underlying;

    /**
     * pool id
     */
    @TableField("f_pid")
    private String pid;

    /**
     * 扩展信息
     */
    @TableField("f_ext")
    private String ext;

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
