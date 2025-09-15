package com.huobi.mercury.risk.quantize.client;


import com.huobi.mercury.risk.feign.CexRemoteService;
import com.huobi.mercury.risk.vo.MarketTickersRespVo;
import com.huobi.mercury.support.common.result.ApiResult;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@SpringBootTest
public class CexRemoteServiceTest {

    @Resource
    private CexRemoteService cexRemoteService;

    @Test
    public void getCexSymbolPrice(){
        final ApiResult<List<MarketTickersRespVo>> cexSymbolPrice = cexRemoteService.getCexSymbolPrice(1L, "btc", "usdt", null);
        log.info(cexSymbolPrice.toString());
    }
}
