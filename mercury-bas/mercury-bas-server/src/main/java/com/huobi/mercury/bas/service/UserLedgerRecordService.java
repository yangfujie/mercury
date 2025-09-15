package com.huobi.mercury.bas.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.huobi.mercury.bas.controller.request.UserLedgerRecordListReq;
import com.huobi.mercury.bas.controller.request.UserLedgerRecordUpdateReq;
import com.huobi.mercury.bas.dto.LendingPrincipal;
import com.huobi.mercury.bas.persistence.dao.UserLedgerRecordDAO;
import com.huobi.mercury.bas.persistence.entity.UserLedgerRecordEntity;
import com.huobi.mercury.bas.persistence.entity.UserLedgerRecordEntityExample;
import com.huobi.mercury.dataware.enums.OperTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class UserLedgerRecordService {

    @Resource
    private UserLedgerRecordDAO userLedgerRecordDAO;


    public long getInvestmentDuration(String chain,String userAddr, String projectCode){
        UserLedgerRecordEntityExample userLedgerRecordEntityExample = new UserLedgerRecordEntityExample();

        userLedgerRecordEntityExample.createCriteria().andChainEqualTo(chain)
                .andProjectCodeEqualTo(projectCode)
                .andUserAddrEqualTo(userAddr);

        userLedgerRecordEntityExample.setOrderByClause("f_time_at");
        userLedgerRecordEntityExample.setLimit(1);

        List<UserLedgerRecordEntity> userLedgerRecordEntities = userLedgerRecordDAO.selectByExample(userLedgerRecordEntityExample);
        if(CollectionUtils.isNotEmpty(userLedgerRecordEntities)){
            long millDiff = LocalDateTime.now().toEpochSecond(ZoneOffset.of("+8")) -
                    userLedgerRecordEntities.get(0).getTimeAt();
            Duration duration = Duration.ofSeconds(millDiff );
            return duration.toDays();
        }
        return 0;
    }

    public PageInfo<UserLedgerRecordEntity> getPageList(UserLedgerRecordListReq req) {

        PageInfo<UserLedgerRecordEntity> pageInfo = new PageInfo<>();
        UserLedgerRecordEntityExample example =new UserLedgerRecordEntityExample(){
            {
                UserLedgerRecordEntityExample.Criteria criteria = createCriteria();
                if (StringUtils.isNotBlank(req.getType())) {
                    criteria.andTypeEqualTo(req.getType());
                }
                if (StringUtils.isNotBlank(req.getProjectCode())) {
                    criteria.andProjectCodeEqualTo(req.getProjectCode());
                }
                if (StringUtils.isNotBlank(req.getSubIndex())) {
                    criteria.andSubIndexEqualTo(req.getSubIndex());
                }
                if (StringUtils.isNotBlank(req.getUserAddr())) {
                    criteria.andUserAddrEqualTo(req.getUserAddr().toLowerCase());
                }
                if (StringUtils.isNotBlank(req.getChain())) {
                    criteria.andChainEqualTo(req.getChain().toLowerCase());
                }
            }
        };
        example.setOrderByClause("f_time_at desc");
        long count = userLedgerRecordDAO.countByExample(example);

        if (count == 0) {
            return pageInfo;
        }

        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<UserLedgerRecordEntity> entities = userLedgerRecordDAO.selectByExample(example);

        pageInfo.setTotal(count);
        pageInfo.setList(entities);

        return pageInfo;
    }

    public int update(UserLedgerRecordUpdateReq req) {
        return userLedgerRecordDAO.updateByExampleSelective(
                new UserLedgerRecordEntity(){
                    {
                        setSubIndex(req.getSubIndex());
                        setModifiedTime(new Date());
                        setModifier(req.getModifier());
                        setModifierName(req.getModifierName());
                    }
                },
                new UserLedgerRecordEntityExample(){
                    {
                        UserLedgerRecordEntityExample.Criteria criteria = createCriteria();
                        criteria.andIdEqualTo(req.getId());
                    }
                }
        );
    }
}
