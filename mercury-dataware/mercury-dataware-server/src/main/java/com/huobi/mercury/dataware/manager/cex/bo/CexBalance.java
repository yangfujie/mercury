package com.huobi.mercury.dataware.manager.cex.bo;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class CexBalance {
    public String currency;
    private String freeAmount; //数量
    private String freeVol; // 对u的总量
    private BalanceType type;

    public static CexBalance instance(String currency) {
        return CexBalance.builder().currency(currency).freeVol("0").freeAmount("0").build();
    }
}
