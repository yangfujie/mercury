package com.huobi.mercury.risk.infrastructure.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.huobi.mercury.risk.infrastructure.common.CommonResult;
import com.huobi.mercury.risk.infrastructure.dao.entity.SysLog;
import com.huobi.mercury.risk.infrastructure.dao.mapper.SysLogMapper;
import com.huobi.mercury.risk.infrastructure.enums.SysLogSourceEnum;
import com.huobi.mercury.risk.infrastructure.enums.SysLogTypeEnum;
import com.huobi.mercury.risk.infrastructure.service.SysLogService;
import com.huobi.mercury.risk.quantize.vo.SysLogPageReqVo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 *  服务实现类
 *
 * @author zhaoxiangyu
 * @since 2022-03-09
 */
@Service
public class SysLogServiceImpl extends ServiceImpl<SysLogMapper, SysLog> implements SysLogService {

    /**
     * 查询量化任务日志
     *
     * @param vo 业务ID
     * @return PAGE
     */
    @Override
    public CommonResult<?> findQuantizeLogPage(SysLogPageReqVo vo) {
        final LambdaQueryWrapper<SysLog> sysLogLambdaQueryWrapper = Wrappers.<SysLog>lambdaQuery()
                .eq(SysLog::getBusinessId, vo.getBusinessId())
                .eq(SysLog::getType, SysLogTypeEnum.QUANTIZE)
                .in(SysLog::getSource, List.of(SysLogSourceEnum.QUANTIZE_TASK_CLOSE.name(), SysLogSourceEnum.QUANTIZE_TASK_ENABLE.name()))
                .orderByDesc(SysLog::getCreateTime);

        PageInfo<SysLog> pageInfo = PageHelper.startPage(vo.getPageNum(), vo.getPageSize())
                .doSelectPageInfo(() ->
                        list(sysLogLambdaQueryWrapper)
                );
        final List<SysLog> collect = pageInfo.getList().stream().peek(v -> v.setSource(v.getSource().equals(SysLogSourceEnum.QUANTIZE_TASK_CLOSE.name()) ? "关闭" : "开启")).collect(Collectors.toList());
        pageInfo.setList(collect);
        return CommonResult.success(pageInfo);
    }
}
