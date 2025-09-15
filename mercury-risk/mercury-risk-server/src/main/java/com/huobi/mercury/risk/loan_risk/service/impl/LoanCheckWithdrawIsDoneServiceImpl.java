package com.huobi.mercury.risk.loan_risk.service.impl;

import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.huobi.mercury.dataware.remote.TokenRemoteService;
import com.huobi.mercury.dataware.vo.TokenListRequest;
import com.huobi.mercury.dataware.vo.TokenResp;
import com.huobi.mercury.risk.infrastructure.common.Constants;
import com.huobi.mercury.risk.infrastructure.common.NumberConstant;
import com.huobi.mercury.risk.infrastructure.enums.ChainTypeEnum;
import com.huobi.mercury.risk.infrastructure.service.INotificationService;
import com.huobi.mercury.risk.infrastructure.util.ApiResultUtil;
import com.huobi.mercury.risk.loan_risk.dto.SubTaskUpdateStatusDTO;
import com.huobi.mercury.risk.loan_risk.entity.LoanItem;
import com.huobi.mercury.risk.loan_risk.entity.LoanRepayMainTask;
import com.huobi.mercury.risk.loan_risk.entity.LoanRepaySubTask;
import com.huobi.mercury.risk.loan_risk.enums.LoanRepayMainTaskSourceEnum;
import com.huobi.mercury.risk.loan_risk.enums.LoanRepaySubTaskStatusEnum;
import com.huobi.mercury.risk.loan_risk.enums.LoanSubTaskRepaySourceEnum;
import com.huobi.mercury.risk.loan_risk.service.LoanCheckWithdrawIsDoneService;
import com.huobi.mercury.risk.loan_risk.service.LoanItemService;
import com.huobi.mercury.risk.loan_risk.service.LoanRepayMainTaskService;
import com.huobi.mercury.risk.loan_risk.service.LoanRepaySubTaskService;
import com.huobi.mercury.risk.lp_management.entity.LpDetail;
import com.huobi.mercury.risk.lp_management.entity.LpDetailToken;
import com.huobi.mercury.risk.lp_management.entity.LpRemoveTaskRecord;
import com.huobi.mercury.risk.lp_management.entity.LpRemoveTasks;
import com.huobi.mercury.risk.lp_management.service.LpDetailService;
import com.huobi.mercury.risk.lp_management.service.LpDetailTokenService;
import com.huobi.mercury.risk.lp_management.service.LpRemoveTaskRecordService;
import com.huobi.mercury.risk.lp_management.service.LpRemoveTasksService;
import com.huobi.mercury.risk.pool_stake.enums.PoolUnStakeTaskBizTypeEnum;
import com.huobi.mercury.risk.pool_stake.enums.PoolUnStakeTaskStatusEnum;
import com.huobi.mercury.risk.pool_stake.model.dto.PoolUnStakeTaskDTO;
import com.huobi.mercury.risk.pool_stake.service.PoolUnStakeTaskService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TimeZone;
import java.util.stream.Collectors;


@Slf4j
@Service
public class LoanCheckWithdrawIsDoneServiceImpl implements LoanCheckWithdrawIsDoneService {

    @Autowired
    private LpRemoveTasksService lpRemoveTasksService;

    @Autowired
    private PoolUnStakeTaskService poolUnStakeTaskService;

    @Autowired
    private LpRemoveTaskRecordService lpRemoveTaskRecordService;

    @Autowired
    private INotificationService notificationService;

    @Autowired
    private LpDetailService lpDetailService;

    @Autowired
    private LoanItemService loanItemService;

    @Autowired
    private LoanRepayMainTaskService loanRepayMainTaskService;

    @Autowired
    private LpDetailTokenService lpDetailTokenService;

    @Autowired
    private TokenRemoteService tokenRemoteService;

    @Autowired
    private LoanRepaySubTaskService loanRepaySubTaskService;
    @Autowired
    private ObjectMapper objectMapper;

