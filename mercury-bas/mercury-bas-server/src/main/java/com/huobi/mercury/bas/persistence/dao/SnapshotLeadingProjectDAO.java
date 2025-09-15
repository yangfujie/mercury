package com.huobi.mercury.bas.persistence.dao;

import com.huobi.mercury.bas.persistence.entity.SnapshotLeadingProjectEntity;
import com.huobi.mercury.bas.persistence.entity.SnapshotLeadingProjectEntityExample;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SnapshotLeadingProjectDAO {
    long countByExample(SnapshotLeadingProjectEntityExample example);

    int deleteByExample(SnapshotLeadingProjectEntityExample example);

    int insert(SnapshotLeadingProjectEntity record);

    int insertSelective(SnapshotLeadingProjectEntity record);

    List<SnapshotLeadingProjectEntity> selectByExampleWithBLOBs(SnapshotLeadingProjectEntityExample example);

    List<SnapshotLeadingProjectEntity> selectByExample(SnapshotLeadingProjectEntityExample example);

    int updateByExampleSelective(@Param("record") SnapshotLeadingProjectEntity record, @Param("example") SnapshotLeadingProjectEntityExample example);

    int updateByExampleWithBLOBs(@Param("record") SnapshotLeadingProjectEntity record, @Param("example") SnapshotLeadingProjectEntityExample example);

    int updateByExample(@Param("record") SnapshotLeadingProjectEntity record, @Param("example") SnapshotLeadingProjectEntityExample example);
}