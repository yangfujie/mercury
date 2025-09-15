package com.huobi.mercury.risk.infrastructure.job;

import com.alibaba.fastjson.JSON;
import com.huobi.mercury.risk.infrastructure.dao.entity.CommonConfig;
import com.huobi.mercury.risk.infrastructure.service.CommonConfigService;
import com.huobi.mercury.risk.infrastructure.util.AssertUtil;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 修改配置状态
 */
@Component
@Slf4j
public class CommonConfigUpdateJob {
    @Resource
    private CommonConfigService commonConfigService;

    @XxlJob("commonConfigUpdate")
    public void commonConfigUpdate() {
        String jobParam = XxlJobHelper.getJobParam();
        CommonConfig update = JSON.parseObject(jobParam, CommonConfig.class);
        AssertUtil.notNull(update.getId(), "id不能为空");
        log.info("修改配置状态..{}", JSON.toJSONString(update));
        commonConfigService.updateById(update);
    }
}
