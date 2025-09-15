package com.huobi.mercury.risk.pool_stake.project;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.huobi.mercury.dataware.enums.ContractTypeEnum;
import com.huobi.mercury.dataware.enums.ProjectCodeEnum;
import com.huobi.mercury.dataware.vo.DictContractResp;
import com.huobi.mercury.dataware.vo.UserLedgerRecordListRes;
import com.huobi.mercury.risk.infrastructure.contract.dto.Erc20TransferEventDTO;
import com.huobi.mercury.risk.infrastructure.contract.event.Erc20EventDecodeService;
import com.huobi.mercury.risk.infrastructure.contract.node.AbstractEvmNodeActionService;
import com.huobi.mercury.risk.infrastructure.contract.node.EvmNodeServiceContext;
import com.huobi.mercury.risk.infrastructure.enums.ChainTypeEnum;
import com.huobi.mercury.risk.infrastructure.util.AmountUtil;
import com.huobi.mercury.risk.pool_stake.config.PoolStakeConfig;
import com.huobi.mercury.risk.pool_stake.entity.PoolStake;
import com.huobi.mercury.risk.pool_stake.entity.PoolUnStakeSubTask;
import com.huobi.mercury.risk.pool_stake.entity.PoolUnStakeTask;
import com.huobi.mercury.risk.pool_stake.enums.PoolStakeOperationTypeEnum;
import com.huobi.mercury.risk.pool_stake.enums.PoolUnStakeSubTaskOpTypeEnum;
import com.huobi.mercury.risk.pool_stake.enums.PoolUnStakeSubTaskStatusEnum;
import com.huobi.mercury.risk.pool_stake.factory.PoolStakeFactory;
import com.huobi.mercury.risk.pool_stake.model.dto.ChefUserInfoDTO;
import com.huobi.mercury.risk.pool_stake.model.dto.StakeUserDTO;
import com.huobi.mercury.risk.pool_stake.model.dto.SubTaskCreateResDTO;
import com.huobi.mercury.risk.pool_stake.model.dto.UnStakeSubmitRemoveLPDTO;
import com.huobi.mercury.risk.pool_stake.model.qo.PoolStakeQO;
import com.huobi.mercury.risk.pool_stake.model.req.SubmitUnStakeTaskReq;
import com.huobi.mercury.risk.pool_stake.remote.DataWareRemoteService;
import com.huobi.mercury.risk.pool_stake.service.PoolStakeContractService;
import com.huobi.mercury.risk.pool_stake.service.PoolStakeService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.protocol.core.methods.response.Log;
import org.web3j.protocol.core.methods.response.TransactionReceipt;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.huobi.mercury.risk.infrastructure.common.Constants.EMPTY_ADDRESS;

/**
 * 项目抽象实现
 *
 * @author zhaoxiangyu
 * @since 2022/4/2 2:51 下午
 */
@Slf4j
@Data
public abstract class AbstractProjectService {

    @Resource
    protected PoolStakeConfig poolStakeConfig;
    @Resource
    protected EvmNodeServiceContext evmNodeServiceContext;
    @Resource
    protected PoolStakeContractService poolStakeContractService;
    @Resource
    protected PoolStakeService poolStakeService;
    @Resource
    protected DataWareRemoteService dataWareRemoteService;
    @Resource
    protected Erc20EventDecodeService erc20EventDecodeService;


    protected final ProjectCodeEnum projectCodeEnum;

    protected final ChainTypeEnum chainTypeEnum;

    /**
     * 提交取回的交易 返回hash
     */
    public abstract String submitWithdraw(PoolUnStakeSubTask subTask);

    /**
     * 提交 approve交易
     */
    public String submitApprove(PoolUnStakeSubTask subTask) {
        //1.获取到node
        ChainTypeEnum chainTypeEnum = ChainTypeEnum.getChainTypeEnum(subTask.getChain());
        AbstractEvmNodeActionService node = evmNodeServiceContext.getByChainType(chainTypeEnum);

        //2.查询提取数量
        String tokenAddress = subTask.getTokenAddress();
        String poolAddress = subTask.getPoolAddress();
        String userAddress = subTask.getUserAddress();
        int decimals = node.decimals(tokenAddress);
        Uint256 amount = new Uint256(subTask.getAmount().multiply(new BigDecimal(10).pow(decimals)).toBigInteger());
        //3.提交交易
        return poolStakeContractService.approve(tokenAddress, userAddress, poolAddress, amount, node);
    }

    /**
     * 处理 remove lp 类型交易
     */
    public String submitRemoveLP(PoolUnStakeSubTask subTask) {
        //各项目重新
        return null;
    }

