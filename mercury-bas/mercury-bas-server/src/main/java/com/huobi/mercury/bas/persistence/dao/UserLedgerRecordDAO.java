package com.huobi.mercury.bas.persistence.dao;

import com.huobi.mercury.bas.persistence.entity.UserLedgerRecordEntity;
import com.huobi.mercury.bas.persistence.entity.UserLedgerRecordEntityExample;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserLedgerRecordDAO {
    long countByExample(UserLedgerRecordEntityExample example);

    int deleteByExample(UserLedgerRecordEntityExample example);

    int deleteByPrimaryKey(Long id);

    int insert(UserLedgerRecordEntity record);

    int insertSelective(UserLedgerRecordEntity record);

    List<UserLedgerRecordEntity> selectByExample(UserLedgerRecordEntityExample example);

    UserLedgerRecordEntity selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") UserLedgerRecordEntity record, @Param("example") UserLedgerRecordEntityExample example);

    int updateByExample(@Param("record") UserLedgerRecordEntity record, @Param("example") UserLedgerRecordEntityExample example);

    int updateByPrimaryKeySelective(UserLedgerRecordEntity record);

    int updateByPrimaryKey(UserLedgerRecordEntity record);
}