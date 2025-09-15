package com.huobi.mercury.dataware.mapper;

import com.huobi.mercury.dataware.model.po.UserRewardSwap;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 领取收益兑换记录 Mapper 接口
 *
 * @author xpq
 * @since 2022-03-01
 */
@Mapper
public interface UserRewardSwapMapper extends BaseMapper<UserRewardSwap> {

    List<UserRewardSwap> querySumRewardSwap();

}
