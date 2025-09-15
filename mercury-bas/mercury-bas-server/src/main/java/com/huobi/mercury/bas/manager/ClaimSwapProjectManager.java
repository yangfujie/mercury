package com.huobi.mercury.bas.manager;

import com.google.common.base.Joiner;
import com.google.common.base.Splitter;
import com.huobi.mercury.bas.config.biz.ApplicationBizConfig;
import com.huobi.mercury.bas.controller.request.ClaimSwapWaitingListReq;
import com.huobi.mercury.bas.controller.response.ClaimSwapWaitingListResp;
import com.huobi.mercury.bas.controller.response.ProjectListResp;
import com.huobi.mercury.bas.dto.*;
import com.huobi.mercury.bas.enums.ProjectType;
import com.huobi.mercury.bas.service.ProjectSubIndexService;
import com.huobi.mercury.support.common.utils.BigDecimalUtils;
import groovy.lang.Tuple2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * @author xueqi
 * @date 2022/5/13
 */
@Component
public class ClaimSwapProjectManager extends AbstractManager {

	@Resource
	private SnapshotManager        snapshotManager;
	@Resource
	private ClaimSwapConfigManager claimSwapConfigManager;
	@Resource
	private ProjectSubIndexService projectSubIndexService;
	@Resource
	private BaseCommonManager      baseCommonManager;
	@Resource
	private ApplicationBizConfig   applicationBizConfig;

	/**
	 * 查询待领取收益项目列表
	 *
	 * @param request
	 * @return
	 */
	public List<ClaimSwapWaitingListResp> waitingList(ClaimSwapWaitingListReq request) {
		// 查询所有符合条件的记录
		List<UserProjectPoolListDTO> userProjectPoolListDTOList = this.queryMatchList(request);

		// 过滤没有待领取信息的矿池&过滤没有矿池记录的用户项目
		userProjectPoolListDTOList = this.filterPool(userProjectPoolListDTOList);

		// 返回项目维度待领取收益信息集合
		List<ClaimSwapWaitingListResp> resultList = this.buildClaimSwapWaitingList(userProjectPoolListDTOList);

		// 针对借贷项目填充扩展信息
		this.lendingClaimSwapWaitingProcessor(resultList);

		// 响应结果排序
		resultList = this.sortResultList(resultList);

		return resultList;
	}

	/**
	 * 查询符合条件的记录
	 *
	 * @param request
	 * @return
	 */
	private List<UserProjectPoolListDTO> queryMatchList(ClaimSwapWaitingListReq request) {
		// 查询参数
		List<String> userAddrList           = StringUtils.isEmpty(request.getUserAddr()) ? onChainUserAddrList(null) : Splitter.on(",").splitToList(request.getUserAddr());
		List<String> chainList              = StringUtils.isEmpty(request.getChain()) ? chainList(null) : Splitter.on(",").splitToList(request.getChain());
		List<String> defaultProjectCodeList = applicationBizConfig.getClaimSwapSupportProjectList().length == 0 ? null : Arrays.asList(applicationBizConfig.getClaimSwapSupportProjectList());
		List<String> projectCodeList        = StringUtils.isEmpty(request.getProjectCode()) ? defaultProjectCodeList : Splitter.on(",").splitToList(request.getProjectCode());

		List<ProjectType> projectTypeList = new ArrayList<>();
		if (StringUtils.isNotEmpty(request.getProjectType())) {
			// 1. 查询方式1：指定挖矿类型，直接定位到快照表查询全部记录
			List<String> typeList = Splitter.on(",").splitToList(request.getProjectType());
			typeList.forEach(projectType -> {
				projectTypeList.add(ProjectType.convertByCode(projectType));
			});
		} else {
			// 2. 查询方式2：未指定挖矿类型，需要通过链和项目信息查询所有快照记录表
			projectTypeList.addAll(Arrays.stream(ProjectType.values()).collect(Collectors.toList()));
		}

		// 查询所有符合条件的记录
		List<UserProjectPoolListDTO> userProjectPoolListDTOList = snapshotManager.queryLatestUserProjectListWrapper(userAddrList, chainList, projectCodeList, projectTypeList);

		return userProjectPoolListDTOList;
	}

