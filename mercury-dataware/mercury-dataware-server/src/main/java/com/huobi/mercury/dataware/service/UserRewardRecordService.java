package com.huobi.mercury.dataware.service;

import com.huobi.mercury.dataware.model.po.UserRewardRecord;
import com.baomidou.mybatisplus.extension.service.IService;
import com.huobi.mercury.dataware.model.bo.ClaimedReward;
import com.huobi.mercury.dataware.vo.ClaimedRewardResp;

import java.util.List;
import java.util.Map;

/**
 * 领取收益记录 服务类
 *
 * @author xpq
 * @since 2022-02-23
 */
public interface UserRewardRecordService extends IService<UserRewardRecord> {

    void batchSaveOrUpdateByHash(List<UserRewardRecord> userRewardRecords);

    Map<String, List<ClaimedReward>> queryUserClaimedRewards();

    Map<String, List<ClaimedRewardResp>> queryUserClaimedRewardsResp();

    Map<String, Map<String, ClaimedRewardResp>> queryUserRewardDetails(String chainInput, String userInput);

}
