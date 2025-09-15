package com.huobi.mercury.risk.pool_stake.project;

import cn.hutool.json.JSONUtil;
import com.google.common.collect.Lists;
import com.huobi.mercury.dataware.enums.OperTypeEnum;
import com.huobi.mercury.dataware.enums.ProjectCodeEnum;
import com.huobi.mercury.dataware.vo.DictContractResp;
import com.huobi.mercury.dataware.vo.UserLedgerRecordListRes;
import com.huobi.mercury.risk.infrastructure.contract.node.AbstractEvmNodeActionService;
import com.huobi.mercury.risk.infrastructure.contract.node.EvmNodeServiceContext;
import com.huobi.mercury.risk.infrastructure.enums.ChainTypeEnum;
import com.huobi.mercury.risk.pool_stake.entity.PoolStake;
import com.huobi.mercury.risk.pool_stake.entity.PoolUnStakeSubTask;
import com.huobi.mercury.risk.pool_stake.enums.PoolStakeOperationTypeEnum;
import com.huobi.mercury.risk.pool_stake.factory.PoolStakeFactory;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.generated.Uint256;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@Slf4j
public class FantomSolidexServiceImpl extends AbstractProjectService {

    @Resource
    private EvmNodeServiceContext evmNodeServiceContext;

    public FantomSolidexServiceImpl() {
        super(ProjectCodeEnum.Solidex,ChainTypeEnum.FANTOM);
    }


    @Override
    public String submitWithdraw(PoolUnStakeSubTask subTask) {
        //1.获取到node
        ChainTypeEnum chainTypeEnum = ChainTypeEnum.getChainTypeEnum(subTask.getChain());
        AbstractEvmNodeActionService node = evmNodeServiceContext.getByChainType(chainTypeEnum);

        //2.查询提取数量
        String tokenAddress = subTask.getTokenAddress();
        int decimals = node.decimals(tokenAddress);
        Uint256 amount = new Uint256(subTask.getAmount().multiply(BigDecimal.TEN.pow(decimals)).toBigInteger());
        return poolStakeContractService.withdraw(new Address(tokenAddress), amount, subTask.getUserAddress(), subTask.getPoolAddress(), node);
    }

    @Override
    public BigDecimal getStakeBalance(Map<String, DictContractResp> projectDictMap, ChainTypeEnum chainTypeEnum, String poolAddress, String tokenAddress, String userAddress) {
        //获取节点
        AbstractEvmNodeActionService node = evmNodeServiceContext.getByChainType(chainTypeEnum);
        int decimals = node.decimals(tokenAddress);
        try {
            Function function = new Function(
                    "userBalances",
                    List.of(new Address(userAddress),new Address(tokenAddress)),
                    List.of(new TypeReference<Uint256>() {
                    })
            );
            List<Type> types = node.ethCallFunction(poolAddress, function);
            if (types.size() != 1) {
                throw new RuntimeException("solidex 获取stakeBalance 错误");
            }
            Uint256 balance = (Uint256) types.get(0);
            return new BigDecimal(balance.getValue()).divide(new BigDecimal(10).pow(decimals), decimals, RoundingMode.DOWN);
        } catch (Exception e) {
            throw new RuntimeException("solidex 获取stakeBalance 错误",e);
        }
    }

    @Override
    public String pool(ChainTypeEnum chainTypeEnum,String clpTokenAddress) {
        try {
            //获取节点
            AbstractEvmNodeActionService node = evmNodeServiceContext.getByChainType(chainTypeEnum);
            Function function = new Function(
                    "pool",
                    List.of(),
                    List.of(new TypeReference<Address>() {
                    })
            );
            List<Type> types = node.ethCallFunction(clpTokenAddress, function);
            if (types.size() != 1) {
                throw new RuntimeException("solidex 获取lpTokenAddress 错误,chainType:"+chainTypeEnum.getTypeName()+";lpTokenAddress:"+clpTokenAddress);
            }
            Address lpTokenAddress = (Address) types.get(0);
            return lpTokenAddress.toString();
        }catch (Exception e){
            throw new RuntimeException("solidex 获取lpTokenAddress 错误,chainType:"+chainTypeEnum.getTypeName()+";lpTokenAddress:"+clpTokenAddress,e);
        }
    }

    @Override
    public PoolStake buildStakeRecord(UserLedgerRecordListRes res, PoolStakeOperationTypeEnum operationType) {
        if (operationType == PoolStakeOperationTypeEnum.STAKE || operationType == PoolStakeOperationTypeEnum.UN_STAKE) {
            if (Objects.equals(res.getType(), OperTypeEnum.ADD_LIQUIDITY_AND_STAKE.getCode())
                    || Objects.equals(res.getType(), OperTypeEnum.REMOVE_LIQUIDITY_AND_UNSTAKE.getCode())) {
                return dealWithAddAndStake(res, operationType);
            } else {
                return PoolStakeFactory.buildStakeFromStake(res, operationType);
            }
        }
        return null;
    }

    /**
     * solidex
     *
     */
    private PoolStake dealWithAddAndStake(UserLedgerRecordListRes res, PoolStakeOperationTypeEnum operationType) {
        if (!Objects.equals(res.getProjectCode(), ProjectCodeEnum.Solidex.getProjectCode())) {
            return null;
        }
        List<DictContractResp> projectDict = dataWareRemoteService.getProjectDict(Lists.newArrayList(res.getProjectCode()));
        String depositor = projectDict.stream().filter(contract -> Objects.equals(contract.getType(), "depositor")).map(DictContractResp::getContractAddr).findFirst().orElse(null);
        if (StringUtils.isEmpty(depositor)) {
            log.error("同步矿池质押操作记录，未找到depositor，res:{}", JSONUtil.toJsonStr(res));
            return null;
        }
        String tokenAddress = StringUtils.EMPTY;
        try {
            tokenAddress = this.pool(ChainTypeEnum.getDataWareNameEnum(res.getChain()), res.getLpTokenAddr());
        } catch (Exception e) {
            log.error("同步矿池质押操作记录,通过clp获取lp异常;", e);
            return null;
        }
        return PoolStakeFactory.buildStakeFromAddAndStake(res, depositor, tokenAddress, operationType);
    }
}
