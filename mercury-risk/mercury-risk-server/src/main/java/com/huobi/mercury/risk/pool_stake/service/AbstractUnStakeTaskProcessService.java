package com.huobi.mercury.risk.pool_stake.service;


import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.huobi.mercury.risk.infrastructure.contract.node.EvmNodeServiceContext;
import com.huobi.mercury.risk.pool_stake.entity.PoolUnStakeSubTask;
import com.huobi.mercury.risk.pool_stake.entity.PoolUnStakeTask;
import com.huobi.mercury.risk.pool_stake.enums.PoolUnStakeSubTaskOpTypeEnum;
import com.huobi.mercury.risk.pool_stake.enums.PoolUnStakeSubTaskStatusEnum;
import com.huobi.mercury.risk.pool_stake.enums.PoolUnStakeTaskBizTypeEnum;
import com.huobi.mercury.risk.pool_stake.enums.PoolUnStakeTaskStatusEnum;
import com.huobi.mercury.risk.pool_stake.remote.DataWareRemoteService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 任务抽象封装
 *
 * @author zhaoxiangyu
 * @since 2022/3/5 3:27 下午
 */
@Data
@Slf4j
public abstract class AbstractUnStakeTaskProcessService {
    @Resource
    protected PoolUnStakeSubTaskService poolUnStakeSubTaskService;
    @Resource
    protected PoolUnStakeTaskService poolUnStakeTaskService;
    @Resource
    protected UnStakeSubTaskProcessServiceContext subTaskServiceContext;
    @Resource
    protected DataWareRemoteService dataWareRemoteService;
    @Resource
    protected PoolStakeContractService poolStakeContractService;
    @Resource
    protected EvmNodeServiceContext evmNodeServiceContext;

    /**
     * 类型
     */
    private final PoolUnStakeTaskBizTypeEnum bizTypeEnum;

    public abstract void taskInitProcess(PoolUnStakeTask unStakeTask);

    public void taskRunningProcess(PoolUnStakeTask unStakeTask) {
        log.info("拆除矿池任务执行 start..{}", JSON.toJSONString(unStakeTask));
        //1.查询子任务
        List<PoolUnStakeSubTask> subTaskList = poolUnStakeSubTaskService.getByTaskId(unStakeTask.getId());
        //2.遍历处理子任务
        List<String> statusList = processSubTask(subTaskList);
        //3.根据子任务状态更新主任务状态
        List<String> middleStatus = Lists.newArrayList(PoolUnStakeSubTaskStatusEnum.INIT.name(),
                PoolUnStakeSubTaskStatusEnum.RUNNING.name());
        if (!Collections.disjoint(middleStatus, statusList) || CollectionUtils.isEmpty(statusList)) {
            //中间态不做处理
            return;
        } else if (statusList.size() <= 1 && statusList.contains(PoolUnStakeSubTaskStatusEnum.SUCCESS.name())) {
            //全成功则为成功
            PoolUnStakeTask update = PoolUnStakeTask.builder()
                    .id(unStakeTask.getId()).status(PoolUnStakeTaskStatusEnum.SUCCESS.name()).build();
            poolUnStakeTaskService.updateById(update);
        } else if (statusList.contains(PoolUnStakeSubTaskStatusEnum.FAILED.name())) {
            PoolUnStakeTask update = PoolUnStakeTask.builder()
                    .id(unStakeTask.getId()).status(PoolUnStakeTaskStatusEnum.FAILED.name()).build();
            poolUnStakeTaskService.updateById(update);
        }
        log.info("拆除矿池任务执行 end");
    }

    protected List<String> processSubTask(List<PoolUnStakeSubTask> subTaskList) {

        //1.按用户分组
        Map<String, List<PoolUnStakeSubTask>> subTaskMap = subTaskList.stream().collect(Collectors.groupingBy(PoolUnStakeSubTask::getUserAddress));

        //2.按用户分组并发执行
        return subTaskMap.entrySet().parallelStream().map(entry -> {
            List<PoolUnStakeSubTask> poolUnStakeSubTasks = entry.getValue();
            try {
                //3.安优先级排序顺序执行
                poolUnStakeSubTasks.sort(Comparator.comparing(PoolUnStakeSubTask::getPriority));
                String beforeStatus = "";
                for (PoolUnStakeSubTask poolUnStakeSubTask : poolUnStakeSubTasks) {
                    PoolUnStakeSubTaskOpTypeEnum opType = PoolUnStakeSubTaskOpTypeEnum.getByName(poolUnStakeSubTask.getOpType());
                    AbstractUnStakeSubTaskProcessService subService = subTaskServiceContext.getByBizType(opType);
                    //4.如果前置任务是失败的 那当前任务直接失败
                    if (PoolUnStakeSubTaskStatusEnum.FAILED.name().equals(beforeStatus)) {
                        poolUnStakeSubTask.setRemark("前置任务失败");
                        subService.subTaskErrorProcess(poolUnStakeSubTask);
                    } else if (PoolUnStakeSubTaskStatusEnum.INIT.name().equals(poolUnStakeSubTask.getStatus())) {
                        //5.中间态的执行具体任务 直接跳出循环
                        subService.subTaskInitProcess(poolUnStakeSubTask);
                        break;
                    } else if (PoolUnStakeSubTaskStatusEnum.RUNNING.name().equals(poolUnStakeSubTask.getStatus())) {
                        //5.同上
                        subService.subTaskRunningProcess(poolUnStakeSubTask);
                        break;
                    }
                    //6.当前任务终态 进行下一个任务
                    beforeStatus = poolUnStakeSubTask.getStatus();
                }
                return poolUnStakeSubTasks.stream().map(PoolUnStakeSubTask::getStatus).collect(Collectors.toList());
            } catch (Exception e) {
                log.info("执行子任务失败:{}", JSON.toJSONString(entry), e);
            }
            return poolUnStakeSubTasks.stream().map(PoolUnStakeSubTask::getStatus).collect(Collectors.toList());
        }).flatMap(Collection::stream).distinct().collect(Collectors.toList());
    }

}
