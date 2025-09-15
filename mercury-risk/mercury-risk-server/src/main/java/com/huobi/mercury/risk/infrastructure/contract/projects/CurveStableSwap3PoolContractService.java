package com.huobi.mercury.risk.infrastructure.contract.projects;

import com.huobi.mercury.risk.infrastructure.contract.node.AbstractEvmNodeActionService;
import com.huobi.mercury.risk.infrastructure.contract.node.EvmNodeServiceContext;
import com.huobi.mercury.risk.infrastructure.enums.ChainTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.Bool;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.generated.Int128;
import org.web3j.abi.datatypes.generated.StaticArray3;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.crypto.Credentials;

import javax.annotation.Resource;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * CurveStableSwap3PoolContractService
 *
 * @author zenghaifei
 * @version 1.0, 2022/7/4
 */
@Service
@Slf4j
public class CurveStableSwap3PoolContractService {
    @Resource
    private EvmNodeServiceContext evmNodeServiceContext;

    public String coins(ChainTypeEnum chainTypeEnum, String poolAddress, Integer coinIndex) {
        Function function = new Function(
                "coins",
                Arrays.asList(new Uint256(coinIndex)),
                Arrays.asList(new TypeReference<Address>() {
                })
        );
        AbstractEvmNodeActionService nodeActionService = this.evmNodeServiceContext.getByChainType(chainTypeEnum);
        List<Type> types = nodeActionService.ethCallFunction(poolAddress, function);
        Address address = (Address) types.get(0);
        return address.getValue();
    }

    public BigInteger balances(ChainTypeEnum chainTypeEnum, String poolAddress, Integer coinIndex) {
        Function function = new Function(
                "balances",
                Arrays.asList(new Uint256(coinIndex)),
                Arrays.asList(new TypeReference<Uint256>() {
                })
        );
        AbstractEvmNodeActionService nodeActionService = this.evmNodeServiceContext.getByChainType(chainTypeEnum);
        List<Type> types = nodeActionService.ethCallFunction(poolAddress, function);
        Uint256 balance = (Uint256) types.get(0);
        return balance.getValue();
    }

    public String removeLiquidity(ChainTypeEnum chainTypeEnum, String from, Credentials credentials, String to, BigInteger amount, List<BigInteger> minAmounts, Boolean useUnderlying) {
        StaticArray3<Uint256> minAmountsArray = new StaticArray3(Uint256.class,
                minAmounts.stream().map(i -> new Uint256(i)).collect(Collectors.toList()));

        Function function = new Function("remove_liquidity",
                Arrays.asList(new Uint256(amount),
                        minAmountsArray,
                        new Bool(useUnderlying)
                ),
                Arrays.asList(new TypeReference<StaticArray3<Uint256>>() {
                              }
                )
        );
        String encodedData = FunctionEncoder.encode(function);
        AbstractEvmNodeActionService nodeActionService = this.evmNodeServiceContext.getByChainType(chainTypeEnum);
        return nodeActionService.sendEip1559Transaction(chainTypeEnum,
                from,
                to,
                BigInteger.ZERO,
                encodedData,
                credentials);
    }

    public String removeLiquidityOneCoin(
            ChainTypeEnum chainTypeEnum,
            String from,
            Credentials credentials,
            String to,
            BigInteger amount,
            long coinIndex,
            BigInteger minAmount,
            Boolean useUnderlying) {
        Function function = new Function("remove_liquidity_one_coin",
                Arrays.asList(new Uint256(amount),
                        new Int128(coinIndex),
                        new Uint256(minAmount),
                        new Bool(useUnderlying)
                ),
                Arrays.asList(new TypeReference<Uint256>() {
                              }
                )
        );
        String encodedData = FunctionEncoder.encode(function);
        AbstractEvmNodeActionService nodeActionService = this.evmNodeServiceContext.getByChainType(chainTypeEnum);
        return nodeActionService.sendEip1559Transaction(
                chainTypeEnum,
                from,
                to,
                BigInteger.ZERO,
                encodedData,
                credentials);
    }
}
