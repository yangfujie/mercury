package com.huobi.mercury.bas.dto;

import lombok.Getter;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author xueqi
 * @date 2022/3/1
 */
public class UserLpProjectInfoWrapper {

	@Getter
	@Accessors(fluent = true)
	private List<UserLpProjectInfoDTO> list;

	public UserLpProjectInfoWrapper(List<UserLpProjectInfoDTO> list) {
		this.list = list;
	}

	/**
	 * 计算总资产 - 以symbol分组
	 *
	 * @return (symbol, [amount, U本位价值])
	 */
	public Map<String, AmountValueDTO> calcTotalAssetWithSymbolGroup() {
		Map<String, AmountValueDTO> resultMapper = new HashMap<>();

		// 总资产 = LPToken的数量和价值之和
		for (UserLpProjectInfoDTO userLpProjectInfoDTO : list) {
			List<LpTokenInfoWrapper.LpTokenInfoDTO> lpTokenInfoList = userLpProjectInfoDTO.lpTokenInfoWrapper().getLpTokenInfoList();

			for (LpTokenInfoWrapper.LpTokenInfoDTO lpTokenInfoDTO : lpTokenInfoList) {
				AmountValueDTO tokenAmountValue = resultMapper.computeIfAbsent(lpTokenInfoDTO.getSymbol(), symbol -> new AmountValueDTO(BigDecimal.ZERO, BigDecimal.ZERO));

				tokenAmountValue.addAmount(lpTokenInfoDTO.getAmount());
				tokenAmountValue.addValue(lpTokenInfoDTO.getAmount().multiply(lpTokenInfoDTO.getPrice()));
			}
		}

		return resultMapper;
	}

	/**
	 * 计算总资产U本位价值 - 以项目分组
	 *
	 * @return
	 */
	public Map<ProjectInfoDTO, BigDecimal> calcTotalAssetValueWithProjectAndChainGroup() {
		Map<ProjectInfoDTO, BigDecimal> projectTotalAssetMapper = new HashMap<>();
		list.forEach(userLpProject -> {
			ProjectInfoDTO projectInfoDTO = new ProjectInfoDTO(userLpProject.chain(), userLpProject.projectCode());

			BigDecimal projectTotalAsset = projectTotalAssetMapper
					.computeIfAbsent(projectInfoDTO, key -> BigDecimal.ZERO);

			List<LpTokenInfoWrapper.LpTokenInfoDTO> tokenInfoList = userLpProject.lpTokenInfoWrapper().getLpTokenInfoList();
			for (LpTokenInfoWrapper.LpTokenInfoDTO lpTokenInfoDTO : tokenInfoList) {
				projectTotalAsset = projectTotalAsset.add(lpTokenInfoDTO.getAmount().multiply(lpTokenInfoDTO.getPrice()));
			}

			projectTotalAssetMapper.put(projectInfoDTO, projectTotalAsset);
		});
		return projectTotalAssetMapper;
	}

	/**
	 * 计算总资产U本位价值 - 以矿池维度
	 *
	 * @param projectCode
	 * @param chain
	 * @return (poolName, value)
	 */
	public Map<String, BigDecimal> calcTotalAssetValueWithPool(String projectCode, String chain) {
		Map<String, BigDecimal> poolTotalAssetMapper = new HashMap<>();
		list.forEach(userLpProject -> {
			if (
					StringUtils.equalsIgnoreCase(userLpProject.projectCode(), projectCode)
							&& StringUtils.equalsIgnoreCase(userLpProject.chain(), chain)
			) {
				BigDecimal poolTotalAsset = poolTotalAssetMapper.computeIfAbsent(userLpProject.poolName(), pool -> BigDecimal.ZERO);

				List<LpTokenInfoWrapper.LpTokenInfoDTO> tokenInfoList = userLpProject.lpTokenInfoWrapper().getLpTokenInfoList();
				for (LpTokenInfoWrapper.LpTokenInfoDTO lpTokenInfoDTO : tokenInfoList) {
					poolTotalAsset = poolTotalAsset.add(lpTokenInfoDTO.getAmount().multiply(lpTokenInfoDTO.getPrice()));
				}

				poolTotalAssetMapper.put(userLpProject.poolName(), poolTotalAsset);
			}
		});
		return poolTotalAssetMapper;
	}

