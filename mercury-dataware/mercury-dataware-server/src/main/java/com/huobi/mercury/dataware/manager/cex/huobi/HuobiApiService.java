package com.huobi.mercury.dataware.manager.cex.huobi;


import com.huobi.mercury.dataware.manager.cex.bo.HuobiKlineResult;
import com.huobi.mercury.dataware.manager.cex.bo.MarketResDTO;
import com.huobi.mercury.support.common.result.BizException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Objects;

@Slf4j
@Service
public class HuobiApiService {

    @Resource
    private HuobiApi huobiApi;

    /**
     * 获取火币比对价格
     *
     * @param symbol 币对，例ethusdt
     * @author Zhihong Miao
     */
    public BigDecimal getPrice(String symbol) {
//        log.info("getPrice-symbol:{}", symbol);
        HuobiKlineResult<MarketResDTO> merged = huobiApi.merged(symbol);
//        log.info("getPrice-symbol:{}-result:{}:", symbol, JsonBuilder.stringify(merged));
        if (!Objects.equals(merged.getStatus(), HuobiApi.RESPONSE_SUCCESS_STATUS)) {
            log.warn("查询币种价格异常getPrice-symbol:{}-result:{}", symbol, merged);
            throw new BizException("获取价格异常");
        }
        return merged.getTick().getClose();
    }
}
