package com.huobi.mercury.dataware.job;

import com.alibaba.fastjson.JSON;
import com.huobi.mercury.dataware.model.po.DictProject;
import com.huobi.mercury.dataware.service.DictProjectService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Created on 2022/6/17.
 *
 * @author cy
 */
@Slf4j
@Component
public class DictProjectManagerJob {

    @Autowired
    private DictProjectService dictProjectService;

    @XxlJob("dictProjectManagerJob")
    public void dictProjectManagerJob(String json) {
        DictProject project = JSON.parseObject(json, DictProject.class);
        boolean b = dictProjectService.updateById(project);
        log.info("update for {} result {}", project.getId(), b);
    }
}
