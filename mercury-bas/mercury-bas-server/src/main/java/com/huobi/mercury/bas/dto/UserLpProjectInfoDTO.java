package com.huobi.mercury.bas.dto;

import com.huobi.mercury.bas.persistence.entity.UserProjectLpEntityWithBLOBs;
import com.huobi.mercury.support.common.utils.BigDecimalUtils;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * @author xueqi
 * @date 2022/2/25
 */
@Getter
@Accessors(fluent = true)
public class UserLpProjectInfoDTO {
	/**
	 * 用户地址
	 */
	private String                       userAddr;
	/**
	 * 投资链code
	 */
	private String                       chain;
	/**
	 * 投资项目code
	 */
	private String                       projectCode;
	/**
	 * 矿池名称
	 */
	private String                       poolName;
	/**
	 * 矿池地址
	 */
	private String     poolAddress;
	/**
	 * 组LP的token信息
	 */
	private LpTokenInfoWrapper           lpTokenInfoWrapper;
	/**
	 * 待领取奖励信息
	 */
	private LpPendingRewardInfoWrapper   lpPendingRewardInfoWrapper;
	/**
	 * 已领取奖励信息
	 */
	private LpClaimedRewardInfoWrapper   lpClaimedRewardInfoWrapper;
	/**
	 * 拆LP TradingFee信息
	 */
	private LpTradingFeeInfoWrapper      lpTradingFeeInfoWrapper;
	/**
	 * LP预估无常损益信息
	 */
	private LpImpermanentLossInfoWrapper lpImpermanentLossInfoWrapper;
	/**
	 * lp数量
	 */
	private BigDecimal lpAmount;

	public UserLpProjectInfoDTO() {
	}

	public UserLpProjectInfoDTO(UserProjectLpEntityWithBLOBs entity) {
		this.userAddr = entity.getUserAddr();
		this.chain = entity.getChain();
		this.projectCode = entity.getProjectCode();
		this.poolName = entity.getPoolName();
		this.poolAddress = entity.getPoolAddress();

		this.lpTokenInfoWrapper = new LpTokenInfoWrapper(entity.getTokenInfo());
		this.lpPendingRewardInfoWrapper = new LpPendingRewardInfoWrapper(entity.getPendingRewardInfo());
		this.lpClaimedRewardInfoWrapper = new LpClaimedRewardInfoWrapper(entity.getClaimedRewardInfo());
		this.lpTradingFeeInfoWrapper = new LpTradingFeeInfoWrapper(entity.getTradingFeeInfo());
		this.lpImpermanentLossInfoWrapper = new LpImpermanentLossInfoWrapper(entity.getImpermanentLossInfo());

		this.lpAmount = BigDecimalUtils.safeGetValue(entity.getLpAmount());
	}

	public UserLpProjectInfoDTO merge(UserLpProjectInfoDTO projectDTO) {
		this.userAddr = projectDTO.userAddr();
		this.chain = projectDTO.chain();
		this.projectCode = projectDTO.projectCode();
		this.poolName = projectDTO.poolName();
		this.poolAddress = projectDTO.poolAddress();

		// 合并lptoken信息
		this.lpTokenInfoWrapper.merge(projectDTO.lpTokenInfoWrapper);
		// 合并lpPendingReward信息
		this.lpPendingRewardInfoWrapper.merge(projectDTO.lpPendingRewardInfoWrapper);
		// 合并lpClaimedReward信息
		this.lpClaimedRewardInfoWrapper.merge(projectDTO.lpClaimedRewardInfoWrapper);
		// 合并trading fee信息
		this.lpTradingFeeInfoWrapper.merge(projectDTO.lpTradingFeeInfoWrapper);
		// 合并预估无常信息
		this.lpImpermanentLossInfoWrapper.merge(projectDTO.lpImpermanentLossInfoWrapper);

		this.lpAmount = BigDecimalUtils.safeGetValue(projectDTO.lpAmount());

		return this;
	}
}
