package com.huobi.mercury.dataware.service;

import com.huobi.mercury.dataware.enums.ExchangeEnum;
import com.huobi.mercury.dataware.enums.ExchangeTypeEnum;
import com.huobi.mercury.dataware.model.po.DictToken;
import com.baomidou.mybatisplus.extension.service.IService;
import com.huobi.mercury.dataware.vo.TokenPriceResp;

import java.util.List;
import java.util.Map;

/**
 * token表，币种字典表 服务类
 *
 * @author xpq
 * @since 2022-02-23
 */
public interface DictTokenService extends IService<DictToken> {

    DictToken getToken(String chain, String symbolOrAddress);

    List<DictToken> getTokens(ExchangeEnum exchange);

    /**
     * chain code 和 token 的map
     * @return
     */
    Map<String, List<DictToken>> chainCodeTokensMap(ExchangeTypeEnum exchangeType);

    DictToken getNativeToken(String chain);

    DictToken getWrapperToken(String chain);

    Map<String, DictToken> chainNativeTokenMap();

    Map<String, DictToken> chainWrapperTokenMap();

    /**
     * 如果是本币就包装币
     * @param chain
     * @param symbolOrAddress
     * @return
     */
    DictToken wrapperIfNative(String chain, String symbolOrAddress);
}
