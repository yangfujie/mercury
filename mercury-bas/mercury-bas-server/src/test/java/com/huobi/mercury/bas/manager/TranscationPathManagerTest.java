package com.huobi.mercury.bas.manager;

import com.huobi.mercury.bas.controller.request.TransactionPathReq;
import com.huobi.mercury.bas.controller.response.TransactionPathRes;
import com.huobi.mercury.bas.manager.http.HoogleApi;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

@RunWith(SpringRunner.class)
@SpringBootTest
@Slf4j
public class TranscationPathManagerTest {

    @Resource
    private TranscationPathManager transcationPathManager;


    public static void main(String[] args) {
        // 测试代码 0xbb4CdB9CBd36B01bD1cBaEBF2De08d9173bc095c
        /*List<HoogleApi.HooglePairDexInfoResp> filters = pairDexInfoResps
                .stream()
                .filter(hooglePairDexInfoResp1 ->
                        "0xc6aff845225807e8d22a8d9aedcd7db4c3fa9493".equalsIgnoreCase(hooglePairDexInfoResp1.getToken0().getAddr())
                                || "0xc6aff845225807e8d22a8d9aedcd7db4c3fa9493".equalsIgnoreCase(hooglePairDexInfoResp1.getToken1().getAddr()))
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(filters)) {
            log.info("size: {}", filters.size());
        }*/
    }


    /**
     * "chainId":"heco","inAmount":5000000000000000000,
     * "tokenInAddr":"0x25d2e80cb6b86881fd7e07dd263fb79f4abe033c",
     * "tokenOutAddr":"0x64ff637fb478863b7468bc97d30a5bf3a428a1fd"
     * [{"chainId":"bsc",
     * "inAmount":4001930524459067783,
     * "tokenInAddr":"0x965f527d9159dce6288a2219db51fc6eef120dd1",
     * "tokenOutAddr":"0x2170ed0880ac9a755fd29b2688956bd959f933f8"}]
     *
     * getBestTransPath: [{"chainId":"matic",
     * "inAmount":3003505416166966300,
     * "tokenInAddr":"0x0d500b1d8e8ef31e21c99d1db9a6444d3adf1270",
     * "tokenOutAddr":"0xc2132d05d31c914a87c6611c10748aeb04b58e8f"}]
     *
     * 0x25d2e80cb6b86881fd7e07dd263fb79f4abe033c
     * 0xa71edc38d189767582c38a3145b5873052c3e47a
     * 9984858705367193000
     * 0xed7d5f38c79115ca12fe6c0041abb22f0a06c300
     */
    @Test
    public void getBestTransPath() {
        TransactionPathReq req = new TransactionPathReq(){
            {
                setChainId("heco");
                setUserAddr("0x8279C4312a3803065106afab1b8A04Add4A8d468");
                setTokenInSymbol("MDX");
                setTokenInAddr("0x25d2e80cb6b86881fd7e07dd263fb79f4abe033c");
                setTokenOutAddr("0xa71edc38d189767582c38a3145b5873052c3e47a");
                setTokenOutSymbol("USDT");
                setInAmount(new BigDecimal("9984858705367193000"));
                /*setChainId("cro");
                setTokenInAddr("0x2d03bece6747adc00e1a131bba1469c15fd11e03");
                setTokenOutAddr("0x66e428c3f67a68878562e79a0234c1f83c208770");
                setInAmount(new BigDecimal(100));*/
                /*setChainId("arb");
                setTokenInAddr("0x2f2a2543b76a4166549f7aab2e75bef0aefc5b0f");
                setTokenOutAddr("0x82af49447d8a07e3bd95bd0d56f35241523fbab1");
                setInAmount(new BigDecimal(100));*/
            }
        };
        List<TransactionPathRes> pathResList = transcationPathManager.getBestTransPath(Arrays.asList(req));
        log.info("path: {}", pathResList);
    }
}
