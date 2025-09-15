package com.huobi.mercury.risk.loan_risk.vo;

import com.huobi.mercury.risk.loan_risk.dto.AppointRepaySymbolDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "health degree", description = "health degree")
public class AddLoanMianTaskVo {
    @ApiModelProperty(value = "记录ID")
    private Long loanId;
    @ApiModelProperty(value = "币种配置详情")
    private List<AppointRepaySymbolDTO> symbolInfo;
}
