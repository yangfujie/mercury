package com.huobi.mercury.bas.dto.monitor;

import com.huobi.mercury.bas.enums.DataRateTrendType;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author xueqi
 * @date 2022/3/17
 */
@Data
public class LedgerInvestDestApySnapshotMonitorDTO extends AbstractSnapshotMonitorDTO {
	/**
	 * 矿池apy信息集合
	 */
	private List<PoolApyInfo> poolApyInfoList;

	/**
	 * 矿池apy信息
	 */
	@Data
	public static class PoolApyInfo {
		/**
		 * 矿池名称
		 */
		private String     poolName;

		/**
		 * 矿池类型
		 */
		private String 		poolType;
		/**
		 * farming apy - single lp lending均有该字段
		 */
		private BigDecimal farmingApy      = BigDecimal.ZERO;
		/**
		 * trading apy - lp有该字段
		 */
		private BigDecimal tradingApy      = BigDecimal.ZERO;
		/**
		 * lend apy - lending有该字段
		 */
		private BigDecimal lendApy         = BigDecimal.ZERO;
		/**
		 * borrow apy - lending有该字段
		 */
		private BigDecimal borrowApy       = BigDecimal.ZERO;
		/**
		 * farming apy - 趋势
		 */
		private String     farmingApyTrend = DataRateTrendType.none.name();
	}
}
