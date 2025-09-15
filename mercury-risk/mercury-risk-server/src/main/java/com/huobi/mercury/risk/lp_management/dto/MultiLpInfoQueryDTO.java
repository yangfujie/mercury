package com.huobi.mercury.risk.lp_management.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 查询DTO
 *
 * @author zhaoxiangyu
 * @since 2022/6/30 5:07 下午
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "多币风控列表查询参数", description = "多币风控列表查询参数")
public class MultiLpInfoQueryDTO {
    /**
     * 链
     */
    @ApiModelProperty(value = "链", example = "bsc")
    private String chain;

    /**
     * 所属项目
     */
    @ApiModelProperty(value = "项目", example = "near_ref_finance")
    private String projectCode;

    /**
     * lp标识
     */
    @ApiModelProperty(value = "矿池名称", example = "USDT-USDC-DAI")
    private String lpName;

    /**
     * 是否配置风控开关
     */
    @ApiModelProperty(value = "是否配置风控开关", example = "0.未配置 1.已配置")
    private Integer configEnable;

    /**
     * 分页
     */
    @ApiModelProperty(value = "页号")
    @Builder.Default
    private Integer pageNo = 1;

    /**
     * 页码
     */
    @ApiModelProperty(value = "每页条数")
    @Builder.Default
    private Integer pageSize = 10;
}
