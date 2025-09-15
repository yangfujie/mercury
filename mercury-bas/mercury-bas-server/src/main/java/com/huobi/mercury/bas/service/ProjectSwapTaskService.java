package com.huobi.mercury.bas.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.huobi.mercury.bas.common.Constants;
import com.huobi.mercury.bas.config.AutoClaimSwapProperties;
import com.huobi.mercury.bas.controller.request.TransactionPathReq;
import com.huobi.mercury.bas.controller.response.TransactionPathRes;
import com.huobi.mercury.bas.controller.response.common.TokenInfo;
import com.huobi.mercury.bas.dto.SubIndexRelatedInfo;
import com.huobi.mercury.bas.enums.NumberAsBooleanEnum;
import com.huobi.mercury.bas.enums.TaskResultEnum;
import com.huobi.mercury.bas.enums.TxnStatusEnum;
import com.huobi.mercury.bas.manager.SymbolPriceManager;
import com.huobi.mercury.bas.manager.TranscationPathManager;
import com.huobi.mercury.bas.manager.contract.ContractFactory;
import com.huobi.mercury.bas.manager.contract.Erc20;
import com.huobi.mercury.bas.manager.http.HoogleApi;
import com.huobi.mercury.bas.persistence.dao.ProjectClaimBatchDAO;
import com.huobi.mercury.bas.persistence.dao.ProjectSwapTaskDAO;
import com.huobi.mercury.bas.persistence.entity.*;
import com.huobi.mercury.support.common.result.BizException;
import com.huobi.mercury.support.common.utils.BigDecimalUtils;
import com.huobi.mercury.support.redis.SeqNoService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.helpers.MessageFormatter;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Created on 2022/5/16.
 *
 * @author cy
 */
@Slf4j
@Service
public class ProjectSwapTaskService {

    @Autowired
    private ProjectSwapTaskDAO projectSwapTaskDAO;
    @Autowired
    private ProjectClaimBatchDAO projectClaimBatchDAO;
    @Autowired
    private ProjectCliamSwapConfigService projectCliamSwapConfigService;
    @Autowired
    private ProjectSubIndexService projectSubIndexService;
    @Autowired
    private TxnService txnService;
    @Autowired
    private SeqNoService seqNoService;
    @Autowired
    private TranscationPathManager transcationPathManager;
    @Autowired
    private DictCommonService dictCommonService;
    @Autowired
    private TxnRecordService txnRecordService;
    @Autowired
    private SymbolPriceManager symbolPriceManager;

    @Resource
    private AutoClaimSwapProperties autoClaimSwapProperties;


    public List<ProjectSwapTaskEntity> init(ProjectClaimBatchEntity batch) {
        log.info("swap task init: {}", JSON.toJSONString(batch));
        List<ProjectSwapTaskEntity> result = new ArrayList<>();

        // 检查是否开启swap
        if (!NumberAsBooleanEnum.isTure(batch.getEnableSwap())) {
            log.info("skip swap init, enable swap false, batchNo： {} ", batch.getBatchNo());
            return new ArrayList<>();
        }

        // 检查 reward info
        if (batch.getRewardInfo().isEmpty()) {
            log.info("skip swap init, rewardInfo invalid, batchNo: {}, rewardInfo: {}", batch.getBatchNo(), batch.getRewardInfo());
            return new ArrayList<>();
        }

        List<ProjectSwapTaskEntity> projectSwapTaskEntities = buildTask(batch);
        for (ProjectSwapTaskEntity record : projectSwapTaskEntities) {
//            enrichPath(record);
            enrichGas(record);
            result.add(record);
            log.info("saved swap task: {}", JSON.toJSONString(record));
            projectSwapTaskDAO.insertSelective(record);
        }
        return result;
    }