    @Transactional
    @Override
    public void doCheckWithdrawIsDone(LoanRepaySubTask subTask) {
        LoanSubTaskRepaySourceEnum sourceEnum = LoanSubTaskRepaySourceEnum.getByTypeName(subTask.getRepaySource());
        LoanRepayMainTask mainTask = loanRepayMainTaskService.getById(subTask.getMainTaskId());
        switch (sourceEnum) {
            case STAKE:
                PoolUnStakeTaskDTO stakeTask = poolUnStakeTaskService.getTaskByBizNo(subTask.getWithdrawTaskNo(), PoolUnStakeTaskBizTypeEnum.LENDING);
                if (!Objects.equals(stakeTask.getStatus(), PoolUnStakeTaskStatusEnum.FAILED.name())
                        && !Objects.equals(stakeTask.getStatus(), PoolUnStakeTaskStatusEnum.SUCCESS.name())) {
                    return;
                }
                if (Objects.equals(stakeTask.getStatus(), PoolUnStakeTaskStatusEnum.FAILED.name())) {
                    SubTaskUpdateStatusDTO statusDTO = new SubTaskUpdateStatusDTO();
                    statusDTO.setFailReason(stakeTask.getRemark());
                    loanRepaySubTaskService.updateStatusById(subTask.getId(), LoanRepaySubTaskStatusEnum.FAILED, statusDTO);
                    sendDingDing(mainTask, subTask, subTask.getRepayAmount(), "失败", stakeTask.getRemark(), JSONUtil.toJsonStr(stakeTask.getWithdrawHashList()));
                    return;
                }
                if (Objects.equals(stakeTask.getStatus(), PoolUnStakeTaskStatusEnum.SUCCESS.name())) {
                    Map<String, BigDecimal> withdrawAmountMap = stakeTask.getWithdrawAmountMap();
                    //维护实际取出与实际应还的最小值
                    BigDecimal withdrawAmount = withdrawAmountMap.get(subTask.getRepayTokenAddress().toLowerCase());
                    BigDecimal actualRepayAmount = withdrawAmount.compareTo(subTask.getRepayAmount()) >= NumberConstant.ZERO ?
                            subTask.getRepayAmount() : withdrawAmount;
                    SubTaskUpdateStatusDTO statusDTO = new SubTaskUpdateStatusDTO();
                    statusDTO.setActualRepayAmount(actualRepayAmount);
                    loanRepaySubTaskService.updateStatusById(subTask.getId(), LoanRepaySubTaskStatusEnum.READY, statusDTO);
                    sendDingDing(mainTask, subTask, withdrawAmount, "成功", "", JSONUtil.toJsonStr(stakeTask.getWithdrawHashList()));
                    return;
                }
                break;
            case LP:
                LpRemoveTasks lpTask = lpRemoveTasksService.getByTaskNo(subTask.getWithdrawTaskNo());
                List<LpRemoveTaskRecord> taskRecords = lpRemoveTaskRecordService.findByTaskNo(lpTask.getTaskNo());
                if (!Objects.equals(lpTask.getStatus(), LpRemoveTasks.TaskStatusEnum.FAILED.name())
                        && !Objects.equals(lpTask.getStatus(), LpRemoveTasks.TaskStatusEnum.SUCCESS.name())) {
                    return;
                }
                if (Objects.equals(lpTask.getStatus(), LpRemoveTasks.TaskStatusEnum.FAILED.name())) {
                    SubTaskUpdateStatusDTO statusDTO = new SubTaskUpdateStatusDTO();
                    statusDTO.setFailReason(lpTask.getRemark());
                    loanRepaySubTaskService.updateStatusById(subTask.getId(), LoanRepaySubTaskStatusEnum.FAILED, statusDTO);
                    String failedReason = taskRecords.stream().map(LpRemoveTaskRecord::getRemark).reduce((x, y) -> x + ";" + y).orElse(StringUtils.EMPTY);
                    sendDingDing(mainTask, subTask, subTask.getRepayAmount(), "失败", failedReason, JSONUtil.toJsonStr(taskRecords.stream().map(LpRemoveTaskRecord::getRemoveTrxHash).collect(Collectors.toList())));
                    return;
                }
                if (Objects.equals(lpTask.getStatus(), LpRemoveTasks.TaskStatusEnum.SUCCESS.name())) {
                    List<LpRemoveTaskRecord> chosenTasksRecords = taskRecords.stream().filter(record -> Objects.equals(record.getStatus(), LpRemoveTaskRecord.StatusEnum.SUCCESS)).collect(Collectors.toList());
                    //success的taskRecords为空,更新子任务为失败
                    if (CollectionUtils.isEmpty(chosenTasksRecords)) {
                        SubTaskUpdateStatusDTO statusDTO = new SubTaskUpdateStatusDTO();
                        statusDTO.setFailReason("lptask成功了，但是lp子任务没有执行成功的");
                        loanRepaySubTaskService.updateStatusById(subTask.getId(), LoanRepaySubTaskStatusEnum.FAILED, statusDTO);
                        sendDingDing(mainTask, subTask, subTask.getRepayAmount(), "失败", "lptask成功了，但是lp子任务没有执行成功的", JSONUtil.toJsonStr(taskRecords.stream().map(LpRemoveTaskRecord::getRemoveTrxHash).collect(Collectors.toList())));
                        return;
                    }
                    //获取实际拆除的数量
                    Long lpDetailId = Long.valueOf(subTask.getRepayTargetValue());
                    List<LpDetailToken> detailTokens = lpDetailTokenService.getByDetailIds(Lists.newArrayList(lpDetailId));
                    String tokenAddress = subTask.getRepayTokenAddress();
                    if (Objects.equals(tokenAddress, Constants.EMPTY_ADDRESS)) {
                        TokenListRequest request = new TokenListRequest();
                        request.setChain(ChainTypeEnum.getChainTypeEnum(mainTask.getChain()).getDataWareName());
                        request.setWrapper(true);
                        List<TokenResp> tokenResps = ApiResultUtil.dealResult(tokenRemoteService.list(request));
                        if (CollectionUtils.isNotEmpty(tokenResps)) {
                            tokenAddress = tokenResps.get(NumberConstant.ZERO).getAddress();
                        }
                    }
                    String finalTokenAddress = tokenAddress;
                    BigDecimal actualRepayAmount = BigDecimal.ZERO;
                    LpDetailToken lpDetailToken = detailTokens.stream().filter(token -> StringUtils.equalsIgnoreCase(token.getTokenAddress(), finalTokenAddress)).findFirst().orElse(null);
                    if (Objects.nonNull(lpDetailToken)) {
                        if (Objects.equals(lpDetailToken.getTokenName(), "token0")) {
                            actualRepayAmount = chosenTasksRecords.stream().map(item -> item.getTokenReceivedAmountsList(this.objectMapper).get(0)).reduce(BigDecimal.ZERO, BigDecimal::add);
                        } else if (Objects.equals(lpDetailToken.getTokenName(), "token1")) {
                            actualRepayAmount = chosenTasksRecords.stream().map(item -> item.getTokenReceivedAmountsList(this.objectMapper).get(1)).reduce(BigDecimal.ZERO, BigDecimal::add);
                        }
                    }
                    //更新subTask
                    //维护实际取出与实际应还的最小值
                    BigDecimal withdrawAmount = actualRepayAmount;
                    actualRepayAmount = actualRepayAmount.compareTo(subTask.getRepayAmount()) >= NumberConstant.ZERO ? subTask.getRepayAmount() : actualRepayAmount;
                    SubTaskUpdateStatusDTO statusDTO = new SubTaskUpdateStatusDTO();
                    statusDTO.setActualRepayAmount(actualRepayAmount);
                    loanRepaySubTaskService.updateStatusById(subTask.getId(), LoanRepaySubTaskStatusEnum.READY, statusDTO);
                    sendDingDing(mainTask, subTask, withdrawAmount, "成功", "", JSONUtil.toJsonStr(taskRecords.stream().map(LpRemoveTaskRecord::getRemoveTrxHash).collect(Collectors.toList())));
                    return;
                }
                break;
            default:
                break;
        }
    }

