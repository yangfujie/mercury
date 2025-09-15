package com.huobi.mercury.bas.controller;

import com.huobi.mercury.bas.controller.response.InvestMonitorProjectListResp;
import com.huobi.mercury.bas.controller.response.charts.*;
import com.huobi.mercury.bas.manager.InvestMonitorChartsManager;
import com.huobi.mercury.support.common.result.ApiResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 投资监控图表controller
 *
 * @author xueqi
 * @date 2022/3/16
 */
@RestController
@RequestMapping("/api/mgt/invest_monitor/")
public class InvestMonitorChartsController {

	@Resource
	private InvestMonitorChartsManager investMonitorChartsManager;

	/**
	 * 投资项目列表
	 *
	 * @param userAddr
	 * @return
	 */
	@GetMapping("invest_project_list")
	public ApiResult<List<InvestMonitorProjectListResp>> investMonitorProjectList(String userAddr) throws Exception {
		List<InvestMonitorProjectListResp> resp = investMonitorChartsManager.investMonitorProjectList(userAddr);
		return ApiResult.success(resp);
	}

	/**
	 * 查询无常损失监控数据
	 *
	 * @param userAddr
	 * @param projectCode
	 * @param chain
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	@GetMapping("charts/impermanent_lose")
	public ApiResult<InvestImpermanentLoseChartsResp> investImpermanentLoseCharts(String userAddr,
	                                                                              @RequestParam(required = true) String projectCode,
	                                                                              @RequestParam(required = true) String chain,
	                                                                              @RequestParam(required = true) long startTime,
	                                                                              @RequestParam(required = true) long endTime) {
		InvestImpermanentLoseChartsResp resp = investMonitorChartsManager.investImpermanentLoseCharts(userAddr, projectCode, chain, startTime, endTime);
		return ApiResult.success(resp);
	}

	/**
	 * 平台借贷资金池监控
	 *
	 * @param userAddr
	 * @param projectCode
	 * @param chain
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	@GetMapping("charts/lending_fund_pool")
	public ApiResult<LedgerLendingFundPoolChartsResp> ledgerLendingFundPoolCharts(String userAddr,
	                                                                              @RequestParam(required = true) String projectCode,
	                                                                              @RequestParam(required = true) String chain,
	                                                                              @RequestParam(required = true) long startTime,
	                                                                              @RequestParam(required = true) long endTime) {
		LedgerLendingFundPoolChartsResp resp = investMonitorChartsManager.ledgerLendingFundPoolCharts(userAddr, projectCode, chain, startTime, endTime);
		return ApiResult.success(resp);
	}

	/**
	 * 账户借贷健康度
	 *
	 * @param userAddr
	 * @param chain
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	@GetMapping("charts/lending_health")
	public ApiResult<LedgerLendingHealthChartsResp> ledgerLendingHealthCharts(String userAddr,
	                                                                          @RequestParam(required = true) String chain,
	                                                                          @RequestParam(required = true) long startTime,
	                                                                          @RequestParam(required = true) long endTime) {
		LedgerLendingHealthChartsResp resp = investMonitorChartsManager.ledgerLendingHealthCharts(userAddr, chain, startTime, endTime);
		return ApiResult.success(resp);
	}

	/**
	 * 投资标的APY
	 *
	 * @param userAddr
	 * @param projectCode
	 * @param chain
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	@GetMapping("charts/apy")
	public ApiResult<InvestMonitorApyChartsResp> investMonitorApyCharts(String userAddr,
	                                                                    @RequestParam(required = true) String projectCode,
	                                                                    @RequestParam(required = true) String chain,
	                                                                    @RequestParam(required = true) long startTime,
	                                                                    @RequestParam(required = true) long endTime) {
		InvestMonitorApyChartsResp resp = investMonitorChartsManager.investMonitorApyCharts(userAddr, projectCode, chain, startTime, endTime);
		return ApiResult.success(resp);
	}

	/**
	 * 投资标的TVL
	 *
	 * @param userAddr
	 * @param projectCode
	 * @param chain
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	@GetMapping("charts/tvl")
	public ApiResult<InvestMonitorTvlChartsResp> investMonitorTvlCharts(String userAddr,
	                                                                    @RequestParam(required = true) String projectCode,
	                                                                    @RequestParam(required = true) String chain,
	                                                                    @RequestParam(required = true) long startTime,
	                                                                    @RequestParam(required = true) long endTime) {
		InvestMonitorTvlChartsResp resp = investMonitorChartsManager.investMonitorTvlCharts(userAddr, projectCode, chain, startTime, endTime);
		return ApiResult.success(resp);
	}
}
