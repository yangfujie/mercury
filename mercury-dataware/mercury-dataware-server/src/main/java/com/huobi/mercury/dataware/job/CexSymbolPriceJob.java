package com.huobi.mercury.dataware.job;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.huobi.mercury.dataware.common.Constants;
import com.huobi.mercury.dataware.enums.ExchangeTypeEnum;
import com.huobi.mercury.dataware.manager.cex.CexMarketService;
import com.huobi.mercury.dataware.model.po.DictToken;
import com.huobi.mercury.dataware.service.DictTokenService;
import com.huobi.mercury.support.redis.RedisService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class CexSymbolPriceJob {

    @Resource
    private DictTokenService dictTokenService;

    @Resource
    private CexMarketService cexMarketService;

    @Resource
    private RedisService redisService;

    @XxlJob("cachedCexSymbolPrice")
    public void cachedCexSymbolPrice(){

        log.info("cachedCexSymbolPrice 获取交易所币种价格缓存任务开始");


        List<DictToken> offChainTokenList = dictTokenService.list(
                Wrappers.lambdaQuery(DictToken.class)
                        .eq(DictToken::getChainType, ExchangeTypeEnum.OFF_CHAIN.getCode()));

        if(CollectionUtils.isNotEmpty(offChainTokenList)){
            offChainTokenList.forEach(t->{
                String price = cexMarketService.getSymbolUsdtPrice(t.getChain(),t.getSymbol());

                if(StringUtils.isNotBlank(price)){
                    String symbolKey = Constants.priceKey +t.getChain()+":" +t.getSymbol();
                    log.info(symbolKey.toLowerCase());
                    redisService.set(symbolKey.toLowerCase(),price,1L, TimeUnit.HOURS);
                    log.info((String) redisService.get(symbolKey.toLowerCase()));
                }else{
                    log.warn("cachedCexSymbolPrice,获取交易所币种价格{}异常",t.getSymbol());
                }
            });
        }
        log.info("cachedCexSymbolPrice 获取交易所币种价格缓存任务结束");
    }

}
