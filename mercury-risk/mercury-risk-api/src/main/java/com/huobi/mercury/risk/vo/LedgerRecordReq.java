package com.huobi.mercury.risk.vo;

import lombok.Builder;
import lombok.Data;

/**
 * 划转记录
 */
@Data
@Builder
public class LedgerRecordReq {

    /**
     * 配置的交易所id
     */
    private Long exchangeId;
    /**
     * 币种
     */
    private String currency;

    private Long startTime;

    private Long endTime;

}
