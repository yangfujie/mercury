package com.huobi.mercury.dataware.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.huobi.mercury.dataware.common.config.HoogleProjectConfig;
import com.huobi.mercury.dataware.enums.LendingProjectCodeEnum;
import com.huobi.mercury.dataware.manager.http.HoogleApi;
import com.huobi.mercury.dataware.manager.translator.SnapshotLeadingProjectTrans;
import com.huobi.mercury.dataware.manager.translator.UserProjectResponseTrans;
import com.huobi.mercury.dataware.mapper.SnapshotLendingProjectMapper;
import com.huobi.mercury.dataware.model.po.DictToken;
import com.huobi.mercury.dataware.model.po.SnapshotLendingProject;
import com.huobi.mercury.dataware.model.po.SnapshotPool;
import com.huobi.mercury.dataware.model.po.UserProjectSingle;
import com.huobi.mercury.dataware.service.DictTokenService;
import com.huobi.mercury.dataware.service.SnapshotLendingProjectService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.huobi.mercury.dataware.vo.SnapshotLendingResp;
import com.huobi.mercury.dataware.vo.UserProjectSnapshotRequest;
import com.huobi.mercury.support.common.utils.BeanCopyUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 借贷项目快照 服务实现类
 *
 * @author yfj
 * @since 2022-02-25
 */
@Service
@Slf4j
public class SnapshotLendingProjectServiceImpl extends ServiceImpl<SnapshotLendingProjectMapper, SnapshotLendingProject> implements SnapshotLendingProjectService {
    @Autowired
    private HoogleApi hoogleApi;

    @Autowired
    private DictTokenService dictTokenService;

    @Autowired
    private SnapshotLendingProjectMapper snapshotLendingProjectMapper;

    @Override
    public List<SnapshotLendingProject> leadingProjectInfoFromHoogle(LendingProjectCodeEnum projectCodeEnum, Long snapshotTime) {
        JSONObject json = new JSONObject();
        int errorCode = -1;
        List<SnapshotLendingProject> leadingProjectInfo = new ArrayList<>();
        try {
            json = hoogleApi.getLeadingProject(projectCodeEnum.getHoogleProjectCode());
            errorCode = json.getInteger("code");
        } catch (Exception e) {
            log.warn("获取{}借贷项目快照失败,Cause:{}", projectCodeEnum.getHoogleProjectCode(), e.toString());
            return leadingProjectInfo;
        }

        if (0 != errorCode) {
            log.warn("HoogleServiceImpl.getLeadingProject url resp {}", json.toJSONString());
            return leadingProjectInfo;
        }
        log.info("HoogleServiceImpl.getLeadingProject url resp {}", json.toJSONString());
        JSONObject data = json.getJSONObject("data");
        if (null == data) {
            log.warn("HoogleServiceImpl.getLeadingProject{} data为空");
            return leadingProjectInfo;
        }
        JSONObject debit = data.getJSONObject("debit_list");
        if (null == debit) {
            log.warn("HoogleServiceImpl.getLeadingProject{} debit_list空");
            return leadingProjectInfo;
        }
        JSONArray tokens = debit.getJSONArray("tokens");
        if (null == tokens || tokens.isEmpty()) {
            log.warn("HoogleServiceImpl.getLeadingProject{} tokens空");
            return leadingProjectInfo;
        }

        for (int i = 0; i < tokens.size(); i++) {
            JSONObject item = tokens.getJSONObject(i);
            SnapshotLendingProject projectToken = SnapshotLeadingProjectTrans.transFromHoogle(item, null);
            //币种转换
            String symbol = item.getString("symbol");
            projectToken.setSymbol(symbol);
            //质押和借出总额为0，做数值转换
            BigDecimal totalSupply = projectToken.getTotalSupply();
            if (0 == totalSupply.compareTo(BigDecimal.ZERO) && "SqiETH".equals(symbol)) {
                totalSupply = projectToken.getTotalSupplyValue().divide(projectToken.getPrice(), 18, BigDecimal.ROUND_HALF_UP);
                projectToken.setTotalSupply(totalSupply);
            }
            BigDecimal totalBorrow = projectToken.getTotalBorrow();
            if (0 == totalBorrow.compareTo(BigDecimal.ZERO) && "H2O".equals(symbol)) {
                totalBorrow = projectToken.getTotalBorrowValue().divide(projectToken.getPrice(), 18, BigDecimal.ROUND_HALF_UP);
                projectToken.setTotalBorrow(totalBorrow);
            }


            projectToken.setChainType(projectCodeEnum.getChainType());
            projectToken.setProjectCode(projectCodeEnum.getProjectCode());

            projectToken.setSnapshotTime(snapshotTime);
            leadingProjectInfo.add(projectToken);
        }
        return leadingProjectInfo;

    }

