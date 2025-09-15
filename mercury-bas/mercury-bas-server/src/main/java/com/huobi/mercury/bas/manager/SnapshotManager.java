package com.huobi.mercury.bas.manager;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.huobi.mercury.bas.dto.*;
import com.huobi.mercury.bas.enums.ProjectType;
import com.huobi.mercury.bas.service.LendingProjectService;
import com.huobi.mercury.bas.service.LpProjectService;
import com.huobi.mercury.bas.service.SingleProjectService;
import com.huobi.mercury.dataware.remote.SnapshotRemoteService;
import com.huobi.mercury.dataware.vo.SnapshotLendingResp;
import com.huobi.mercury.dataware.vo.SnapshotPoolResp;
import com.huobi.mercury.support.common.result.ApiResult;
import com.huobi.mercury.support.common.utils.BigDecimalUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Created on 2022/3/3.
 *
 * @author cy
 */
@Slf4j
@Component
public class SnapshotManager {

	@Autowired
	private SnapshotRemoteService snapshotRemoteService;

	@Resource
	private SingleProjectService  singleProjectService;
	@Resource
	private LpProjectService      lpProjectService;
	@Resource
	private LendingProjectService lendingProjectService;

	public Map<String, SnapshotWrapper.SingleSnapshot> singleSnapshotMap() {
		ApiResult<List<SnapshotPoolResp>> listApiResult = snapshotRemoteService.poolLatestSnapshot();
		Map<String, SnapshotWrapper.SingleSnapshot> collect = listApiResult.getData().stream()
				.collect(
						Collectors.toMap(
								i -> i.getProjectCode() + i.getPoolName(),
								i -> new SnapshotWrapper.SingleSnapshot(i.getPoolTvl(), i.getFarmingApy()),
								(v1, v2) -> v1
						)
				);

		collect.putAll(
				listApiResult.getData().stream()
						.filter(i -> StringUtils.isNotBlank(i.getPoolAddress()))
						.collect(
								Collectors.toMap(
										i -> i.getProjectCode() + i.getPoolAddress().toLowerCase(),
										i -> new SnapshotWrapper.SingleSnapshot(i.getPoolTvl(), i.getFarmingApy()),
										(v1, v2) -> v1
								)
						)
		);
		return collect;
	}

	public Map<String, SnapshotWrapper.LPSnapshot> lpSnapshotMap() {
		ApiResult<List<SnapshotPoolResp>> listApiResult = snapshotRemoteService.poolLatestSnapshot();
		return listApiResult.getData().stream()
				.collect(
						Collectors.toMap(
								i -> i.getProjectCode() + i.getPoolName(),
								i -> new SnapshotWrapper.LPSnapshot(i.getPairTvl(), i.getFarmingApy(), i.getTradingApy(), i.getPoolTvl()),
								(v1, v2) -> v1
						)
				);
	}

	/**
	 * 借贷快照 map
	 * key： i.getProjectCode() + i.getSymbol()
	 *
	 * @return
	 */
	public Map<String, SnapshotWrapper.LendSnapshot> lendingSnapshotMap(Function<SnapshotLendingResp, String> getKey) {
		ApiResult<List<SnapshotLendingResp>> listApiResult = snapshotRemoteService.lendingLatestSnapshot();
		return listApiResult.getData().stream()
				.collect(
						Collectors.toMap(
								getKey,
								i -> {
									// [{"symbol": "TONIC", "address": "0xdd73dea10abc2bff99c60882ec5b2b81bb1dc5b2", "borrow_apy": "0.055893", "supply_apy": "0.043871"}]
									List<JSONObject> list     = new ArrayList<>();
									String           bonusApy = i.getBonusApy();
									if (StringUtils.isNotBlank(bonusApy)) {
										JSONArray array = JSON.parseArray(bonusApy);
										for (int i1 = 0; i1 < array.size(); i1++) {
											list.add(array.getJSONObject(i1));
										}
									}
									return new SnapshotWrapper.LendSnapshot(
											i.getSupplyApy(),
											i.getBorrowApy(),
											BigDecimalUtils.sum(list.stream().map(bonusJsonObj -> bonusJsonObj.getBigDecimal("supply_apy")).collect(Collectors.toList())),
											BigDecimalUtils.sum(list.stream().map(bonusJsonObj -> bonusJsonObj.getBigDecimal("borrow_apy")).collect(Collectors.toList())),
											i.getCollateralFactor(),
											i.getTotalSupply(),
											i.getTotalSupplyValue(),
											i.getTotalBorrow(),
											i.getTotalBorrowValue()
									);
								},
								(v1, v2) -> v1
						)
				);
	}