    private void sendDingDing(LoanRepayMainTask mainTask, LoanRepaySubTask subTask, BigDecimal actualRepayAmount, String result, String failReason, String hash) {
        String trigger = "";
        String head = "";
        if (Objects.equals(mainTask.getSource(), LoanRepayMainTaskSourceEnum.AUTO.getSource())) {
            trigger = "触发条件：触发自动还款—取回已投资产结果";
            head = "标题：触发自动还款—取回已投资产结果";
        } else {
            trigger = "触发条件：触发手动还款—取回已投资产结果";
            head = "标题：触发手动还款—取回已投资产结果";
        }
        List<LoanItem> loanItems = loanItemService.getByCondition(mainTask.getUserAddr(), mainTask.getProjectCode(), subTask.getRepayTokenSymbol());
        String pool = "";
        if (Objects.equals(subTask.getRepaySource(), LoanSubTaskRepaySourceEnum.STAKE.getTypeName())) {
            pool = subTask.getRepayTokenSymbol();
        } else {
            LpDetail lpDetail = lpDetailService.getById(Integer.valueOf(subTask.getRepayTargetValue()));
            pool = lpDetail.getLpName();
        }
        String content = "自动还款- 执行取回结果报警\n\n" +
                trigger + "\n" +
                head + "\n" +
                "执行结果：" + result + "\n" +
                "触发还款任务编号：" + mainTask.getTaskNo() + "\n" +
                "取回项目：" + subTask.getTargetProjectCode() + "\n" +
                "取回项目链：" + mainTask.getChain() + "\n" +
                "取回项目矿池：" + pool + "\n" +
                "取回资产币种：" + subTask.getRepayTokenSymbol() + "\n" +
                "取回数量：" + actualRepayAmount + "\n" +
                "取回资产价值：" + actualRepayAmount.multiply(subTask.getCurrentUsdValue()).setScale(loanItems.get(NumberConstant.ZERO).getDecimals(), RoundingMode.DOWN) + "\n" +
                "失败原因：" + failReason + "\n" +
                "哈希：" + hash + "\n" +
                "时间：" + DateFormatUtils.format(System.currentTimeMillis(), "yyyy-MM-dd HH:mm:ss", TimeZone.getTimeZone("GMT+08:00"));
        this.notificationService.sendLoanRiskGroupDingTalk(content);
    }
}