    /**
     * 拷贝任务内容，重新生成taskNo
     * @param taskNo
     * @return
     */
    public ProjectSwapTaskEntity copy(String taskNo) {
        ProjectSwapTaskEntity task = queryByTaskNo(taskNo);
        if (null == task) {
            throw new RuntimeException("can not find swapTask " + taskNo);
        }
        ProjectSwapTaskEntity insert = new ProjectSwapTaskEntity();
        insert.setTaskNo(genTaskNo());
        BeanUtils.copyProperties(task, insert, "id", "taskNo", "swapResult", "createTime", "modifiedTime");
        if (StringUtils.isBlank(insert.getOriginalTaskNo())) {
            insert.setOriginalTaskNo(taskNo);
        }
        projectSwapTaskDAO.insertSelective(insert);
        return insert;
    }

    public void process(String taskNo) {
        log.info("swap task process: {}", taskNo);
        ProjectSwapTaskEntity task = queryByTaskNo(taskNo);
        if (null == task) {
            throw new RuntimeException("can not find swapTask " + taskNo);
        }
        ProjectClaimBatchEntity batch = projectClaimBatchDAO.selectByPrimaryKey(task.getBatchId());
        if (null == batch) {
            throw new RuntimeException("can not find batch " + task.getBatchId());
        }

        if (!Objects.equals(task.getSwapResult(), TaskResultEnum.INITIAL.getCode())) {
            throw new BizException(taskNo + " 状态异常");
        }

        try {
            // 重新获取 balance 填入reward amount
            // enrichRewardAmountWithBalance(task);
            // 重新填入batch里面真实领取
            task.setRewardAmount(
                    batch.getRewardInfo().stream().filter(i -> task.getRewardToken().equals(i.getSymbol())).findFirst().map(TokenInfo::getAmount).orElse(BigDecimal.ZERO)
            );
            task.setSwapResult(TaskResultEnum.PROCESS.getCode());
            projectSwapTaskDAO.updateByPrimaryKeySelective(task);
            batch.setSwapResult(TaskResultEnum.PROCESS.getCode());
            projectClaimBatchDAO.updateByPrimaryKeySelective(batch);

            // 重新获取最优path信息
            enrichPath(batch, task);

            List<TxnService.TxnWrapper> swapTxnWrapper = getSwapTxnWrapper(batch, task);
            for (TxnService.TxnWrapper txnWrapper : swapTxnWrapper) {
                if (null != txnWrapper) {
                    txnWrapper.send();
                }
            }
        } catch (Exception e) {
            log.info("{} task process fail", taskNo, e);
            task.setSwapResult(TaskResultEnum.FAIL.getCode());
            projectSwapTaskDAO.updateByPrimaryKeySelective(task);
            batch.setSwapResult(TaskResultEnum.FAIL.getCode());
            projectClaimBatchDAO.updateByPrimaryKeySelective(batch);
            throw e;
        }
    }

    public ProjectSwapTaskEntity queryByTaskNo(String taskNo) {
        ProjectSwapTaskEntityExample example = new ProjectSwapTaskEntityExample();
        example.createCriteria()
                .andTaskNoEqualTo(taskNo);
        return projectSwapTaskDAO.selectByExample(example).stream().findFirst().orElse(null);
    }

    public List<ProjectSwapTaskEntity> queryByBatchNo(String batchNo) {
        ProjectSwapTaskEntityExample example = new ProjectSwapTaskEntityExample();
        example.createCriteria()
                .andBatchNoEqualTo(batchNo);
        return projectSwapTaskDAO.selectByExample(example);
    }

    public long count(String batchNo, TaskResultEnum... status) {
        ProjectSwapTaskEntityExample example = new ProjectSwapTaskEntityExample();
        ProjectSwapTaskEntityExample.Criteria criteria = example.createCriteria()
                .andBatchNoEqualTo(batchNo);
        if (null != status && status.length > 0) {
            criteria.andSwapResultIn(Arrays.stream(status).map(TaskResultEnum::getCode).collect(Collectors.toList()));
        }
        return projectSwapTaskDAO.countByExample(example);
    }

