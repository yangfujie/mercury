package com.huobi.mercury.risk.pool_stake.project;

import com.google.common.collect.Lists;
import com.huobi.mercury.dataware.enums.ProjectCodeEnum;
import com.huobi.mercury.dataware.vo.DictContractResp;
import com.huobi.mercury.risk.infrastructure.contract.node.AbstractEvmNodeActionService;
import com.huobi.mercury.risk.infrastructure.enums.ChainTypeEnum;
import com.huobi.mercury.risk.infrastructure.util.AssertUtil;
import com.huobi.mercury.risk.pool_stake.entity.PoolUnStakeSubTask;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.web3j.abi.datatypes.generated.Uint256;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;

@Service
@Slf4j
public class CubeCapswapImpl extends AbstractProjectService {

    public CubeCapswapImpl(ProjectCodeEnum projectCodeEnum, ChainTypeEnum chainTypeEnum) {
        super(projectCodeEnum, chainTypeEnum);
    }

    public CubeCapswapImpl() {
        super(ProjectCodeEnum.Capricorn, ChainTypeEnum.CUBE);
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

        //3.获取pid
        Uint256 pid = getPid(subTask);

        //4.如果pid是0
        if (pid.getValue().compareTo(BigInteger.ZERO) == 0) {
            return poolStakeContractService.leaveStaking(amount, subTask.getUserAddress(), subTask.getPoolAddress(), node);
        } else {
            return poolStakeContractService.withdraw(pid, amount, subTask.getUserAddress(), subTask.getPoolAddress(), node);
        }
    }

    private Uint256 getPid(PoolUnStakeSubTask subTask) {
        List<DictContractResp> projectDict = dataWareRemoteService.getProjectDict(Lists.newArrayList(subTask.getProjectCode()));
        DictContractResp dictContractResp = projectDict.stream().filter($ -> $.getContractAddr().equals(subTask.getTokenAddress())).findFirst().orElse(null);
        AssertUtil.notNull("{} 没有查询到 pid", subTask.getTokenAddress());
        return new Uint256(Long.parseLong(dictContractResp.getPid()));
    }
}
