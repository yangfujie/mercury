package com.huobi.mercury.risk.infrastructure.contract.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;

/**
 * RefFinancePoolInfo
 *
 * @author zenghaifei
 * @version 1.0, 2022/6/15
 */
@Data
@Builder
public class RefFinancePoolInfo {
    private NearRefPoolKindEnum poolKind;
    private List<String> tokenAccountIds;
    private List<BigInteger> amounts;
    private List<BigDecimal> amountsNormalized;
    private BigInteger sharesTotalSupply;
    private BigDecimal sharesTotalSupplyNormalized;
    private Integer totalFee;
    private Integer amp;
}
