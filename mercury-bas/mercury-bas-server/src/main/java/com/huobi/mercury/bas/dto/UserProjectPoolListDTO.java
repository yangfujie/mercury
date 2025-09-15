package com.huobi.mercury.bas.dto;

import com.huobi.mercury.bas.enums.ProjectType;
import lombok.Getter;
import lombok.experimental.Accessors;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author xueqi
 * @date 2022/5/12
 */
@Getter
@Accessors(fluent = true)
public class UserProjectPoolListDTO extends ProjectPoolListDTO {

	/**
	 * 用户地址
	 */
	private String userAddress;

	private UserProjectPoolListDTO(String userAddress, ProjectInfoDTO project) {
		this.userAddress = userAddress;
		this.project = project;
	}

	private UserProjectPoolListDTO(String userAddress, ProjectInfoDTO project, ProjectType poolType) {
		this(userAddress, project);

		this.poolList = new ArrayList<>();
		this.poolType = poolType;
	}

	private void addPool(ProjectPoolInfoExtendDTO pool) {
		this.poolList.add(pool);
	}

	public static List<UserProjectPoolListDTO> buildSingleList(UserSingleProjectInfoWrapper wrapper) {
		List<UserSingleProjectInfoDTO>       projectInfoList     = wrapper.list();
		Map<ProjectPoolInfoDTO, Set<String>> poolRewardSymbolMap = wrapper.poolRewardSymbolMap();

		Map<UserProjectPoolListDTO, UserProjectPoolListDTO> userPoolListMap = new HashMap<>();
		for (UserSingleProjectInfoDTO userSingleProjectInfoDTO : projectInfoList) {
			UserProjectPoolListDTO projectPoolListKey =
					new UserProjectPoolListDTO(userSingleProjectInfoDTO.userAddr(), new ProjectInfoDTO(userSingleProjectInfoDTO.chain(), userSingleProjectInfoDTO.projectCode()));

			UserProjectPoolListDTO projectPoolListDTO = userPoolListMap.computeIfAbsent(projectPoolListKey, key ->
					new UserProjectPoolListDTO(
							userSingleProjectInfoDTO.userAddr(), new ProjectInfoDTO(userSingleProjectInfoDTO.chain(), userSingleProjectInfoDTO.projectCode()), ProjectType.SINGLE
					)
			);

			projectPoolListDTO.addPool(new ProjectPoolInfoExtendDTO(userSingleProjectInfoDTO, poolRewardSymbolMap));
		}

		return userPoolListMap.values().stream().collect(Collectors.toList());
	}

	public static List<UserProjectPoolListDTO> buildLpList(UserLpProjectInfoWrapper wrapper) {
		List<UserLpProjectInfoDTO>           projectInfoList     = wrapper.list();
		Map<ProjectPoolInfoDTO, Set<String>> poolRewardSymbolMap = wrapper.poolRewardSymbolMap();

		Map<UserProjectPoolListDTO, UserProjectPoolListDTO> userPoolListMap = new HashMap<>();
		for (UserLpProjectInfoDTO projectInfoDTO : projectInfoList) {
			UserProjectPoolListDTO projectPoolListKey =
					new UserProjectPoolListDTO(projectInfoDTO.userAddr(), new ProjectInfoDTO(projectInfoDTO.chain(), projectInfoDTO.projectCode()));

			UserProjectPoolListDTO projectPoolListDTO = userPoolListMap.computeIfAbsent(projectPoolListKey, key ->
					new UserProjectPoolListDTO(
							projectInfoDTO.userAddr(), new ProjectInfoDTO(projectInfoDTO.chain(), projectInfoDTO.projectCode()), ProjectType.LP
					)
			);

			projectPoolListDTO.addPool(new ProjectPoolInfoExtendDTO(projectInfoDTO, poolRewardSymbolMap));
		}

		return userPoolListMap.values().stream().collect(Collectors.toList());
	}

	public static List<UserProjectPoolListDTO> buildLendList(UserLendingProjectInfoWrapper wrapper) {
		// 获取借贷挖矿记录 - supply
		List<UserLendingProjectInfoDTO> supplyProjectInfoList = wrapper.supplyList();

		List<UserLendingProjectInfoDTO> lendingProjectInfoDTOList = new ArrayList<>();
		if (!CollectionUtils.isEmpty(supplyProjectInfoList)) {
			lendingProjectInfoDTOList.addAll(supplyProjectInfoList);
		}

		// 获取矿池的奖励币种信息
		Map<ProjectPoolInfoDTO, Set<String>> poolRewardSymbolMap = wrapper.poolRewardSymbolMap();

		Map<UserProjectPoolListDTO, UserProjectPoolListDTO> userPoolListMap = new HashMap<>();
		for (UserLendingProjectInfoDTO projectInfoDTO : lendingProjectInfoDTOList) {
			// 获取矿池待领取收益信息
			Map<ProjectPoolInfoDTO, Map<String, AmountValueDTO>> poolPendingRewardMap = wrapper.poolPendingRewardMapWithUserAddr(projectInfoDTO.userAddr());

			UserProjectPoolListDTO projectPoolListKey =
					new UserProjectPoolListDTO(projectInfoDTO.userAddr(), new ProjectInfoDTO(projectInfoDTO.chain(), projectInfoDTO.projectCode()));

			UserProjectPoolListDTO projectPoolListDTO = userPoolListMap.computeIfAbsent(projectPoolListKey, key ->
					new UserProjectPoolListDTO(
							projectInfoDTO.userAddr(), new ProjectInfoDTO(projectInfoDTO.chain(), projectInfoDTO.projectCode()), ProjectType.LENDING
					)
			);

			projectPoolListDTO.addPool(new ProjectPoolInfoExtendDTO(projectInfoDTO, poolRewardSymbolMap, poolPendingRewardMap));
		}

		return userPoolListMap.values().stream().collect(Collectors.toList());
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (!(o instanceof UserProjectPoolListDTO)) return false;
		UserProjectPoolListDTO that = (UserProjectPoolListDTO) o;
		return Objects.equals(userAddress, that.userAddress) && Objects.equals(project, that.project);
	}

	@Override
	public int hashCode() {
		return Objects.hash(userAddress, project);
	}
}
