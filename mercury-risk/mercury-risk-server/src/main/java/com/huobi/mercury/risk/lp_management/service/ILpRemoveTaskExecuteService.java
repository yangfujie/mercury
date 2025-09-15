package com.huobi.mercury.risk.lp_management.service;

import com.huobi.mercury.risk.lp_management.entity.LpRemoveTaskRecord;

/**
 * com.huobi.mercury.risk.lp_management
 *
 * @author zenghaifei
 * @version 1.0, 2022/2/22
 */
public interface ILpRemoveTaskExecuteService {

    void forkBatchTaskToTasks();

    void executeTasksUnstakingStep();

    void updateUnstakingTasksStatus();

    void executeTasksRemoveApprovingStep();

    void updateTasksRemoveApprovingStatus();

    void executeTasksRemovingStep();

    void updateTasksRemovingStatus();

    void updateBatchTaskStatus();

    void handleTransactionSuccessLpRemoveTaskRecord(LpRemoveTaskRecord record);
}