    private List<ProjectSwapTaskEntity> buildTask(ProjectClaimBatchEntity batch) {
        List<ProjectSwapTaskEntity> result = new ArrayList<>();
        List<TokenInfo> supplyInfo = batch.getSupplyInfo();
        List<String> supplyTokenSymbols = supplyInfo.stream().map(TokenInfo::getSymbol).collect(Collectors.toList());
        List<TokenInfo> rewardTokenInfos = batch.getRewardInfo();
//        List<String> rewardTokenSymbols = rewardTokenInfos.stream().map(TokenInfo::getSymbol).collect(Collectors.toList());

        if (batch.getConfigId() > 0) {
            // 有个性化配置 根据配置划分对话比例
            List<ProjectSwapConfigEntity> projectSwapConfigEntities = projectCliamSwapConfigService.querySwapConfigList(batch.getConfigId());
            for (ProjectSwapConfigEntity projectSwapConfigEntity : projectSwapConfigEntities) {
                result.add(
                        commonBuilder(batch)
                                .rewardToken(projectSwapConfigEntity.getRewardToken())
                                .rewardAmount(
                                        rewardTokenInfos.stream().filter(i -> i.getSymbol().equals(projectSwapConfigEntity.getRewardToken())).findFirst().map(TokenInfo::getAmount).orElse(BigDecimal.ZERO)
                                )
                                .swapRate(projectSwapConfigEntity.getSwapRate())
                                .targetToken(projectSwapConfigEntity.getTargetToken())
                                .build()
                );
            }
        } else { // 无个性化配置
            // 获取存款币种关联借贷项目
            SubIndexRelatedInfo subIndexRelatedInfo = projectSubIndexService.queryRelatedProjectInfo(
                    batch.getUserAddress(),
                    batch.getChainCode(),
                    batch.getProjectCode(),
                    supplyTokenSymbols
            );
            // 有关联借贷项目 根据关联借贷划分兑换比例
            if (null != subIndexRelatedInfo && null != subIndexRelatedInfo.getRelatedSupplyInfoList() && !subIndexRelatedInfo.getRelatedSupplyInfoList().isEmpty()) {
                for (TokenInfo rewardTokenInfo : rewardTokenInfos) {
                    for (SubIndexRelatedInfo.RelatedSupplyInfo relatedSupplyInfo : subIndexRelatedInfo.getRelatedSupplyInfoList()) {
                        result.add(
                                commonBuilder(batch)
                                        .rewardToken(rewardTokenInfo.getSymbol())
                                        .rewardTokenAddress(rewardTokenInfo.getAddress())
                                        .rewardAmount(rewardTokenInfo.getAmount())
                                        .swapRate(relatedSupplyInfo.getSupplyRate())
                                        .targetToken(relatedSupplyInfo.getSupplyToken())
                                        .build()
                        );
                    }
                }
            } else { // 无关联借贷 根据存入的价值划分兑换比例
                BigDecimal totalValue = BigDecimalUtils.sum(supplyInfo.stream().map(item -> {
                    if (null != item.getValue()) {
                        return item.getValue();
                    }
                    BigDecimal amount = Optional.ofNullable(item.getAmount()).orElse(BigDecimal.ZERO);
                    BigDecimal price = Optional.ofNullable(item.getPrice()).orElse(BigDecimal.ZERO);
                    return amount.multiply(price);
                }).collect(Collectors.toList()));
                if (totalValue.compareTo(BigDecimal.ZERO) > 0) {
                    for (TokenInfo rewardTokenInfo : rewardTokenInfos) {
                        for (TokenInfo supply : supplyInfo) {
                            BigDecimal supplyValue = Optional.ofNullable(supply.getValue()).orElse(Optional.ofNullable(supply.getAmount()).orElse(BigDecimal.ZERO).multiply(
                                    Optional.ofNullable(supply.getPrice()).orElse(BigDecimal.ZERO)
                            ));
                            result.add(
                                    commonBuilder(batch)
                                            .rewardToken(rewardTokenInfo.getSymbol())
                                            .rewardTokenAddress(rewardTokenInfo.getAddress())
                                            .rewardAmount(rewardTokenInfo.getAmount())
                                            .swapRate(supplyValue.divide(totalValue, 6, RoundingMode.HALF_UP))
                                            .targetToken(supply.getSymbol())
                                            .build()
                            );
                        }
                    }
                } else {
                    log.info("存入价值是0，跳过swap");
                }
            }
        }

        if (result.isEmpty()) {
            return result;
        }

        // 过滤掉 奖励币种 和 目标币种 相同的task
        result = result.stream().filter(i -> !i.getRewardToken().equals(i.getTargetToken())).collect(Collectors.toList());

        // 先补充地址信息
        for (ProjectSwapTaskEntity item : result) {
            enrichTokenAddress(item);
        }

        return result;
    }

