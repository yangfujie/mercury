package com.huobi.mercury.dataware.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.huobi.mercury.dataware.common.config.HoogleProjectConfig;
import com.huobi.mercury.dataware.enums.LendingProjectCodeEnum;
import com.huobi.mercury.dataware.model.po.SnapshotLendingProject;
import com.huobi.mercury.dataware.vo.SnapshotLendingResp;

import java.util.List;

/**
 * 借贷项目快照 服务类
 *
 * @author yfj
 * @since 2022-02-25
 */
public interface SnapshotLendingProjectService extends IService<SnapshotLendingProject> {

    /**
     * 获取借贷项目信息
     *
     * @param projectCodeEnum
     * @param snapshotTime
     * @return
     */
    List<SnapshotLendingProject> leadingProjectInfoFromHoogle(LendingProjectCodeEnum projectCodeEnum, Long snapshotTime);


    /**
     * 获取借贷项目快照
     *
     * @param projectProperties
     * @param snapshotTime
     * @return
     */
    List<SnapshotLendingProject> snapshotLendingProjectsFromHoogle(HoogleProjectConfig.ProjectProperties projectProperties, Long snapshotTime);

    /**
     * 批量保存借贷项目信息
     *
     * @param projectCodeEnum
     * @param snapshotTime
     */
    void batchEnrichAndSave(LendingProjectCodeEnum projectCodeEnum,Long snapshotTime);

    Long latestSnapshotTime();

    List<SnapshotLendingResp> latestSnapshot();

    /**
     * 获取借贷项目快照
     * @param chain
     * @param contractAddr
     * @param tokenAddress
     * @return
     */
    SnapshotLendingResp getSnapshotByContractAddr(String chain,String contractAddr,String tokenAddress);

    /**
     * 查询矿池的最新快照
     * @param projectCode
     * @param symbol
     * @return
     */
    SnapshotLendingResp latestSnapshot(String projectCode, String symbol);
}