	/**
	 * 过滤矿池：没有待领取信息的矿池和没有矿池的项目
	 *
	 * @param userProjectPoolListDTOList
	 * @return
	 */
	private List<UserProjectPoolListDTO> filterPool(List<UserProjectPoolListDTO> userProjectPoolListDTOList) {
		userProjectPoolListDTOList.forEach(userProjectPoolListDTO -> {
			{
				// 根据配置过滤项目配置
				Map<String, Set<String>> claimSwapFilterPoolMap = applicationBizConfig.claimSwapFilterPoolMap();
				List<ProjectPoolInfoExtendDTO> filterPoolList = userProjectPoolListDTO.poolList()
						.stream().filter(projectPoolInfoExtendDTO -> {
							String projectCode = projectPoolInfoExtendDTO.projectCode();

							Set<String> filterPoolSet = claimSwapFilterPoolMap.getOrDefault(projectCode, new HashSet<>());

							return !filterPoolSet.contains(projectPoolInfoExtendDTO.poolName());
						}).collect(Collectors.toList());
				userProjectPoolListDTO.poolList(filterPoolList);
			}

			// 借贷项目不过滤
			if (!ProjectType.LENDING.equals(userProjectPoolListDTO.poolType())) {
				List<ProjectPoolInfoExtendDTO> tempPoolList = userProjectPoolListDTO.poolList()
						.stream()
						.filter(projectPoolInfoExtendDTO -> !CollectionUtils.isEmpty(projectPoolInfoExtendDTO.pendingClaimList()))
						.filter(projectPoolInfoExtendDTO -> {
							List<AmountValueDTO> pendingList = projectPoolInfoExtendDTO.pendingClaimListWithoutZero()
									.values().stream().collect(Collectors.toList());

							// 过滤全部待领取为0的矿池
							boolean allZero = true;
							for (AmountValueDTO amountValueDTO : pendingList) {
								if (BigDecimal.ZERO.compareTo(amountValueDTO.amount()) < 0) allZero = false;
							}

							return !allZero;
						})
						.collect(Collectors.toList());
				userProjectPoolListDTO.poolList(tempPoolList);
			}
		});

		// 过滤没有矿池记录的用户项目
		userProjectPoolListDTOList = userProjectPoolListDTOList.stream()
				.filter(userProjectPoolListDTO -> !CollectionUtils.isEmpty(userProjectPoolListDTO.poolList()))
				.collect(Collectors.toList());

		return userProjectPoolListDTOList;
	}