    private void enrichTokenAddress(ProjectSwapTaskEntity task) {
        if (StringUtils.isBlank(task.getRewardTokenAddress())) {
            DictTokenEntity token = dictCommonService.getToken(task.getChainCode(), task.getRewardToken());
            if (null == token) {
                throw new RuntimeException(MessageFormatter.format("can not find address for {} {}", task.getChainCode(), task.getRewardToken()).getMessage());
            } else {
                task.setRewardTokenAddress(token.getAddress());
            }
        }
        if (StringUtils.isBlank(task.getTargetTokenAddress())) {
            DictTokenEntity token = dictCommonService.getToken(task.getChainCode(), task.getTargetToken());
            if (null == token) {
                throw new RuntimeException(MessageFormatter.format("can not find address for {} {}", task.getChainCode(), task.getTargetToken()).getMessage());
            } else {
                task.setTargetTokenAddress(token.getAddress());
            }
        }
    }

    private void enrichPath(ProjectClaimBatchEntity batch, ProjectSwapTaskEntity task) {
        TokenInfo inTokenInfo = batch.getRewardInfo().stream().filter(i -> i.getAddress().equalsIgnoreCase(task.getRewardTokenAddress())).findFirst().orElse(null);
        if (null == inTokenInfo) {
            throw new RuntimeException("can not find reward info in batch");
        }
        BigInteger inAmount = inTokenInfo.getAmount().multiply(task.getSwapRate()).movePointRight(inTokenInfo.getDecimals()).toBigInteger();

        List<TransactionPathReq> transactionPathReqs = List.of(
                TransactionPathReq.builder()
                        .chainId(task.getChainCode())
                        .userAddr(task.getUserAddress())
                        .tokenInSymbol(task.getRewardToken())
                        .tokenInAddr(task.getRewardTokenAddress())
                        .tokenOutSymbol(task.getTargetToken())
                        .tokenOutAddr(task.getTargetTokenAddress())
//                                .inAmount(task.getRewardAmount().multiply(task.getSwapRate()))
                        .inAmount(new BigDecimal(inAmount))
                        .build()
        );

        log.info("[auto_claim] getBestTransPath: {}", JSON.toJSONString(transactionPathReqs));
        // 批量查询兑换路径
        List<TransactionPathRes> bestTransPath = transcationPathManager.getBestTransPath(transactionPathReqs);
        log.info("[auto_claim] getBestTransPath result: {}", JSON.toJSONString(bestTransPath));
        // 找不到最优路径处理
        if (null == bestTransPath ||
                bestTransPath.isEmpty() ||
                StringUtils.isBlank(bestTransPath.get(0).getRouterAddr()) ||
                bestTransPath.get(0).getTokenPaths().isEmpty()
        ) {
            log.info("best swap path fail: {}", JSON.toJSONString(bestTransPath));
            throw new RuntimeException(MessageFormatter.format("best swap path fail: {}", JSON.toJSONString(bestTransPath)).getMessage());
        }
        TransactionPathRes bestPath = bestTransPath.get(0);
        List<HoogleApi.PairDexTokenInfo> tokenPaths = bestPath.getTokenPaths();
        HoogleApi.PairDexTokenInfo pairDexTokenInfo = tokenPaths.get(tokenPaths.size() - 1);
        task.setTaskContract(bestPath.getRouterAddr());
        task.setPath(JSON.toJSONString(bestPath.getTokenPaths()));
        task.setTargetAmount(bestPath.getReceive().movePointLeft(pairDexTokenInfo.getDecimal()));
    }

