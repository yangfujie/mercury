package com.huobi.mercury.dataware.controller;


import com.huobi.mercury.dataware.model.po.UserRewardRecord;
import com.huobi.mercury.dataware.service.UserRewardRecordService;
import com.huobi.mercury.dataware.vo.ClaimedRewardResp;
import com.huobi.mercury.support.common.result.ApiResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 领取收益记录 前端控制器
 *
 * @author xpq
 * @since 2022-02-23
 */
@RestController
@RequestMapping("/dataware/user-reward-record")
@Slf4j
public class UserRewardRecordController {

    @Autowired
    private UserRewardRecordService rewardRecordService;

    @PostMapping("/queryRewardsByHash")
    public ApiResult<Map<String, List<ClaimedRewardResp>>> queryRewardsByHash(@RequestBody List<String> hashs) {
        if (CollectionUtils.isEmpty(hashs)) {
            return ApiResult.success(new HashMap<>());
        }
        return ApiResult.success(rewardRecordService.lambdaQuery()
                .in(UserRewardRecord::getTrxHash, hashs)
                .list().stream().collect(Collectors.toMap(UserRewardRecord::getTrxHash, item -> {
                    ClaimedRewardResp resp = new ClaimedRewardResp();
                    resp.setChain(item.getChain());
                    resp.setTokenAddr(item.getRewardAddr());
                    resp.setTokenSymbol(item.getRewardSymbol());
                    resp.setTokenAmount(item.getAmount());
                    resp.setPrice(item.getPrice());
                    return Stream.of(resp).collect(Collectors.toList());
                }, (a,b) -> {
                    a.addAll(b);
                    return a;
                })));
    }

    @RequestMapping("/queryUserClaimedRewards")
    public ApiResult<Map<String, List<ClaimedRewardResp>>> queryUserClaimedRewards() {
        return ApiResult.success(rewardRecordService.queryUserClaimedRewardsResp());
    }

    @RequestMapping("/queryUserRewardDetails")
    public ApiResult<Map<String, Map<String, ClaimedRewardResp>>> queryUserRewardDetails(String chainInput, String userInput) {
        return ApiResult.success(rewardRecordService.queryUserRewardDetails(chainInput, userInput));
    }

}
