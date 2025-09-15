package com.huobi.mercury.bas.controller.response.charts;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author xueqi
 * @date 2022/3/16
 */
@Data
public class LedgerLendingHealthChartsResp {

	/**
	 * 数据更新时间
	 */
	private Long         dataUpdateTime;
	/**
	 * 图表数据集合
	 */
	private List<Charts> chartsList;

	/**
	 * 图表数据
	 */
	@Data
	public static class Charts {
		/**
		 * 数据时间
		 */
		private Long         dataTime;
		/**
		 * 项目资产列表
		 */
		private ProjectAsset projectAsset;
	}

	/**
	 * 项目信息
	 */
	@Data
	public static class ProjectAsset {
		/**
		 * 项目code
		 */
		private String          projectCode;
		/**
		 * 项目名称
		 */
		private String          projectName;
		/**
		 * 健康度
		 */
		private BigDecimal      healthRate;
		/**
		 * 项目矿池资产列表
		 */
		private List<PoolAsset> poolAssetList;
	}

	/**
	 * 矿池资产信息
	 */
	@Data
	public static class PoolAsset {
		/**
		 * 矿池名称
		 */
		private String     poolName;
		/**
		 * 矿池币种
		 */
		private String     poolSymbol;
		/**
		 * 总存入
		 */
		private BigDecimal totalSupply;
		/**
		 * 总存入价值
		 */
		private BigDecimal totalSupplyValue;
		/**
		 * 总借出
		 */
		private BigDecimal totalBorrow;
		/**
		 * 总借出价值
		 */
		private BigDecimal totalBorrowValue;
	}
}