	/**
	 * 根据用户和链维度汇总记录
	 *
	 * @return
	 */
	public UserLpProjectSummaryWithChainWrapper summaryListWithUserAndChain() {
		// <userAddr_chain, DTO>
		Map<String, UserLpProjectSummaryWithChainDTO> resultMapper = new HashMap<>();

		for (UserLpProjectInfoDTO userLpProjectInfoDTO : list) {
			String key = userLpProjectInfoDTO.userAddr() + "_" + userLpProjectInfoDTO.chain();

			UserLpProjectSummaryWithChainDTO dto = resultMapper.computeIfAbsent(key,
					userChainKey ->
							new UserLpProjectSummaryWithChainDTO(
									userLpProjectInfoDTO.userAddr(),
									userLpProjectInfoDTO.chain()
							)
			);

			// 计算所有LPtoken的总价值
			List<LpTokenInfoWrapper.LpTokenInfoDTO> lpTokenInfoList = userLpProjectInfoDTO.lpTokenInfoWrapper().getLpTokenInfoList();
			BigDecimal totalTokenAmountValue =
					lpTokenInfoList.stream()
							.map(lpTokenInfoDTO -> lpTokenInfoDTO.getAmount().multiply(lpTokenInfoDTO.getPrice()))
							.reduce(BigDecimal::add).orElse(BigDecimal.ZERO);

			// 计算所有claimed reward的总价值
			List<LpClaimedRewardInfoWrapper.LpClaimedRewardInfoDTO> lpClaimedRewardInfoList = userLpProjectInfoDTO.lpClaimedRewardInfoWrapper().getLpClaimedRewardInfoList();
			BigDecimal totalClaimedRewardValue =
					lpClaimedRewardInfoList.stream()
							.map(LpClaimedRewardInfoWrapper.LpClaimedRewardInfoDTO::getValue)
							.reduce(BigDecimal::add).orElse(BigDecimal.ZERO);

			// 计算所有pending reward的总价值
			List<LpPendingRewardInfoWrapper.LpPendingRewardInfoDTO> lpPendingRewardInfoList = userLpProjectInfoDTO.lpPendingRewardInfoWrapper().getLpPendingRewardInfoList();
			BigDecimal totalPendingRewardValue =
					lpPendingRewardInfoList.stream()
							.map(lpRewardInfoDTO -> lpRewardInfoDTO.getAmount().multiply(lpRewardInfoDTO.getPrice()))
							.reduce(BigDecimal::add).orElse(BigDecimal.ZERO);

			// 计算所有trading fee的总价值
			List<LpTradingFeeInfoWrapper.LpTradingFeeInfoDTO> lpTradingFeeInfoList = userLpProjectInfoDTO.lpTradingFeeInfoWrapper().getLpTradingFeeInfoList();
			BigDecimal totalTradingFeeValue =
					lpTradingFeeInfoList.stream()
							.map(lpTradingFeeInfoDTO -> lpTradingFeeInfoDTO.getAmount().multiply(lpTradingFeeInfoDTO.getPrice()))
							.reduce(BigDecimal::add).orElse(BigDecimal.ZERO);

			// 计算所有预估无常
			List<LpImpermanentLossInfoWrapper.LpImpermanentLossInfoDTO> lpImpermanentLossInfoList = userLpProjectInfoDTO.lpImpermanentLossInfoWrapper().getLpImpermanentLossInfoList();
			BigDecimal totalImpermanentLossValue =
					lpImpermanentLossInfoList.stream()
							.map(lpImpermanentLossInfoDTO -> lpImpermanentLossInfoDTO.getAmount().multiply(lpImpermanentLossInfoDTO.getPrice()))
							.reduce(BigDecimal::add).orElse(BigDecimal.ZERO);

			// 累加用户在该链上的总资产和总收益
			dto.addTotalAssetValue(totalTokenAmountValue)
					.addTotalClaimedRewardValue(totalClaimedRewardValue)
					.addTotalPendingRewardValue(totalPendingRewardValue)
					// 总收益 = f_claimed_reward*f_reward_price +f_pending_reward*f_reward_price
					// + tradingfee(只有拆LP才会有该值需提供接口，由账号管理服务调用风控获取)
					.addTotalRewarValue(totalClaimedRewardValue)
					.addTotalRewarValue(totalPendingRewardValue)
					.addTotalRewarValue(totalTradingFeeValue)
					.addTotalTradeFeeValue(totalTradingFeeValue)
					// 累加无常损失
					.addTotalImpermanentValue(totalImpermanentLossValue);
			resultMapper.put(key, dto);
		}

		// 转换结果
		return new UserLpProjectSummaryWithChainWrapper(resultMapper.values().stream().collect(Collectors.toList()));
	}

	/**
	 * 获取项目矿池收益币种信息
	 *
	 * @return
	 */
	public Map<ProjectPoolInfoDTO, Set<String>> poolRewardSymbolMap() {
		Map<ProjectPoolInfoDTO, Set<String>> rewardSymbolMap = new HashMap<>();

		if (!CollectionUtils.isEmpty(list)) {
			list.forEach(lpInfo -> {
				ProjectPoolInfoDTO pool      = new ProjectPoolInfoDTO(lpInfo.chain(), lpInfo.projectCode(), lpInfo.poolName());
				Set<String>        symbolSet = rewardSymbolMap.computeIfAbsent(pool, key -> new TreeSet<>());
				lpInfo.lpClaimedRewardInfoWrapper().getLpClaimedRewardInfoList().forEach(claimedInfo -> symbolSet.add(claimedInfo.getSymbol()));
				lpInfo.lpPendingRewardInfoWrapper().getLpPendingRewardInfoList().forEach(pendingInfo -> symbolSet.add(pendingInfo.getSymbol()));
			});
		}
		return rewardSymbolMap;
	}
}