	/**
	 * 构想待领取列表
	 *
	 * @param userProjectPoolListDTOList
	 * @return
	 */
	private List<ClaimSwapWaitingListResp> buildClaimSwapWaitingList(List<UserProjectPoolListDTO> userProjectPoolListDTOList) {
		// 组装结果集，按照项目 + 挖矿类型分组统计
		Map<String, ClaimSwapWaitingListResp> projectRespMapper = new TreeMap<>();
		if (!CollectionUtils.isEmpty(userProjectPoolListDTOList)) {
			// 加载项目信息
			Map<String, String> projNameMapper = baseCommonManager.projectNameMapper(null);

			userProjectPoolListDTOList.forEach(projectPoolListDTO -> {
				// 组装项目下各个userAddr的待领取矿池记录
				String userAddr = projectPoolListDTO.userAddress();

				projectPoolListDTO.poolList().forEach(pool -> {
					String      projectCode = pool.projectCode();
					ProjectType poolType    = pool.poolType();
					String      mapKey      = projectCode + "_" + poolType.code();

					ClaimSwapWaitingListResp resp = projectRespMapper.computeIfAbsent(mapKey, key -> new ClaimSwapWaitingListResp());

					// 组装项目信息
					ProjectListResp projectListResp = new ProjectListResp();
					projectListResp.setProjectCode(pool.projectCode());
					// 填充项目名称
					projectListResp.setProjectName(projNameMapper.get(pool.projectCode()));
					projectListResp.setChain(pool.chain());
					resp.setProject(projectListResp);
					resp.setProjectType(projectPoolListDTO.poolType().code());

					// 获取项目下的所有待领取矿池记录列表
					List<ClaimSwapWaitingListResp.WaitingClaimPool> userWaitingClaimPoolList = resp.getPools();
					if (userWaitingClaimPoolList == null) {
						userWaitingClaimPoolList = new ArrayList<>();
						resp.setPools(userWaitingClaimPoolList);
					}

					// 设置矿池待领取信息
					ClaimSwapWaitingListResp.WaitingClaimPool waitingClaimPool = new ClaimSwapWaitingListResp.WaitingClaimPool();

					// 设置矿池信息
					waitingClaimPool.setUserAddr(userAddr);
					waitingClaimPool.setPoolName(pool.poolName());
					waitingClaimPool.setPoolAddress(pool.poolAddress());

					// 设置矿池资产币种数量信息
					Map<String, AmountValueDTO> poolTokenAmountList = pool.poolTokenAmountList();
					List<ClaimSwapWaitingListResp.PoolTokenInfo> tokenList = poolTokenAmountList.entrySet().stream().map(entry -> {
						ClaimSwapWaitingListResp.PoolTokenInfo poolTokenInfo = new ClaimSwapWaitingListResp.PoolTokenInfo();
						poolTokenInfo.setSymbol(entry.getKey());
						poolTokenInfo.setAmount(BigDecimalUtils.getFloor(entry.getValue().amount(), AbstractManager.COMMON_SCALA_18));
						poolTokenInfo.setValue(BigDecimalUtils.getFloor(entry.getValue().value(), AbstractManager.COMMON_SCALA_18));
						return poolTokenInfo;
					}).collect(Collectors.toList());
					waitingClaimPool.setTokenList(tokenList);

					// 待领取收益信息
					List<ClaimSwapWaitingListResp.PendingClaimInfo> pendingClaimInfoList = pool.pendingClaimListWithoutZero().entrySet().stream().map(pendingInfo -> {
						ClaimSwapWaitingListResp.PendingClaimInfo pendingClaimInfo = new ClaimSwapWaitingListResp.PendingClaimInfo();

						pendingClaimInfo.setSymbol(pendingInfo.getKey());
						pendingClaimInfo.setAmount(BigDecimalUtils.getFloor(pendingInfo.getValue().amount(), AbstractManager.COMMON_SCALA_18));
						pendingClaimInfo.setValue(BigDecimalUtils.getFloor(pendingInfo.getValue().value(), AbstractManager.COMMON_SCALA_18));

						return pendingClaimInfo;
					}).collect(Collectors.toList());
					waitingClaimPool.setPendingClaimInfo(pendingClaimInfoList);

					// 非借贷项目写入swap配置和关联借贷信息
					if (!ProjectType.LENDING.equals(poolType)) {
						// 是否swap配置
						Tuple2<Boolean, Long> enableSwapTuple = claimSwapConfigManager.enableSwap(pool.projectCode(), pool.poolName());
						waitingClaimPool.setIsSwap(enableSwapTuple.getV1());
						waitingClaimPool.setClaimConfigId(enableSwapTuple.getV2());

						// 是否有个性化swap配置
						boolean hasSwapConfig = claimSwapConfigManager.hasSwapConfig(pool.projectCode(), pool.poolName());
						waitingClaimPool.setIsIndividuationSwapConfig(hasSwapConfig);

						// 查询关联借贷信息
						SubIndexRelatedInfo subIndexRelatedInfo = projectSubIndexService.queryRelatedProjectInfo(
								userAddr, pool.chain(), pool.projectCode(), pool.poolTokenList()
						);
						if (subIndexRelatedInfo != null && !CollectionUtils.isEmpty(subIndexRelatedInfo.getRelatedSupplyInfoList())) {
							ClaimSwapWaitingListResp.LendInfo relatedLendInfo = new ClaimSwapWaitingListResp.LendInfo();
							relatedLendInfo.setProjectName(subIndexRelatedInfo.getRelatedProjectNames());
							relatedLendInfo.setProjectCode(pool.projectCode());
							relatedLendInfo.setSupplySymbolList(
									subIndexRelatedInfo.getRelatedSupplyInfoList()
											.stream()
											.map(supplyInfo -> {
												ClaimSwapWaitingListResp.SupplySymbolInfo supplySymbolInfo = new ClaimSwapWaitingListResp.SupplySymbolInfo();

												supplySymbolInfo.setSymbol(supplyInfo.getSupplyToken());
												supplySymbolInfo.setSupplyRate(BigDecimalUtils.getFloor(supplyInfo.getSupplyRate(), AbstractManager.COMMON_SCALA));

												return supplySymbolInfo;
											})
											.collect(Collectors.toList())
							);
							waitingClaimPool.setLendInfo(relatedLendInfo);
						}
					}

					userWaitingClaimPoolList.add(waitingClaimPool);
				});

			});
		}

		return projectRespMapper.values().stream().collect(Collectors.toList());
	}

