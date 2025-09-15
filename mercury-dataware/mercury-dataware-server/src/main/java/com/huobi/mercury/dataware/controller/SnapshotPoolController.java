package com.huobi.mercury.dataware.controller;


import com.huobi.mercury.dataware.manager.SnapshotPoolManager;
import com.huobi.mercury.dataware.model.po.PoolLatest;
import com.huobi.mercury.dataware.service.PoolLatestService;
import com.huobi.mercury.dataware.service.SnapshotPoolService;
import com.huobi.mercury.dataware.vo.SnapshotPoolReq;
import com.huobi.mercury.dataware.vo.SnapshotPoolResp;
import com.huobi.mercury.dataware.vo.SnapshotPoolSummayResponse;
import com.huobi.mercury.dataware.vo.SnapshotResp;
import com.huobi.mercury.support.common.result.ApiResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 矿池快照；暂时只包含单币质押、双币LP质押两种类型 前端控制器
 *
 * @author yfj
 * @since 2022-02-23
 */
@RestController
@RequestMapping("/api/v1/snapshot-pool")
@Slf4j
public class SnapshotPoolController {

    @Resource
    private SnapshotPoolService     snapshotPoolService;

    @Resource
    private PoolLatestService poolLatestService;

    @Autowired
    private SnapshotPoolManager     snapshotPoolManager;

    /**
     * 获取矿池快照
     */
    @GetMapping("/{chain}/{contractAddr}/{poolAddress}")
    public ApiResult<SnapshotResp> getSnapshotPool(@PathVariable("chain") String chain,@PathVariable("contractAddr") String contractAddr,@PathVariable("poolAddress") String poolAddress) {
        log.info("矿池快照: req: {}", contractAddr);
        SnapshotResp resp = snapshotPoolService.getSnapshotByContractAddr(chain,contractAddr,poolAddress);
        return ApiResult.success(resp);
    }

    @GetMapping("/latest")
    public ApiResult<List<SnapshotPoolResp>> latest() {
        //return ApiResult.success(snapshotPoolService.latestSnapshot());
        return ApiResult.success(poolLatestService.latest());
    }


    @PostMapping("/latestByReq")
    public ApiResult<List<SnapshotPoolResp>> latestByReq(@RequestBody SnapshotPoolReq request) {
        return ApiResult.success(snapshotPoolService.latestSnapshotByReq(request));
    }

    @GetMapping("/latestWithLendingByReq")
    public ApiResult<SnapshotPoolSummayResponse> latestWithLendingByReq(@RequestParam @NotBlank String projectCode, @RequestParam String token0, String token1) {
        return ApiResult.success(snapshotPoolManager.latestWithLendingByReq(projectCode, token0, token1));
    }

}