    private void enrichGas(ProjectSwapTaskEntity task) {
        BigInteger swapGas = BigInteger.ZERO;
        // 先取本地 成功状态 相同task 最高gasUsed
        BigInteger localGas = queryMaxGasUsed(task.getChainCode(), task.getRewardToken(), task.getTargetToken());
        if (null == localGas) {
            swapGas = BigInteger.valueOf(autoClaimSwapProperties.getMinSwapGas());
//            List<TxnService.TxnWrapper> swapTxnWrappers = getSwapTxnWrapper(task);
//            if (swapTxnWrappers.isEmpty()) {
//                // swap 预估gas失败处理
//                throw new RuntimeException("getSwapTxnWrapper empty");
//            }
//            swapGas = BigDecimalUtils.sum(
//                    swapTxnWrappers.stream().map(
//                            i -> new BigDecimal(i.estimateGas())
//                    ).collect(Collectors.toList())
//            ).toBigInteger();
        } else {
            // gas 上浮处理
            swapGas = new BigDecimal(localGas).multiply(
                    BigDecimal.ONE.add(BigDecimal.valueOf(autoClaimSwapProperties.getGasAddedRatio()))
            ).toBigInteger();
        }
        task.setGasUsed(swapGas.longValue());
    }

    private void enrichRewardAmountWithBalance(ProjectSwapTaskEntity task) {
        try {
            Erc20 erc20 = ContractFactory.of(task.getChainCode()).build(Erc20.class, task.getRewardTokenAddress(), null);
            BigInteger balance = erc20.balanceOf(task.getUserAddress()).send();

            if (balance.compareTo(BigInteger.ZERO) <= 0) {
                throw new BizException(
                        MessageFormatter.arrayFormat("{} {} {} 余额不足", List.of(task.getUserAddress(), task.getChainCode(), task.getRewardToken()).toArray()).getMessage()
                );
            }

            List<HoogleApi.PairDexTokenInfo> bestPath = JSON.parseObject(task.getPath(), new TypeReference<List<HoogleApi.PairDexTokenInfo>>() {});
            HoogleApi.PairDexTokenInfo inToken = bestPath.get(0);
            task.setRewardAmount(new BigDecimal(balance).movePointLeft(inToken.getDecimal()));
        } catch (Exception e) {
            throw new RuntimeException(
                    MessageFormatter.format("fetch balance of {} {} failed", task.getChainCode(), task.getRewardToken()).getMessage(),
                    e
            );
        }
    }