    @Override
    public List<SnapshotLendingProject> snapshotLendingProjectsFromHoogle(HoogleProjectConfig.ProjectProperties projectProperties, Long snapshotTime){
        JSONObject json = new JSONObject();
        int errorCode = -1;
        List<SnapshotLendingProject> leadingProjectInfo = new ArrayList<>();
        String chain = projectProperties.getHoogleCode().split("_")[0];
        try {
            json = hoogleApi.getLeadingProject(projectProperties.getHoogleCode());
            errorCode = json.getInteger("code");
        } catch (Exception e) {
            log.warn("获取{}借贷项目快照失败,Cause:{}", projectProperties.getHoogleCode(), e.toString());
            return leadingProjectInfo;
        }

        if (0 != errorCode) {
            log.warn("HoogleServiceImpl.getLeadingProject url resp {}", json.toJSONString());
            return leadingProjectInfo;
        }
        log.info("HoogleServiceImpl.getLeadingProject url resp {}", json.toJSONString());
        JSONObject data = json.getJSONObject("data");
        if (null == data) {
            log.warn("HoogleServiceImpl.getLeadingProject{} data为空",projectProperties.getHoogleCode());
            return leadingProjectInfo;
        }
        JSONObject debit = data.getJSONObject("debit_list");
        if (null == debit) {
            log.warn("HoogleServiceImpl.getLeadingProject{} debit_list空",projectProperties.getHoogleCode());
            return leadingProjectInfo;
        }
        JSONArray tokens = debit.getJSONArray("tokens");
        if (null == tokens || tokens.isEmpty()) {
            log.warn("HoogleServiceImpl.getLeadingProject{} tokens空",projectProperties.getHoogleCode());
            return leadingProjectInfo;
        }

        for (int i = 0; i < tokens.size(); i++) {
            JSONObject item = tokens.getJSONObject(i);
            SnapshotLendingProject projectToken = SnapshotLeadingProjectTrans.transFromHoogle(item, null);
            //币种转换
            String symbol = item.getString("symbol");
            projectToken.setSymbol(symbol);
            //质押和借出总额为0，做数值转换
            BigDecimal totalSupply = projectToken.getTotalSupply();
            if (0 == totalSupply.compareTo(BigDecimal.ZERO) && "SqiETH".equals(symbol)) {
                totalSupply = projectToken.getTotalSupplyValue().divide(projectToken.getPrice(), 18, BigDecimal.ROUND_HALF_UP);
                projectToken.setTotalSupply(totalSupply);
            }
            BigDecimal totalBorrow = projectToken.getTotalBorrow();
            if (0 == totalBorrow.compareTo(BigDecimal.ZERO) && "H2O".equals(symbol)) {
                totalBorrow = projectToken.getTotalBorrowValue().divide(projectToken.getPrice(), 18, BigDecimal.ROUND_HALF_UP);
                projectToken.setTotalBorrow(totalBorrow);
            }

            if(null!=projectProperties.getChain()&& !projectProperties.getChain().isEmpty()){
                chain = projectProperties.getChain();
            }
            projectToken.setChainType(chain);

            projectToken.setProjectCode(projectProperties.getCode());

            projectToken.setSnapshotTime(snapshotTime);
            leadingProjectInfo.add(projectToken);
        }
        return leadingProjectInfo;
    }

    @Override
    public void batchEnrichAndSave(LendingProjectCodeEnum projectCodeEnum, Long snapshotTime) {
        List<SnapshotLendingProject> leadingProjectInfo = leadingProjectInfoFromHoogle(projectCodeEnum, snapshotTime);
        saveBatch(leadingProjectInfo);
    }

    @Override
    public Long latestSnapshotTime() {
        SnapshotLendingProject one = this.getOne(
                Wrappers.lambdaQuery(SnapshotLendingProject.class)
                        .orderByDesc(SnapshotLendingProject::getSnapshotTime)
                        .last("limit 1")
        );
        if (null != one) {
            return one.getSnapshotTime();
        }
        return null;
    }

    @Override
    public List<SnapshotLendingResp> latestSnapshot() {
        // 1 获取最新快照时间
        Long latestSnapshotTime = latestSnapshotTime();
        log.info("latestSnapshotTime: {}", latestSnapshotTime);
        if (null == latestSnapshotTime) {
            return new ArrayList<>();
        }

        // 2 按照最新快照时间，获取最新批次快照数据
        List<SnapshotLendingProject> list = this.list(
                Wrappers.lambdaQuery(SnapshotLendingProject.class)
                        .eq(SnapshotLendingProject::getSnapshotTime, latestSnapshotTime)
        );

        // 3 包装返回
        return SnapshotLeadingProjectTrans.trans(list);
    }

    @Override
    public SnapshotLendingResp getSnapshotByContractAddr(String chain, String contractAddr, String tokenAddress) {
        SnapshotLendingProject snapshotLendingProject = snapshotLendingProjectMapper.selectByContractAddr(chain, contractAddr, tokenAddress);
        log.info("snapshotLendingProject=={}", snapshotLendingProject);
        if (null == snapshotLendingProject) {
            return null;
        }
        SnapshotLendingResp resp = new SnapshotLendingResp();
        BeanUtils.copyProperties(snapshotLendingProject, resp);
        return resp;
    }

    @Override
    public SnapshotLendingResp latestSnapshot(String projectCode, String symbol) {

        // 1 获取最新快照时间
        Long latestSnapshotTime = latestSnapshotTime();
        log.info("latestSnapshotTime: {}", latestSnapshotTime);
        if (null == latestSnapshotTime) {
            return null;
        }

        // 2 按照最新快照时间，获取最新批次快照数据
        SnapshotLendingProject one = getOne(
                Wrappers.lambdaQuery(SnapshotLendingProject.class)
                        .eq(SnapshotLendingProject::getSnapshotTime, latestSnapshotTime)
                        .eq(SnapshotLendingProject::getProjectCode, projectCode)
                        .eq(SnapshotLendingProject::getSymbol, symbol)
        );
        if (null == one) {
            return null;
        }
        return BeanCopyUtils.copyProperties(one, SnapshotLendingResp::new);
    }
}
