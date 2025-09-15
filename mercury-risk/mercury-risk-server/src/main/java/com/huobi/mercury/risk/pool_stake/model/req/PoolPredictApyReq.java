package com.huobi.mercury.risk.pool_stake.model.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "矿池预估Apy参数", description = "矿池预估Apy参数")
public class PoolPredictApyReq {
    /**
     * 项目ID
     */
    @NotNull(message = "矿池项目ID不能为空")
    @ApiModelProperty(value = "矿池项目ID", example = "1")
    private Long poolProjectId;
    /**
     * 取回比例
     */
    @ApiModelProperty(value = "取回比例")
    @NotNull(message = "取回比例不能为空")
    private BigDecimal withdrawRatio;

}