    private List<TxnService.TxnWrapper> getSwapTxnWrapper(ProjectClaimBatchEntity batch, ProjectSwapTaskEntity task) {
        // 路由地址
        String routerAddress = task.getTaskContract();
        List<HoogleApi.PairDexTokenInfo> bestPath = JSON.parseObject(task.getPath(), new TypeReference<List<HoogleApi.PairDexTokenInfo>>() {});
        List<String> path = bestPath.stream().map(HoogleApi.PairDexTokenInfo::getAddr).collect(Collectors.toList());
        HoogleApi.PairDexTokenInfo inToken = bestPath.get(0);
        HoogleApi.PairDexTokenInfo outToken = bestPath.get(bestPath.size() - 1);

        TokenInfo inTokenInfo = batch.getRewardInfo().stream().filter(i -> i.getAddress().equalsIgnoreCase(task.getRewardTokenAddress())).findFirst().orElse(null);
        if (null == inTokenInfo) {
            throw new RuntimeException("can not find reward info in batch");
        }

        BigDecimal amountIn =  inTokenInfo.getAmount().multiply(task.getSwapRate());
        BigDecimal targetAmount = task.getTargetAmount().multiply(BigDecimal.ONE.subtract(BigDecimal.valueOf(autoClaimSwapProperties.getSlippage())));
        log.info("[auto_claim] online swap \n" +
                        "{}({}) ==> {}({})\n" +
                "amountIn: {} * {} = {}\n" +
                "amountMinOut: {} * (1 - {}) = {}",
                task.getRewardToken(),
                task.getRewardTokenAddress(),
                task.getTargetToken(),
                task.getTargetTokenAddress(),

                inTokenInfo.getAmount(),
                task.getSwapRate(),
                amountIn,

                task.getTargetAmount(),
                autoClaimSwapProperties.getSlippage(),
                targetAmount
                );
        return txnService.swap(
                true,
                task.getTaskNo(),
                task.getChainCode(),
                task.getUserAddress(),
                routerAddress,
                task.getRewardToken(),  // 为了辅助确认是否是链本币
                task.getTargetToken(),  // 同上
                path,
                amountIn.movePointRight(inToken.getDecimal()).toBigInteger(),
                targetAmount.movePointRight(outToken.getDecimal()).toBigInteger()
        );
    }

    private ProjectSwapTaskEntity.ProjectSwapTaskEntityBuilder commonBuilder(ProjectClaimBatchEntity batch) {
        return ProjectSwapTaskEntity.builder()
                .batchNo(batch.getBatchNo())
                .batchId(batch.getId())
                .taskNo(genTaskNo())
                .userAddress(batch.getUserAddress())
                .projectCode(batch.getProjectCode())
                .chainCode(batch.getChainCode())
                .creator(batch.getCreator())
                .creatorName(batch.getCreatorName());
    }

    /**
     * 获取历史成功兑换任务中最大的 gasUsed
     *
     * @param chainCode
     * @return
     */
    private BigInteger queryMaxGasUsed(String chainCode, String rewardToken, String targetToken) {
        ProjectSwapTaskEntityExample example = new ProjectSwapTaskEntityExample();
        example.createCriteria()
                .andChainCodeEqualTo(chainCode)
                .andRewardTokenEqualTo(rewardToken)
                .andTargetTokenEqualTo(targetToken)
                .andSwapResultEqualTo(TaskResultEnum.SUCCESS.getCode());
        example.setOrderByClause("gas_used desc");
        example.setLimit(1);
        List<ProjectSwapTaskEntity> projectSwapTaskEntities = projectSwapTaskDAO.selectByExample(example);
        BigInteger result = projectSwapTaskEntities.stream().map(ProjectSwapTaskEntity::getGasUsed).map(BigInteger::valueOf).findFirst().orElse(null);
        log.info("[auto_claim] queryMaxGasUsed for swap chainCode:{}, rewardToken: {} targetToken: {}, result: {}", chainCode, rewardToken, targetToken, result);
        return result;
    }

    protected String genTaskNo() {
        return seqNoService.getLongSeqNo(Constants.PREFIX_TASK_SWAP);
    }

    /**
     * swap task 状态回调
     * @param taskNo
     * @return
     */
    public Long onStatusChange(String taskNo) {

        // 1. 查询txn表，获取taskNo所有关联的txn list
        List<TransactionRecordEntity> recordEntities = txnRecordService.queryByTaskNo(taskNo);

        // 2.1 如果 txn list 的状态都能成功，则更新task 表 记录为成功；
        // 	  如果存在失败或者被覆盖状态，则更新task表记录为失败；否则不处理。
        // 失败数量
        long count_fail = recordEntities
                .stream()
                .filter(transactionRecordEntity ->
                        TxnStatusEnum.FAILED.getCode().compareTo(transactionRecordEntity.getTxnStatus()) == 0)
                .count();
        // 成功数量
        long count_success = recordEntities
                .stream()
                .filter(transactionRecordEntity ->
                        TxnStatusEnum.SUCCESS.getCode().compareTo(transactionRecordEntity.getTxnStatus()) == 0)
                .count();

        // 2.2 更新task状态
        if (count_fail > 0) {
            finalStatus(taskNo, TaskResultEnum.FAIL);
        } else if (count_success == recordEntities.size()) {
            finalStatus(taskNo, TaskResultEnum.SUCCESS);
            // claim success to refresh reward info
            refreshRewardInfo(taskNo);
        }

        // task
        ProjectSwapTaskEntity entity = queryByTaskNo(taskNo);

        return Objects.nonNull(entity) ? entity.getBatchId() : 0L;
    }

