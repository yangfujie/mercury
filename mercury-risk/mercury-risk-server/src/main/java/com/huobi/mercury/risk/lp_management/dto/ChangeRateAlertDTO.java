package com.huobi.mercury.risk.lp_management.dto;


import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Builder
@Getter
@Setter
public class ChangeRateAlertDTO {

    private String lpName;

    private BigDecimal initAmount;

    private BigDecimal currentAmount;

    private BigDecimal currentLoseAmount;

    private BigDecimal changeAmount;

    private BigDecimal changeRate;

}
