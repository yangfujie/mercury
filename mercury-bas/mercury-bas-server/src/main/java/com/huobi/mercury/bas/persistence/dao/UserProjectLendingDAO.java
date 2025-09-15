package com.huobi.mercury.bas.persistence.dao;

import com.huobi.mercury.bas.persistence.entity.UserProjectLendingEntity;
import com.huobi.mercury.bas.persistence.entity.UserProjectLendingEntityExample;

import java.util.List;

import com.huobi.mercury.bas.persistence.entity.UserProjectLpEntity;
import com.huobi.mercury.bas.persistence.model.UserProjectLatestTimeModel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserProjectLendingDAO {
	long countByExample(UserProjectLendingEntityExample example);

	int deleteByExample(UserProjectLendingEntityExample example);

	int deleteByPrimaryKey(Long id);

	int insert(UserProjectLendingEntity record);

	int insertSelective(UserProjectLendingEntity record);

	List<UserProjectLendingEntity> selectByExample(UserProjectLendingEntityExample example);

	UserProjectLendingEntity selectByPrimaryKey(Long id);

	int updateByExampleSelective(@Param("record") UserProjectLendingEntity record, @Param("example") UserProjectLendingEntityExample example);

	int updateByExample(@Param("record") UserProjectLendingEntity record, @Param("example") UserProjectLendingEntityExample example);

	int updateByPrimaryKeySelective(UserProjectLendingEntity record);

	int updateByPrimaryKey(UserProjectLendingEntity record);

	Long selectMaxSnapshotTime();

	List<UserProjectLatestTimeModel> selectLatestTime(@Param("userAddrList") List<String> userAddrList,
	                                                  @Param("chainList") List<String> chainList,
	                                                  @Param("type") String type,
	                                                  @Param("snapshotTime") long snapshotTime);

	/**
	 * 查询chain project_code分组
	 *
	 * @param userAddrList
	 * @return
	 */
	List<UserProjectLendingEntity> selectAllChainAndProjectGroup(@Param("userAddrList") List<String> userAddrList,
	                                                             @Param("chainList") List<String> chainList);

	/**
	 * 查询 chain project pool分组
	 *
	 * @param userAddrList
	 * @param chainList
	 * @param snapshotTime
	 * @return
	 */
	List<UserProjectLendingEntity> selectAllChainAndProjectPoolGroup(@Param("userAddrList") List<String> userAddrList,
	                                                                 @Param("chainList") List<String> chainList,
	                                                                 @Param("typeList") List<String> typeList,
	                                                                 @Param("snapshotTime") long snapshotTime,
	                                                                 @Param("projectList") List<String> projectList);
}
