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
 * tx敏感操作信息表
 *
 * @author cyj
 * @since 2022-06-15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("t_message_tx_operation")
public class MessageTxOperation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "f_id", type = IdType.AUTO)
    private Long id;

    /**
     * 消息状态: 0 发送失败 1 处理中 2成功
     */
    @TableField("f_ding_status")
    private Integer dingStatus;

    /**
     * 敏感操作类型
     */
    @TableField("f_op_type")
    private String opType;

    /**
     * 交易Hash
     */
    @TableField("f_tx_hash")
    private String txHash;

    /**
     * methodHash
     */
    @TableField("f_method_hash")
    private String methodHash;

    /**
     * from地址
     */
    @TableField("f_from_address")
    private String fromAddress;

    /**
     * to地址
     */
    @TableField("f_to_address")
    private String toAddress;

    /**
     * 消息内容
     */
    @TableField("f_message_info")
    private String messageInfo;

    /**
     * 创建时间，毫秒时间戳
     */
    @TableField("f_create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间，毫秒时间戳
     */
    @TableField("f_update_time")
    private LocalDateTime updateTime;


}
