package com.huobi.mercury.risk;

import com.huobi.mercury.risk.infrastructure.contract.node.AbstractEvmNodeActionService;
import com.huobi.mercury.risk.infrastructure.contract.node.EvmNodeServiceContext;
import com.huobi.mercury.risk.infrastructure.enums.ChainTypeEnum;
import com.huobi.mercury.risk.pool_stake.service.PoolStakeContractService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.web3j.abi.datatypes.generated.Uint256;

import javax.annotation.Resource;

@SpringBootTest
@Slf4j
public class NodeTest {

    @Resource
    private EvmNodeServiceContext evmNodeServiceContext;
    @Resource
    private PoolStakeContractService poolStakeContractService;

    @Test
    public void test() throws InterruptedException {
        AbstractEvmNodeActionService byChainType = evmNodeServiceContext.getByChainType(ChainTypeEnum.CRONOS);
        AbstractEvmNodeActionService byChainType2 = evmNodeServiceContext.getByChainType(ChainTypeEnum.ARBITRUM);

        for (int i = 0; i < 10; i++) {
            int decimals = byChainType.decimals("0x39cc0e14795a8e6e9d02a21091b81fe0d61d82f9");
            log.info("decimals :{}", decimals);
            Thread.sleep(100L);
        }

        for (int i = 0; i < 10; i++) {
            int decimals = byChainType2.decimals("0x905dfcd5649217c42684f23958568e533c711aa3");
            log.info("decimals :{}", decimals);
            Thread.sleep(100L);
        }


        for (int i = 0; i < 10; i++) {
            int decimals = byChainType.decimals("0x39cc0e14795a8e6e9d02a21091b81fe0d61d82f9");
            log.info("decimals--- :{}", decimals);
            Thread.sleep(100L);
        }
    }

    @Test
    public void testt() {
        AbstractEvmNodeActionService chainType = evmNodeServiceContext.getByChainType(ChainTypeEnum.CUBE_TEST);

        String withdraw = poolStakeContractService.withdraw(new Uint256(4), new Uint256(1000000), "0x92cb6f6cf33add6512026df011d5b3824c70dd6e", "0x6273638e3be5770851e23bfce27d69592bedcd2c", chainType);

    }


}
