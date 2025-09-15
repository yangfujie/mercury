package com.huobi.mercury.dataware.controller.api;


import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.huobi.mercury.dataware.model.po.DictProject;
import com.huobi.mercury.dataware.service.DictProjectService;
import com.huobi.mercury.dataware.vo.ProjectListRequest;
import com.huobi.mercury.support.common.result.ApiResult;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

/**
 * 项目字典表 前端控制器
 *
 * @author xpq
 * @since 2022-02-23
 */
@RestController
@RequestMapping("/api/v1/project")
public class DictProjectController {

    @Autowired
    private DictProjectService projectService;

    @RequestMapping("/list")
    public ApiResult<List<DictProject>> list(@RequestBody ProjectListRequest request) {
        if (StringUtils.isNotBlank(request.getProjectCode()) && request.getProjectCodes() != null) {
            request.getProjectCodes().add(request.getProjectCode());
            request.setProjectCode(null);
        }

        return ApiResult.success(
                projectService.list(
                        Wrappers.lambdaQuery(DictProject.class)
                                .eq(StringUtils.isNotBlank(request.getChain()), DictProject::getChain, request.getChain())
                                .eq(StringUtils.isNotBlank(request.getProjectCode()), DictProject::getProjectCode, request.getProjectCode())
                                .in(CollectionUtils.isNotEmpty(request.getProjectCodes()), DictProject::getProjectCode, request.getProjectCodes())
                                .eq(Objects.nonNull(request.getEnable()), DictProject::getEnable, request.getEnable())
                                .eq(Objects.nonNull(request.getId()), DictProject::getId, request.getId())
                )
        );
    }

}
