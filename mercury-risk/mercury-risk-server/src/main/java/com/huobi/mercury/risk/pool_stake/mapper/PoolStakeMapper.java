package com.huobi.mercury.risk.pool_stake.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huobi.mercury.risk.pool_stake.entity.PoolStake;
import org.apache.ibatis.annotations.Mapper;

/**
 * 矿池质押表 Mapper 接口
 *
 * @author zhaoxiangyu
 * @since 2022-02-24
 */
@Mapper
public interface PoolStakeMapper extends BaseMapper<PoolStake> {

}
