package com.huobi.mercury.dataware.controller;


import com.huobi.mercury.dataware.service.UserProjectSingleLatestService;
import com.huobi.mercury.dataware.service.UserProjectSingleService;
import com.huobi.mercury.dataware.vo.UserProjectSingleResponse;
import com.huobi.mercury.dataware.vo.UserProjectSnapshotRequest;
import com.huobi.mercury.support.common.result.ApiResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户单币项目信息快照表 前端控制器
 *
 * @author cy
 * @since 2022-02-23
 */
@RestController
@RequestMapping("/api/v1/user-project-single")
public class UserProjectSingleController {

    @Autowired
    private UserProjectSingleService userProjectSingleService;
    @Autowired
    private UserProjectSingleLatestService userProjectSingleLatestService;

    @PostMapping("/latest")
    public ApiResult<List<UserProjectSingleResponse>> latest(@RequestBody UserProjectSnapshotRequest request) {
        //return ApiResult.success(userProjectSingleService.latestSnapshot(request));
        return ApiResult.success(userProjectSingleLatestService.latest(request));
    }


}
