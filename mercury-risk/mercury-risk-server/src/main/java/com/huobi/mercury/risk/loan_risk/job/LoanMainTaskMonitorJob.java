package com.huobi.mercury.risk.loan_risk.job;

import com.alibaba.fastjson.JSON;
import com.huobi.mercury.risk.loan_risk.entity.LoanRepayMainTask;
import com.huobi.mercury.risk.loan_risk.enums.LoanRepayMainTaskStatusEnum;
import com.huobi.mercury.risk.loan_risk.service.LoanRepayJobService;
import com.huobi.mercury.risk.loan_risk.service.LoanRepayMainTaskService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * 主任务状态维护
 */
@Slf4j
@Component
public class LoanMainTaskMonitorJob {

    @Resource
    private LoanRepayJobService loanRepayJobService;

    @Resource
    private LoanRepayMainTaskService loanRepayMainTaskService;

    @XxlJob("LoanMainTaskMonitorJob")
    public void action(){

        log.info("借贷主任务维护任务开始");

        final List<LoanRepayMainTask> list = loanRepayMainTaskService.getByStatus(LoanRepayMainTaskStatusEnum.PROCESSING);
        if (CollectionUtils.isEmpty(list)){
            log.info("借贷主任务维护任务结束, 没有需要维护的主Task");
            return;
        }

        for (LoanRepayMainTask mainTask : list){

            try{
                loanRepayJobService.mainTaskFinished(mainTask);
            }catch(Exception e){
                log.error("借贷主Task异常 -> {}, message -> {}", JSON.toJSONString(mainTask), e.getMessage(), e);
            }
        }

        log.info("借贷主Task维护任务结束");
    }
}
