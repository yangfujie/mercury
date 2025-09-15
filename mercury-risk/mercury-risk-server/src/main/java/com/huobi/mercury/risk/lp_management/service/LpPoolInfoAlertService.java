package com.huobi.mercury.risk.lp_management.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.huobi.mercury.risk.lp_management.entity.LpPoolInfoAlert;

import java.time.LocalDateTime;
import java.util.List;

/**
 * lp矿池信息表(钉钉报警使用) 服务类
 *
 * @author wangchong
 * @since 2022-06-17
 */
public interface LpPoolInfoAlertService extends IService<LpPoolInfoAlert> {

    LocalDateTime getLatestSnapshotTimeByProjectCodeAndPoolAddress(String projectCode,String poolAddress);

    List<LpPoolInfoAlert> getLatest(LocalDateTime snapshotTime, String proejctCode, String poolAddress);

//    void refLpOffsetAndDeepAlert();

}
