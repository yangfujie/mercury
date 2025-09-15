package com.huobi.mercury.risk.lp_management.mapper.generate;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huobi.mercury.risk.lp_management.entity.MultiLpInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 多币信息表 Mapper 接口
 *
 * @author zhaoxiangyu
 * @since 2022-06-30
 */
@Mapper
public interface MultiLpInfoMapper extends BaseMapper<MultiLpInfo> {

    int updateOnOff(@Param("id")  Long id,@Param("onOff") Integer onOff);

}