    /**
     * 生成子任务 for 借贷还款
     */
    public SubTaskCreateResDTO generateSubTaskForLending(PoolUnStakeTask mainTask, SubmitUnStakeTaskReq param, BigDecimal expectAmount) {
        return null;
    }

    /**
     * 生成子任务 for 移除流动性
     */
    public SubTaskCreateResDTO generateSubTaskForRemoveLp(PoolUnStakeTask mainTask, SubmitUnStakeTaskReq param, BigDecimal tokenAmount) {

        //1.获取到链枚举
        ChainTypeEnum chainType = param.getChainTypeEnum();

        //2.查询当前账户剩余的lp数量
        BigDecimal balance = getBalance(param.getTokenAddress(), param.getUserAddress());
        log.info("User:{} Token:{} 当前用户钱包余额:{}", param.getUserAddress(), param.getTokenAddress(), balance.toPlainString());

        //3.如果余额满足则直接标记为成功
        if (balance.compareTo(tokenAmount) >= 0) {
            return SubTaskCreateResDTO.builder().res(true).remark("余额足够").build();
        }
        //4.余额不足够 则总从质押矿池查询余额
        PoolStakeQO stakeQO = PoolStakeQO
                .builder()
                .stakeOpTypeEnum(PoolStakeOperationTypeEnum.STAKE)
                .userAddress(param.getUserAddress())
                .tokenAddress(param.getTokenAddress())
                .chain(chainType.typeName)
                .build();
        List<PoolStake> poolStakeList = poolStakeService.getListByCondition(stakeQO);
        if (CollectionUtils.isEmpty(poolStakeList)) {
            return SubTaskCreateResDTO.builder().res(false).remark("LP TOKEN 余额不足 并且无质押记录 钱包余额: " + balance.toPlainString()).build();
        }
        //5.查询项目合约信息
        List<String> projectCodeList = poolStakeList.stream().map(PoolStake::getProjectCode).distinct().collect(Collectors.toList());
        Map<String, DictContractResp> projectDictMap = dataWareRemoteService.getProjectDictMapByAddress(projectCodeList);
        List<String> poolAddressList = poolStakeList.stream().map(PoolStake::getPoolAddress).distinct().collect(Collectors.toList());


        //6.封装初始数据
        List<UnStakeSubmitRemoveLPDTO> original = poolAddressList.stream().map(address -> {

            DictContractResp dictContractResp = projectDictMap.get(address);
            BigDecimal currentBalance = getStakeBalance(projectDictMap, chainType, address, param.getTokenAddress(), param.getUserAddress());
            log.info("质押金额:{} Pool:{} Token:{} UserAddress:{} ", currentBalance.toPlainString(), address, param.getTokenAddress(), param.getUserAddress());

            return UnStakeSubmitRemoveLPDTO
                    .builder()
                    .chainTypeEnum(ChainTypeEnum.getDataWareNameEnum(dictContractResp.getChain()))
                    .tokenAddress(param.getTokenAddress())
                    .poolAddress(address)
                    .balance(currentBalance)
                    .projectCode(dictContractResp.getProjectCode())
                    .amount(BigDecimal.ZERO)
                    .subIndex(param.getSubIndex())
                    .farmingApy(BigDecimal.ZERO)
                    .projectCode(dictContractResp.getProjectCode())
                    .build();
        }).collect(Collectors.toList());

        BigDecimal needAmount = tokenAmount.subtract(balance);
        //7.计算取回数量
        for (UnStakeSubmitRemoveLPDTO dto : original) {
            if (needAmount.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }
            BigDecimal opAmount = dto.getBalance().compareTo(needAmount) >= 0 ? needAmount : dto.getBalance();
            dto.setAmount(opAmount);
            needAmount = needAmount.subtract(opAmount);
        }
        //8.如果当前余额不满足需要 则任务置为失败
        if (needAmount.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal stakeBalance = original.stream().map(UnStakeSubmitRemoveLPDTO::getBalance).reduce(BigDecimal::add).orElse(new BigDecimal("-1"));
            return SubTaskCreateResDTO.builder().res(false).remark("LP TOKEN 余额不足 钱包余额: " + balance.toPlainString() + " 质押金额: " + stakeBalance.toPlainString()).build();
        }

        //9.封装任务
        List<PoolUnStakeSubTask> subTasks = original.stream()
                //过滤掉操作金额小于等于0的
                .filter($ -> $.getAmount().compareTo(BigDecimal.ZERO) > 0)
                .map(dto -> PoolUnStakeSubTask
                        .builder()
                        .taskId(mainTask.getId())
                        .opType(PoolUnStakeSubTaskOpTypeEnum.LP_WITHDRAW.name())
                        .status(PoolUnStakeSubTaskStatusEnum.INIT.name())
                        .chain(dto.getChainTypeEnum().typeName)
                        .amount(dto.getAmount())
                        .projectCode(dto.getProjectCode())
                        .poolAddress(dto.getPoolAddress())
                        .tokenAddress(dto.getTokenAddress())
                        .userAddress(param.getUserAddress())
                        .subIndex(param.getSubIndex())
                        .build()).collect(Collectors.toList());
        return SubTaskCreateResDTO.builder().res(true).subTaskList(subTasks).build();
    }

