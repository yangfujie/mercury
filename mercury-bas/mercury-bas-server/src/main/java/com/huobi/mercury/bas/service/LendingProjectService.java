package com.huobi.mercury.bas.service;

import com.huobi.mercury.bas.dto.*;
import com.huobi.mercury.bas.persistence.dao.UserProjectLendingDAO;
import com.huobi.mercury.bas.persistence.entity.UserProjectLendingEntity;
import com.huobi.mercury.bas.persistence.entity.UserProjectLendingEntityExample;
import com.huobi.mercury.bas.persistence.entity.UserProjectLpEntity;
import com.huobi.mercury.bas.persistence.model.UserProjectLatestTimeModel;
import com.huobi.mercury.dataware.enums.UserProjectLendingRecordTypeEnum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * 借贷项目Service
 *
 * @author xueqi
 * @date 2022/2/25
 */
@Service
public class LendingProjectService {

	@Resource
	private UserProjectLendingDAO userProjectLendingDAO;
	@Resource
	private ProjectService        projectService;

	/**
	 * 查询投资项目历史
	 *
	 * @param userAddrList
	 * @return
	 */
	public Map<String, List<ProjectInfoDTO>> queryInvestProjectHistoryWithChainGroup(List<String> userAddrList, List<String> chainList) {
		List<UserProjectLendingEntity>    entityList = userProjectLendingDAO.selectAllChainAndProjectGroup(userAddrList, chainList);
		Map<String, List<ProjectInfoDTO>> mapper     = new HashMap<>();
		if (!CollectionUtils.isEmpty(entityList)) {

			entityList.forEach(entity -> {
				String chain       = entity.getChain();
				String projectCode = entity.getProjectCode();

				List<ProjectInfoDTO> projList = mapper.computeIfAbsent(chain, key -> new ArrayList<>());

				ProjectInfoDTO project = projectService.projectInfo(projectCode);
				if (project != null) {
					projList.add(project);
				}
			});
		}
		return mapper;
	}

	/**
	 * 查询最新的投资矿池信息 - 只查询 supply 和 borrow
	 *
	 * @param userAddrList
	 * @param chainList
	 * @return
	 */
	public List<ProjectPoolInfoDTO> queryLatestInvestPoolList(List<String> userAddrList, List<String> chainList) {
		return this.queryLatestInvestPoolList(userAddrList, chainList, null);
	}

	/**
	 * 查询最新的投资矿池信息 - 只查询 supply 和 borrow
	 *
	 * @param userAddrList
	 * @param chainList
	 * @param projectCodeList
	 * @return
	 */
	public List<ProjectPoolInfoDTO> queryLatestInvestPoolList(List<String> userAddrList, List<String> chainList, List<String> projectCodeList) {
		if (CollectionUtils.isEmpty(userAddrList)) return new ArrayList<>(0);

		Long maxSnapshotTime = userProjectLendingDAO.selectMaxSnapshotTime();

		if (CollectionUtils.isEmpty(projectCodeList))
			projectCodeList = null;

		List<String>                   typeList = Arrays.asList(UserProjectLendingRecordTypeEnum.SUPPLY.getCode(), UserProjectLendingRecordTypeEnum.BORROW.getCode());
		List<UserProjectLendingEntity> list     = userProjectLendingDAO.selectAllChainAndProjectPoolGroup(userAddrList, chainList, typeList, maxSnapshotTime, projectCodeList);
		if (!CollectionUtils.isEmpty(list)) {
			return list.stream()
					.filter(entity -> StringUtils.isNotEmpty(entity.getPoolName()))
					.map(entity -> new ProjectPoolInfoDTO(entity)).collect(Collectors.toList());
		}
		return new ArrayList<>(0);
	}

	/**
	 * 查询最新列表
	 *
	 * @param userAddrList
	 * @param chainList
	 * @param type
	 * @param needFilterNullPoolName
	 * @return
	 */
	public List<UserLendingProjectInfoDTO> queryLatestProjectList(List<String> userAddrList, List<String> chainList,
	                                                              UserProjectLendingRecordTypeEnum type, boolean needFilterNullPoolName) {
		return this.queryLatestProjectList(userAddrList, chainList, null, type, needFilterNullPoolName);
	}

