package com.huobi.mercury.bas.dto.alarm;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 钱包余额告警
 *
 * @author xueqi
 * @date 2022/6/8
 */
@Data
public class WalletBalanceAlaram {
	// 钱包地址
	private String                                           userAddress;
	// 账户名称
	private String                                           acctName;
	// 钱包总资产
	private BigDecimal                                       totalAsset;
	// 钱包余额
	private BigDecimal                                       balance;
	// 已投出资产
	private BigDecimal                                       investedAssets;
	// 链数据
	private List<WalletBalanceChainAlarmInfo> chainInfoList;

	@Data
	public static class WalletBalanceChainAlarmInfo {
		// 所属链
		private String                                chain;
		// 总资产
		private BigDecimal                            totalAsset;
		// 主链余额
		private BigDecimal                            mainChainBalance;
		// 已投出资产
		private BigDecimal                            investedAssets;
		// token余额信息
		private List<TokenBalanceInfo> tokenInfoList;
	}

	@Data
	public static class TokenBalanceInfo {
		// 币种
		private String     symbol;
		// 数量
		private BigDecimal amount;
		// 价值
		private BigDecimal value;
	}
}
