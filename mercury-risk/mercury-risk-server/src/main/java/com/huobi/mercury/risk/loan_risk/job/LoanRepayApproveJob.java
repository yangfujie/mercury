package com.huobi.mercury.risk.loan_risk.job;

import com.alibaba.fastjson.JSON;
import com.huobi.mercury.risk.loan_risk.entity.LoanRepaySubTask;
import com.huobi.mercury.risk.loan_risk.enums.LoanRepaySubTaskStatusEnum;
import com.huobi.mercury.risk.loan_risk.service.LoanRepayJobService;
import com.huobi.mercury.risk.loan_risk.service.LoanRepaySubTaskService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * 还款
 */
@Slf4j
@Component
public class LoanRepayApproveJob {

    @Resource
    private LoanRepaySubTaskService loanRepaySubTaskService;

    @Resource
    private LoanRepayJobService loanRepayJobService;

    @XxlJob("LoanRepayApproveJob")
    public void action(){

        log.info("借贷子任务 检查还款任务开始");

        final List<LoanRepaySubTask> actionList = loanRepaySubTaskService.getByStatus(LoanRepaySubTaskStatusEnum.APPROVED);
        if (CollectionUtils.isEmpty(actionList)){
            log.info("借贷子任务 查还款任务没有需要执行的数据");
            return;
        }

        for (LoanRepaySubTask subTask : actionList){
            try{
                loanRepayJobService.approve(subTask);
            }catch(Exception e){
                log.error("借贷子任务 申请还款异常 -> {}, message -> {}", JSON.toJSONString(subTask), e.getMessage(), e);
            }
        }

        log.info("借贷子任务 检查还款任务结束");
    }

}
