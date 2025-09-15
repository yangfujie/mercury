package com.huobi.mercury.risk.loan_risk.service.impl;

import cn.hutool.json.JSONUtil;
import com.google.common.collect.Lists;
import com.huobi.framework.redis.RedisClient;
import com.huobi.mercury.dataware.enums.UserProjectLendingRecordTypeEnum;
import com.huobi.mercury.dataware.remote.UserProjectSnapshotRemoteService;
import com.huobi.mercury.dataware.vo.UserProjectLendingResponse;
import com.huobi.mercury.dataware.vo.UserProjectSnapshotRequest;
import com.huobi.mercury.risk.authuser.model.ModifyModel;
import com.huobi.mercury.risk.authuser.util.OperatorUtil;
import com.huobi.mercury.risk.infrastructure.common.NumberConstant;
import com.huobi.mercury.risk.infrastructure.enums.ChainTypeEnum;
import com.huobi.mercury.risk.infrastructure.enums.YesNoEnum;
import com.huobi.mercury.risk.infrastructure.util.ApiResultUtil;
import com.huobi.mercury.risk.infrastructure.util.JsonUtils;
import com.huobi.mercury.risk.loan_risk.dto.TransitValueDTO;
import com.huobi.mercury.risk.loan_risk.entity.Loan;
import com.huobi.mercury.risk.loan_risk.entity.LoanItem;
import com.huobi.mercury.risk.loan_risk.entity.LoanRepayMainTask;
import com.huobi.mercury.risk.loan_risk.entity.LoanRepaySubTask;
import com.huobi.mercury.risk.loan_risk.enums.LoanRepayMainTaskStatusEnum;
import com.huobi.mercury.risk.loan_risk.enums.LoanRepaySubTaskStatusEnum;
import com.huobi.mercury.risk.loan_risk.enums.LoanSubTaskRepaySourceEnum;
import com.huobi.mercury.risk.loan_risk.service.LoanRepayMainTaskService;
import com.huobi.mercury.risk.loan_risk.service.LoanRepayService;
import com.huobi.mercury.risk.loan_risk.service.LoanRepaySubTaskService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class LoanRepayServiceImpl implements LoanRepayService {

    private static final String LOAN_REPAY = "LOAN_REPAY_";

    @Autowired
    private LoanRepayMainTaskService loanRepayMainTaskService;

    @Autowired
    private UserProjectSnapshotRemoteService userProjectSnapshotRemoteService;

    @Autowired
    private LoanRepaySubTaskService loanRepaySubTaskService;

    @Autowired
    private RedisClient redisClient;

    @Value("${loan_repay.repay_redis_expire_time:1}")
    private Integer loanRepayRedisExpireTime;


    public boolean tryLock(String userAddr,String projectCode,String value){
        try {
            return this.redisClient.setIfNotExist(LOAN_REPAY+userAddr+"_"+projectCode, value, loanRepayRedisExpireTime, TimeUnit.HOURS);
        } catch (Exception e) {
            log.error(e.getMessage(), e.getCause());
            throw e;
        }
    }

    public boolean releaseLock(String userAddr,String projectCode,String value){
        try {
            String s = redisClient.get(LOAN_REPAY + userAddr + "_" + projectCode);
            if(!Objects.equals(s,value)){
                return false;
            }
            return this.redisClient.expireKey(LOAN_REPAY+userAddr+"_"+projectCode, NumberConstant.ZERO,TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error(e.getMessage(), e.getCause());
            throw e;
        }
    }

    @Transactional
    public void buildAndSaveMainTask(BigDecimal totalRepayValue, Loan loan,String taskNo){
        LoanRepayMainTask mainTask = new LoanRepayMainTask();
        mainTask.setTaskNo(taskNo);
        mainTask.setUserAddr(loan.getUserAddr());
        mainTask.setChain(loan.getChain());
        mainTask.setProjectCode(loan.getProjectCode());
        mainTask.setCurrentHealthRate(loan.getCurrentHealthRate());
        mainTask.setTotalRepayValue(totalRepayValue);
        mainTask.setAppointRepayToken(YesNoEnum.NO.getValue());
        mainTask.setAppointJson(StringUtils.EMPTY);
        mainTask.setStatus(LoanRepayMainTaskStatusEnum.INIT.getTypeName());
        OperatorUtil.buildCreatedAndModify(mainTask,OperatorUtil.getSysModifyModel());
        loanRepayMainTaskService.save(mainTask);
    }

    /**
     * 数仓获取折算抵押因子后的总价值
     * @param riskChain
     * @param userAddress
     * @param projectCode
     * @return
     */
    public BigDecimal getDepositValueByCollateralFactor(String riskChain,String userAddress,String projectCode) {
        UserProjectSnapshotRequest request = new UserProjectSnapshotRequest();
        request.setChain(ChainTypeEnum.getChainTypeEnum(riskChain).getDataWareName());
        request.setUserAddr(userAddress);
        request.setProjectCodes(Lists.newArrayList(projectCode));
        List<UserProjectLendingResponse> userProjectLendingResponses = ApiResultUtil.dealResult(userProjectSnapshotRemoteService.latestSnapshotLending(request));
        if(CollectionUtils.isEmpty(userProjectLendingResponses)){
            return BigDecimal.ZERO;
        }
        BigDecimal totalSupplyByFactor = BigDecimal.ZERO;
        if(Objects.equals(projectCode,"avax_defrost")){
            totalSupplyByFactor = userProjectLendingResponses.stream().filter(res -> Objects.equals(res.getType(), UserProjectLendingRecordTypeEnum.SUPPLY.getCode())).map(res -> (res.getAmount().multiply(res.getPrice()))
                    .divide(res.getCollateralFactor(), 4, RoundingMode.UP)).reduce(BigDecimal.ZERO, BigDecimal::add);
        }else{
            totalSupplyByFactor = userProjectLendingResponses.stream().filter(res -> Objects.equals(res.getType(), UserProjectLendingRecordTypeEnum.SUPPLY.getCode())).map(res -> (res.getAmount().multiply(res.getPrice()))
                    .multiply(res.getCollateralFactor()).setScale(4,RoundingMode.UP)).reduce(BigDecimal.ZERO,BigDecimal::add);
        }
        log.info("数仓获取折算抵押因子后的总价值,chain:{};userAddress:{};projectCode:{},totalSupplyByFactor:{},response:{}",riskChain,userAddress,projectCode
                , totalSupplyByFactor,JSONUtil.toJsonStr(userProjectLendingResponses));
        return totalSupplyByFactor;
    }


    public void buildAndSaveSubTask(LoanRepayMainTask mainTask, LoanItem item,BigDecimal subIndexRepayAmount,LoanSubTaskRepaySourceEnum sourceEnum){
        LoanRepaySubTask subTask = new LoanRepaySubTask();
        subTask.setMainTaskId(mainTask.getId());
        subTask.setSubTaskNo(System.currentTimeMillis() + "_" + item.getBorrowTokenSymbol());
        subTask.setSubIndex(item.getSubIndex());
        subTask.setRepayTokenSymbol(item.getBorrowTokenSymbol());
        subTask.setRepayTokenAddress(item.getBorrowTokenAddress());
        subTask.setCurrentUsdValue(item.getCurrentUsdValue());
        subTask.setRepayAmount(subIndexRepayAmount);
        subTask.setTargetProjectCode(item.getProjectCode());
        subTask.setRepaySource(sourceEnum.getTypeName());
        subTask.setRepayTokenDecimals(item.getDecimals());
        subTask.setPoolAddr(item.getPoolAddress());
        subTask.setStatus(LoanRepaySubTaskStatusEnum.INIT.getTypeName());
        ModifyModel sysModifyModel = OperatorUtil.getSysModifyModel();
        OperatorUtil.buildCreatedAndModify(subTask, sysModifyModel);
        loanRepaySubTaskService.save(subTask);
    }

    public void buildAndSaveSubTaskByTransitDTO(LoanRepayMainTask mainTask, TransitValueDTO transitValueDTO
            ,BigDecimal subIndexRepayAmount,BigDecimal removeLpAmount,Long lpDetailId,LoanSubTaskRepaySourceEnum sourceEnum){
        LoanRepaySubTask subTask = new LoanRepaySubTask();
        subTask.setMainTaskId(mainTask.getId());
        subTask.setSubTaskNo(System.currentTimeMillis()+"_"+transitValueDTO.getTokenSymbol());
        subTask.setSubIndex(transitValueDTO.getSubIndex());
        subTask.setRepayTokenSymbol(transitValueDTO.getTokenSymbol());
        subTask.setRepayTokenAddress(transitValueDTO.getTokenAddress());
        subTask.setCurrentUsdValue(transitValueDTO.getCurrentUsdValue());
        subTask.setRepayAmount(subIndexRepayAmount);
        subTask.setRepaySource(sourceEnum.getTypeName());
        subTask.setTargetProjectCode(transitValueDTO.getProjectCode());
        if(Objects.equals(sourceEnum,LoanSubTaskRepaySourceEnum.STAKE)){
            subTask.setRepayTargetValue(transitValueDTO.getPoolAddress());
        }else {
            subTask.setRepayTargetValue(String.valueOf(lpDetailId));
        }
        subTask.setRepayTokenDecimals(transitValueDTO.getTokenDecimal());
        subTask.setPoolAddr(transitValueDTO.getLoanPoolAddress());
        subTask.setStatus(LoanRepaySubTaskStatusEnum.INIT.getTypeName());
        if(Objects.nonNull(removeLpAmount)){
            subTask.setRemoveLpAmount(removeLpAmount);
        }
        ModifyModel sysModifyModel = OperatorUtil.getSysModifyModel();
        OperatorUtil.buildCreatedAndModify(subTask,sysModifyModel);
        loanRepaySubTaskService.save(subTask);
    }

}