    /**
     * 更新 reward Info + GasUsed
     * @param taskNo
     */
    private void refreshRewardInfo(String taskNo) {

        ProjectSwapTaskEntity task = queryByTaskNo(taskNo);
        if (null == task) {
            throw new RuntimeException("can not find swapTask " + taskNo);
        }
        ProjectClaimBatchEntity batch = projectClaimBatchDAO.selectByPrimaryKey(task.getBatchId());
        if (null == batch) {
            throw new RuntimeException("can not find batch " + task.getBatchId());
        }

        // txn 记录
        List<TransactionRecordEntity> recordEntities = txnRecordService.queryByTaskNo(taskNo);

        // gasUsed list
        List<BigDecimal> used = recordEntities
                .stream()
                .filter(recordEntity -> TxnStatusEnum.SUCCESS.getCode().compareTo(recordEntity.getTxnStatus()) == 0)
                .map(recordEntity -> new BigDecimal(recordEntity.getGasUsed()))
                .collect(Collectors.toList());

        // target_amount
        List<BigDecimal> totalTargetAmount = recordEntities
                .stream()
                .filter(recordEntity -> TxnStatusEnum.SUCCESS.getCode().compareTo(recordEntity.getTxnStatus()) == 0)
                .map(recordEntity -> {
                    DictTokenEntity tokenEntity = dictCommonService.getTokenByAddress(recordEntity.getChainCode(), task.getTargetTokenAddress());
                    return new BigDecimal(
                            txnService.wrapperReceipt(recordEntity.getChainCode(), recordEntity.getHash())
                                    .getReceivedTokenAmount(task.getTargetTokenAddress())
                    ).movePointLeft(Objects.nonNull(tokenEntity.getDecimals()) ? tokenEntity.getDecimals().intValue() : 0);
                })
                .collect(Collectors.toList());

        // 更新task
        ProjectSwapTaskEntity taskUpdate = ProjectSwapTaskEntity.builder()
                .id(task.getId())
                .gasUsed(BigDecimalUtils.sum(used).longValue())
                .targetAmount(BigDecimalUtils.sum(totalTargetAmount))
                .build();
        projectSwapTaskDAO.updateByPrimaryKeySelective(taskUpdate);
    }

    /**
     * task置为终态
     * @param taskNo
     * @param resultEnum
     */
    public void finalStatus(String taskNo, TaskResultEnum resultEnum) {
        log.info("[ProjectSwapTaskService] [finalStatus] taskNo: {}, status: {}", taskNo, resultEnum);
        ProjectSwapTaskEntity task = queryByTaskNo(taskNo);
        if (null == task) {
            throw new RuntimeException("can not find swapTask " + taskNo);
        }
        ProjectClaimBatchEntity batch = projectClaimBatchDAO.selectByPrimaryKey(task.getBatchId());
        if (null == batch) {
            throw new RuntimeException("can not find batch " + task.getBatchId());
        }

        ProjectSwapTaskEntity entity = ProjectSwapTaskEntity.builder()
                .swapResult(resultEnum.getCode())
                .build();

        ProjectSwapTaskEntityExample example = new ProjectSwapTaskEntityExample();
        ProjectSwapTaskEntityExample.Criteria criteria = example.createCriteria();
        criteria.andIdEqualTo(task.getId());
        // 原数据不是已取消情况
        if (TaskResultEnum.CANCEL.getCode().compareTo(task.getSwapResult()) != 0) {
            // 只有过程中的状态才可以修改
            criteria.andSwapResultIn(Arrays.asList(
                    TaskResultEnum.INITIAL.getCode(),
                    TaskResultEnum.PROCESS.getCode(),
                    TaskResultEnum.FAIL.getCode()
            ));
        } else {
            // 原数据是已取消，状态只允许修改为 成功
            if (TaskResultEnum.SUCCESS.getCode().compareTo(resultEnum.getCode()) != 0) {
                return;
            }
            criteria.andSwapResultEqualTo(TaskResultEnum.CANCEL.getCode());
        }

        projectSwapTaskDAO.updateByExampleSelective(entity, example);
    }