    /**
     * 生成子任务 for 矿池监控 此模板方法仅适用LPToken撤出 单币矿池不同标的差别较大 各项目重写
     */
    public SubTaskCreateResDTO generateSubTaskForPoolMonitor(PoolUnStakeTask mainTask, SubmitUnStakeTaskReq param) {
        //1.从质押记录里查询质押的用户
        List<StakeUserDTO> stakeUser = poolStakeService.getStakeUser(chainTypeEnum, param.getPoolAddress(), param.getTokenAddress());
        //2.如果没有质押额用户 任务直接成功
        if (CollectionUtils.isEmpty(stakeUser)) {
            return SubTaskCreateResDTO.builder().res(true).remark("矿池无质押记录 认为成功").build();
        }
        //3.查询项目合约信息 因为这里的维度是pool address 所以肯定只有一个 project code
        Map<String, DictContractResp> projectDictMapByAddress = dataWareRemoteService.getProjectDictMapByAddress(Lists.newArrayList(param.getProjectCode()));

        //4.有质押用户分别查询当前余额 计算此次拆分的余额 过滤掉为<=0的
        stakeUser = stakeUser.stream().peek(user -> {
            //当前余额
            BigDecimal stakeBalance = getStakeBalance(projectDictMapByAddress, chainTypeEnum, user.getPoolAddress(), user.getTokenAddress(), user.getUserAddress());
            BigDecimal amount = param.getPercent().multiply(stakeBalance).setScale(18, RoundingMode.DOWN);
            user.setStakeBalance(stakeBalance);
            user.setAmount(amount);
            log.info("撤出矿池 计算金额:{}", JSON.toJSONString(user));
        }).filter(user -> BigDecimal.ZERO.compareTo(user.getAmount()) < 0).collect(Collectors.toList());

        //5.封装子任务
        List<PoolUnStakeSubTask> poolUnStakeSubTasks = stakeUser.stream().map(stakeUserDTO -> {
            //5.1 查询子索引
            String subIndex = poolStakeService.getSubIndex(chainTypeEnum, stakeUserDTO.getPoolAddress(), stakeUserDTO.getUserAddress(), stakeUserDTO.getTokenAddress());
            PoolUnStakeSubTask subTask = PoolUnStakeSubTask
                    .builder()
                    .taskId(mainTask.getId())
                    .opType(PoolUnStakeSubTaskOpTypeEnum.LP_WITHDRAW.name())
                    .status(PoolUnStakeSubTaskStatusEnum.INIT.name())
                    .chain(chainTypeEnum.typeName)
                    .amount(stakeUserDTO.getAmount())
                    .projectCode(param.getProjectCode())
                    .poolAddress(stakeUserDTO.getPoolAddress())
                    .tokenAddress(stakeUserDTO.getTokenAddress())
                    .userAddress(stakeUserDTO.getUserAddress())
                    .subIndex(subIndex)
                    .build();
            return Lists.newArrayList(subTask);

        }).flatMap(Collection::stream).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(poolUnStakeSubTasks)) {
            return SubTaskCreateResDTO.builder().res(true).remark("暂无需要撤出的用户 认为成功").build();
        }
        return SubTaskCreateResDTO.builder().res(true).subTaskList(poolUnStakeSubTasks).build();
    }

    /**
     * 获取实际的取回数量
     */
    public BigDecimal getActualAmount(PoolUnStakeSubTask subTask) {
        return null;
    }

    /**
     * 查询质押金额 各项目单独处理
     */
    public BigDecimal getStakeBalance(Map<String, DictContractResp> projectDictMap, ChainTypeEnum chainTypeEnum, String poolAddress, String tokenAddress, String userAddress) {
        //获取节点
        AbstractEvmNodeActionService node = evmNodeServiceContext.getByChainType(chainTypeEnum);
        DictContractResp dictContractResp = projectDictMap.get(poolAddress);
        BigDecimal currentBalance = BigDecimal.ZERO;
        int decimals = node.decimals(tokenAddress);
        if (ContractTypeEnum.CHEF.getCode().equals(dictContractResp.getType()) ||
                ContractTypeEnum.SCHEF.getCode().equals(dictContractResp.getType())) {
            DictContractResp lpContract = projectDictMap.get(tokenAddress);
            Uint256 pid = new Uint256(Long.parseLong(lpContract.getPid()));
            ChefUserInfoDTO chefUserInfoDTO = poolStakeContractService.chefUserInfo(pid, new Address(userAddress), poolAddress, node);
            currentBalance = new BigDecimal(chefUserInfoDTO.getBalance().getValue()).divide(BigDecimal.TEN.pow(decimals), decimals, RoundingMode.DOWN);
        } else if (ContractTypeEnum.VAULT.getCode().equals(dictContractResp.getType())) {
            currentBalance = node.getBalance(poolAddress, userAddress, decimals);
        }
        return currentBalance;
    }

    /**
     * 查询余额
     */
    public BigDecimal getBalance(String tokenAddress, String userAddress) {
        AbstractEvmNodeActionService node = evmNodeServiceContext.getByChainType(chainTypeEnum);
        int decimals = node.decimals(tokenAddress);
        return node.getBalance(tokenAddress, userAddress, decimals);
    }

    /**
     * 构建质押记录
     */
    public PoolStake buildStakeRecord(UserLedgerRecordListRes res, PoolStakeOperationTypeEnum operationType) {
        if (operationType == PoolStakeOperationTypeEnum.STAKE || operationType == PoolStakeOperationTypeEnum.UN_STAKE) {
            return PoolStakeFactory.buildStakeFromStake(res, operationType);
        } else if (operationType == PoolStakeOperationTypeEnum.SUPPLY || operationType == PoolStakeOperationTypeEnum.REDEEM) {
            return PoolStakeFactory.buildStakeFromLending(res, operationType);
        } else if (operationType == PoolStakeOperationTypeEnum.ADD_LIQUIDITY || operationType == PoolStakeOperationTypeEnum.REMOVE_LIQUIDITY) {
            return PoolStakeFactory.buildStakeFromLP(res, operationType);
        }
        return null;
    }

    /**
     * 解析获得的代币数量
     */
    protected BigDecimal getAmount(PoolUnStakeSubTask subTask, String wrapperAddress) {
        //查询实际取回数量
        ChainTypeEnum chainTypeEnum = ChainTypeEnum.getChainTypeEnum(subTask.getChain());
        AbstractEvmNodeActionService node = evmNodeServiceContext.getByChainType(chainTypeEnum);
        TransactionReceipt transactionReceipt = node.getTransactionReceiptByTxHash(subTask.getTxHash());
        List<Log> logs = transactionReceipt.getLogs();
        //1.过滤只留erc20 transfer event
        List<Erc20TransferEventDTO> eventDTOList = logs.stream()
                .filter(log -> erc20EventDecodeService.isTransferEventLog(log))
                .map(log -> erc20EventDecodeService.decodeTransferEventLog(log))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(eventDTOList)) {
            return null;
        }
        BigInteger actualAmountOriginal;
        //2.如果是本币
        if (subTask.getTokenAddress().equals(EMPTY_ADDRESS)) {
            actualAmountOriginal = getNativeAmount(subTask, eventDTOList);
        } else {
            //过滤 token address  user address
            actualAmountOriginal = eventDTOList.stream().filter(event -> {
                //转的币是lp 并且to地址是用户地址
                return event.getTokenAddress().equalsIgnoreCase(subTask.getTokenAddress())
                        && event.getTo().equalsIgnoreCase(subTask.getUserAddress());
            }).map(Erc20TransferEventDTO::getValue).reduce(BigInteger::add).orElse(BigInteger.ZERO);
        }
        if (BigInteger.ZERO.compareTo(actualAmountOriginal) == 0) {
            return BigDecimal.ZERO;
        }
        int decimals = subTask.getTokenAddress().equals(EMPTY_ADDRESS) ? 18 : node.decimals(subTask.getTokenAddress());
        return AmountUtil.getAmountEther(actualAmountOriginal, decimals);
    }

    /**
     * 解析链本币获得数量
     */
    protected BigInteger getNativeAmount(PoolUnStakeSubTask subTask, List<Erc20TransferEventDTO> eventDTOList) {
        return null;
    }

    public String pool(ChainTypeEnum chainTypeEnum, String clpTokenAddress) {
        return StringUtils.EMPTY;
    }
}