	/**
	 * 查询最新列表
	 *
	 * @param userAddrList
	 * @param chainList
	 * @param projectCodeList
	 * @param type
	 * @return
	 */
	public List<UserLendingProjectInfoDTO> queryLatestProjectList(List<String> userAddrList, List<String> chainList, List<String> projectCodeList,
	                                                              UserProjectLendingRecordTypeEnum type, boolean needFilterNullPoolName) {
		// 1. 查询最新快照时间
		Long maxSnapshotTime = userProjectLendingDAO.selectMaxSnapshotTime();

		List<UserLendingProjectInfoDTO> list = new ArrayList<>();
		if (maxSnapshotTime != null) {
			// 2. 查询在最新快照时间下的用户借贷项目信息
			UserProjectLendingEntityExample example = new UserProjectLendingEntityExample();
			UserProjectLendingEntityExample.Criteria criteria = example.createCriteria()
					.andUserAddrIn(userAddrList)
					.andChainIn(chainList)
					.andTypeEqualTo(type.getCode())
					.andSnapshotTimeEqualTo(maxSnapshotTime);
			// 添加项目code列表
			if (!CollectionUtils.isEmpty(projectCodeList)) {
				criteria.andProjectCodeIn(projectCodeList);
			}
			example.setOrderByClause("f_id ASC");
			example.setLimit(1000);

			long maxId = 0L;
			while (true) {
				// 大于上一批的最后一个id
				if (maxId != 0L) {
					criteria.andIdGreaterThan(maxId);
				}

				List<UserProjectLendingEntity> entityList = userProjectLendingDAO.selectByExample(example);
				// 查询为空结束循环
				if (CollectionUtils.isEmpty(entityList)) break;

				for (UserProjectLendingEntity entity : entityList) {
					maxId = entity.getId();

					// 如果需要过滤掉poolName为null或空的记录
					if (needFilterNullPoolName && StringUtils.isEmpty(entity.getPoolName())) continue;

					list.add(new UserLendingProjectInfoDTO(entity));
				}
			}
		}
		return list;
	}

	/**
	 * 查询最新列表
	 *
	 * @param userAddrList
	 * @param chainList
	 * @return
	 */
	public UserLendingProjectInfoWrapper queryLatestProjectListWrapper(List<String> userAddrList, List<String> chainList) {
		return this.queryLatestProjectListWrapper(userAddrList, chainList, null);
	}


	public UserLendingProjectInfoWrapper queryLatestProjectListWrapper(List<String> userAddrList, List<String> chainList, List<String> projectCodeList) {
		// 1. 查询type=supply的记录
		List<UserLendingProjectInfoDTO> supplyList = queryLatestProjectList(userAddrList, chainList, projectCodeList, UserProjectLendingRecordTypeEnum.SUPPLY, true);
		// 2. 查询type=borrow的记录
		List<UserLendingProjectInfoDTO> borrowList = queryLatestProjectList(userAddrList, chainList, projectCodeList, UserProjectLendingRecordTypeEnum.BORROW, true);
		// 3. 查询type=claimReward的记录
		List<UserLendingProjectInfoDTO> claimRewardList = queryLatestProjectList(userAddrList, chainList, projectCodeList, UserProjectLendingRecordTypeEnum.CLAIM_REWARD, true);
		// 4. 查询type=pendingReward的记录
		List<UserLendingProjectInfoDTO> pendingRewardList = queryLatestProjectList(userAddrList, chainList, projectCodeList, UserProjectLendingRecordTypeEnum.PENDING_REWARD, true);

		return new UserLendingProjectInfoWrapper(supplyList, borrowList, claimRewardList, pendingRewardList);
	}

	/**
	 * 以用户和链维度，汇总lending项目
	 *
	 * @param userAddrList
	 * @param chainList
	 * @return
	 */
	public UserLendingProjectSummaryWithChainWrapper summaryWithChain(List<String> userAddrList, List<String> chainList) {
		UserLendingProjectInfoWrapper wrapper = queryLatestProjectListWrapper(userAddrList, chainList);
		return wrapper.summaryListWithUserAndChain();
	}
}