	/**
	 * 构建借贷项目的待领取记录
	 *
	 * @param resultList
	 */
	private void lendingClaimSwapWaitingProcessor(List<ClaimSwapWaitingListResp> resultList) {
		resultList.forEach(resultResp -> {
			if (ProjectType.LENDING.code().equals(resultResp.getProjectType())) {
				ClaimSwapWaitingListResp.LendingExtendInfo lendingExtendInfo = new ClaimSwapWaitingListResp.LendingExtendInfo();
				// 是否swap配置
				Tuple2<Boolean, Long> enableSwapTuple = claimSwapConfigManager.lendEnableSwap(resultResp.getProject().getProjectCode());
				lendingExtendInfo.setIsSwap(enableSwapTuple.getV1());
				lendingExtendInfo.setClaimConfigId(enableSwapTuple.getV2());

				// 是否有个性化swap配置
				boolean hasSwapConfig = claimSwapConfigManager.lendHasSwapConfig(resultResp.getProject().getProjectCode());
				lendingExtendInfo.setIsIndividuationSwapConfig(hasSwapConfig);

				// 汇总待领取收益信息
				Map<String, AmountValueDTO> allPendingClaimInfoMapper = new TreeMap<>();
				// 汇总资产币种信息列表
				Map<String, AmountValueDTO> allTokenListMapper = new TreeMap<>();
				// 当前项目下，userAddr的WaitingClaimPool列表（目的：聚合pool）
				Map<String, List<ClaimSwapWaitingListResp.WaitingClaimPool>> userWaitingPoolList = new HashMap<>();

				resultResp.getPools().forEach(pool -> {
					pool.getPendingClaimInfo().forEach(pendingClaimInfo -> {
						String symbol = pendingClaimInfo.getSymbol();

						AmountValueDTO pending = allPendingClaimInfoMapper.computeIfAbsent(symbol, key -> new AmountValueDTO());
						pending.addAmount(pendingClaimInfo.getAmount());
						pending.addValue(pendingClaimInfo.getValue());
					});

					pool.getTokenList().forEach(poolTokenInfo -> {
						String symbol = poolTokenInfo.getSymbol();

						AmountValueDTO tokenInfo = allTokenListMapper.computeIfAbsent(symbol, key -> new AmountValueDTO());
						tokenInfo.addAmount(poolTokenInfo.getAmount());
						tokenInfo.addValue(poolTokenInfo.getValue());
					});

					String                                          userAddr  = pool.getUserAddr();
					List<ClaimSwapWaitingListResp.WaitingClaimPool> userPools = userWaitingPoolList.computeIfAbsent(userAddr, key -> new ArrayList<>());
					userPools.add(pool);
				});

				// 组装矿池的汇总待领取收益信息
				lendingExtendInfo.setAllPendingClaimInfo(allPendingClaimInfoMapper.entrySet().stream()
						.map(entry -> {
							ClaimSwapWaitingListResp.PendingClaimInfo pendingClaimInfo = new ClaimSwapWaitingListResp.PendingClaimInfo();
							pendingClaimInfo.setSymbol(entry.getKey());
							pendingClaimInfo.setAmount(entry.getValue().amount());
							pendingClaimInfo.setValue(entry.getValue().value());
							return pendingClaimInfo;
						}).collect(Collectors.toList())
				);

				// 组装矿池的汇总资产币种信息列表
				lendingExtendInfo.setAllTokenList(
						allTokenListMapper.entrySet().stream()
								.map(entry -> {
									ClaimSwapWaitingListResp.PoolTokenInfo poolTokenInfo = new ClaimSwapWaitingListResp.PoolTokenInfo();
									poolTokenInfo.setSymbol(entry.getKey());
									poolTokenInfo.setAmount(entry.getValue().amount());
									poolTokenInfo.setValue(entry.getValue().value());
									return poolTokenInfo;
								})
								.collect(Collectors.toList())
				);
				resultResp.setLendingExtendInfo(lendingExtendInfo);

				// 重新组装pools
				List<ClaimSwapWaitingListResp.WaitingClaimPool> newPools = userWaitingPoolList.entrySet().stream()
						.map(userWaitingPoolListEntry -> {
							ClaimSwapWaitingListResp.WaitingClaimPool waitingClaimPool = new ClaimSwapWaitingListResp.WaitingClaimPool();

							List<ClaimSwapWaitingListResp.WaitingClaimPool> poolList = userWaitingPoolListEntry.getValue();

							waitingClaimPool.setUserAddr(userWaitingPoolListEntry.getKey());
							waitingClaimPool.setPoolName(
									Joiner.on(",").join(poolList.stream().map(ClaimSwapWaitingListResp.WaitingClaimPool::getPoolName).collect(Collectors.toList()))
							);

							List<ClaimSwapWaitingListResp.PendingClaimInfo> pendingClaimInfo = new ArrayList<>();
							List<ClaimSwapWaitingListResp.PoolTokenInfo>    tokenList        = new ArrayList<>();
							poolList.forEach(originalPool -> {
								if (!CollectionUtils.isEmpty(originalPool.getPendingClaimInfo())) {
									pendingClaimInfo.addAll(originalPool.getPendingClaimInfo());
								}
								if (!CollectionUtils.isEmpty(originalPool.getTokenList())) {
									tokenList.addAll(originalPool.getTokenList());
								}
							});
							waitingClaimPool.setPendingClaimInfo(pendingClaimInfo);
							waitingClaimPool.setTokenList(tokenList);

							return waitingClaimPool;
						})
						// 过滤没有待领取收益信息的用户
						.filter(waitingClaimPool -> !CollectionUtils.isEmpty(waitingClaimPool.getPendingClaimInfo())).
						collect(Collectors.toList());
				resultResp.setPools(newPools);
			}
		});
	}

	/**
	 * 响应结果排序
	 *
	 * @param resultList
	 * @return
	 */
	private List<ClaimSwapWaitingListResp> sortResultList(List<ClaimSwapWaitingListResp> resultList) {
		// 过滤没有矿池的记录
		resultList = resultList.stream()
				.filter(
						claimSwapWaitingListResp -> !CollectionUtils.isEmpty(claimSwapWaitingListResp.getPools())
				)
				.collect(Collectors.toList());

		// 按照挖矿类型 + 项目排序
		resultList = resultList.stream().sorted(
				Comparator.comparing(ClaimSwapWaitingListResp::getProjectType)
						.thenComparing(o -> o.getProject().getProjectCode())
		).collect(Collectors.toList());

		// 按照地址 + 矿池排序
		resultList.forEach(resp -> {
			List<ClaimSwapWaitingListResp.WaitingClaimPool> sortPool = resp.getPools().stream().sorted(
					Comparator.comparing(ClaimSwapWaitingListResp.WaitingClaimPool::getUserAddr)
							.thenComparing(ClaimSwapWaitingListResp.WaitingClaimPool::getPoolName)
			).collect(Collectors.toList());
			resp.setPools(sortPool);
		});

		return resultList;
	}
}
