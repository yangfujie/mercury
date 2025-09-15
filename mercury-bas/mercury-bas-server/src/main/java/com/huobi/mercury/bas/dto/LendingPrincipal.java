package com.huobi.mercury.bas.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class LendingPrincipal {

    @Builder.Default
    BigDecimal supplyPrincipal = BigDecimal.ZERO;
    @Builder.Default
    BigDecimal borrowPrincipal = BigDecimal.ZERO;
}
