package com.huobi.mercury.bas.controller.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author jinwd
 * @date 2022/2/27
 */
@Data
public class InvestmentRateHisResp {

	/**
	 * 当前资产投出率
	 */
	private InvestmentRate rateCurrent;

	/**
	 * 历史资产投出率
	 */
	private List<InvestmentRate> rateHis;

	@Data
	public static class InvestmentRate {
		/**
		 * 资产投出率
		 */
		private BigDecimal rate;
		/**
		 * 计算时间
		 */
		private long rateTime;
	}
}