    /**
     * 根据 BatchId 查询 list
     * @param batchId
     * @return
     */
    public List<ProjectSwapTaskEntity> queryByBatchId(long batchId) {
        ProjectSwapTaskEntityExample example = new ProjectSwapTaskEntityExample();
        example.createCriteria()
                .andBatchIdEqualTo(batchId);
        return projectSwapTaskDAO.selectByExample(example);
    }

    public  List<ProjectSwapTaskEntity> querySubTask(String taskNo) {
        ProjectSwapTaskEntityExample example = new ProjectSwapTaskEntityExample();
        example.createCriteria()
                .andOriginalTaskNoEqualTo(taskNo);
        return projectSwapTaskDAO.selectByExample(example);
    }

    /**
     * 重试task 替换 原始task
     * @param entities
     * @param <T>
     * @return
     */
    public <T> List<T> getSwapTaskWithRetry(List<T> entities, Class<T> t) {

        List<ProjectSwapTaskEntity> taskEntities = entities
                .stream()
                .map(t1 -> {
                    String jsonString = JSONObject.toJSONString(t1);
                    ProjectSwapTaskEntity swapTaskEntity = JSONObject.parseObject(jsonString, ProjectSwapTaskEntity.class);
                    return swapTaskEntity;
                })
                .collect(Collectors.toList());

        // 原始task_list
        List<ProjectSwapTaskEntity> originalList = taskEntities
                .stream()
                .filter(swapTaskEntity ->
                        StringUtils.isBlank(swapTaskEntity.getOriginalTaskNo()))
                .collect(Collectors.toList());

        // 重试list
        List<ProjectSwapTaskEntity> reTryList = taskEntities
                .stream()
                .filter(swapTaskEntity ->
                        StringUtils.isNotBlank(swapTaskEntity.getOriginalTaskNo()))
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(reTryList)) {
            return buildT(originalList, t);
        }

        // 根据 originalTaskNo 分组
        Map<String, List<ProjectSwapTaskEntity>> reTryMap = reTryList
                .stream()
                .collect(Collectors.groupingBy(ProjectSwapTaskEntity::getOriginalTaskNo));

        // 将 原始Task 替换为最新的 retryTask
        List<ProjectSwapTaskEntity> remixList = originalList
                .stream()
                .map(swapTaskEntity -> {
                    List<ProjectSwapTaskEntity> reTries = reTryMap.get(swapTaskEntity.getTaskNo());
                    if (CollectionUtils.isEmpty(reTries)) {
                        return swapTaskEntity;
                    }
                    // 按照更新时间排序
                    reTries.sort(Comparator.comparing(ProjectSwapTaskEntity::getModifiedTime).reversed());
                    return reTries.get(0);
                })
                .collect(Collectors.toList());
        return buildT(remixList, t);

    }

    /**
     * 组装 res
     * @param originalList
     * @param <T>
     * @return
     */
    private <T> List<T> buildT(List<ProjectSwapTaskEntity> originalList, Class<T> t) {

        return originalList
                .stream()
                .map(swapTaskEntity ->
                        JSONObject.parseObject(JSONObject.toJSONString(swapTaskEntity), t))
                .collect(Collectors.toList());
    }
}