	public Map<String, SnapshotWrapper.LendSnapshot> lendingSnapshotMap() {
		return lendingSnapshotMap(item -> item.getProjectCode() + item.getSymbol());
	}

	/**
	 * 查询用户矿池快照记录集合
	 *
	 * @param userAddrList
	 * @param chainList
	 * @param projectCodeList
	 * @param projectTypeList
	 * @return
	 */
	public List<UserProjectPoolListDTO> queryLatestUserProjectListWrapper(List<String> userAddrList, List<String> chainList, List<String> projectCodeList, List<ProjectType> projectTypeList) {
		List<UserProjectPoolListDTO> userProjectPoolListDTOList = new ArrayList<>();

		for (ProjectType projectType : projectTypeList) {
			switch (projectType) {
				case SINGLE:
					UserSingleProjectInfoWrapper singleProjectInfoWrapper = singleProjectService.queryLatestProjectListWrapper(userAddrList, chainList, projectCodeList);
					userProjectPoolListDTOList.addAll(UserProjectPoolListDTO.buildSingleList(singleProjectInfoWrapper));
					break;
				case LP:
					UserLpProjectInfoWrapper lpProjectInfoWrapper = lpProjectService.queryLatestProjectListWrapperMergeWithPool(userAddrList, chainList, projectCodeList);
					userProjectPoolListDTOList.addAll(UserProjectPoolListDTO.buildLpList(lpProjectInfoWrapper));
					break;
				case LENDING:
					UserLendingProjectInfoWrapper lendingProjectInfoWrapper = lendingProjectService.queryLatestProjectListWrapper(userAddrList, chainList, projectCodeList);
					userProjectPoolListDTOList.addAll(UserProjectPoolListDTO.buildLendList(lendingProjectInfoWrapper));
					break;
			}
		}

		return userProjectPoolListDTOList;
	}

	/**
	 * 查询项目矿池列表记录
	 *
	 * @param userAddrList
	 * @param chainList
	 * @param projectCodeList
	 * @param projectTypeList
	 * @return
	 */
	public List<ProjectPoolListDTO> queryLatestProjectListWrapper(List<String> userAddrList, List<String> chainList, List<String> projectCodeList, List<ProjectType> projectTypeList) {
		List<UserProjectPoolListDTO> userProjectPoolListDTOList = this.queryLatestUserProjectListWrapper(userAddrList, chainList, projectCodeList, projectTypeList);

		Map<ProjectInfoDTO, ProjectPoolListDTO> projectPoolListMapper = new HashMap<>();
		for (UserProjectPoolListDTO userProjectPoolListDTO : userProjectPoolListDTOList) {
			ProjectInfoDTO project = userProjectPoolListDTO.project();

			ProjectPoolListDTO projectPoolListDTO = projectPoolListMapper.computeIfAbsent(project, key -> new ProjectPoolListDTO());
			projectPoolListDTO.project(project);
			projectPoolListDTO.poolType(userProjectPoolListDTO.poolType());

			// 矿池去重
			Set<ProjectPoolInfoExtendDTO> origionalPoolSet = new HashSet<>(projectPoolListDTO.poolList() == null ? new ArrayList<>(0) : projectPoolListDTO.poolList());
			origionalPoolSet.addAll(userProjectPoolListDTO.poolList() == null ? new ArrayList<>(0) : userProjectPoolListDTO.poolList());
			projectPoolListDTO.poolList(origionalPoolSet.stream().collect(Collectors.toList()));
		}

		return projectPoolListMapper.values().stream().collect(Collectors.toList());
	}

}
