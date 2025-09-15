package com.huobi.mercury.risk.lp_management.service.alert;

import com.google.common.collect.Lists;
import com.huobi.mercury.dataware.enums.ProjectCodeEnum;
import com.huobi.mercury.dataware.remote.TokenRemoteService;
import com.huobi.mercury.dataware.vo.TokenInfoRequest;
import com.huobi.mercury.dataware.vo.TokenResp;
import com.huobi.mercury.risk.authuser.util.OperatorUtil;
import com.huobi.mercury.risk.infrastructure.contract.dto.RefFinanceStablePoolInfo;
import com.huobi.mercury.risk.infrastructure.contract.projects.NearRefFinanceContractService;
import com.huobi.mercury.risk.infrastructure.enums.ChainTypeEnum;
import com.huobi.mercury.risk.infrastructure.enums.YesNoEnum;
import com.huobi.mercury.risk.infrastructure.util.ApiResultUtil;
import com.huobi.mercury.risk.lp_management.entity.LpPoolInfoAlert;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
public class NearRefAlertServiceImpl extends AbstractLpOffsetAndDeepAlert{

    @Resource
    private NearRefFinanceContractService nearRefFinanceContractService;
    @Resource
    private TokenRemoteService tokenRemoteService;

    public NearRefAlertServiceImpl() {
        super(ProjectCodeEnum.REF_FINACE.getProjectCode(), ChainTypeEnum.NEAR);
    }

    @Override
    public void process() {
        supportOffsetAlertConfig.getRefPoolIdMap().forEach(this :: doProcess);
    }

    @Override
    public List<LpPoolInfoAlert> gatherThreePoolInfo(String poolId, String poolSymbol){
        LocalDateTime snapshotTime = LocalDateTime.now();
        RefFinanceStablePoolInfo refThreePoolInfo = nearRefFinanceContractService.getStablePool(Integer.valueOf(poolId));
        if(Objects.isNull(refThreePoolInfo)
                || CollectionUtils.isEmpty(refThreePoolInfo.getTokenAccountIds())
                || CollectionUtils.isEmpty(refThreePoolInfo.getAmountsNormalized())){
            return Lists.newArrayList();
        }
        List<String> tokenAccountIds = refThreePoolInfo.getTokenAccountIds();
        List<BigDecimal> amountsNormalized = refThreePoolInfo.getAmountsNormalized();
        List<LpPoolInfoAlert> newList = Lists.newArrayList();
        for(int i =0;i<tokenAccountIds.size();i++){
            String accountId = tokenAccountIds.get(i);
            BigDecimal tokenReserve = amountsNormalized.get(i);
            TokenInfoRequest request = new TokenInfoRequest();
            request.setChain(chainTypeEnum.getTypeName());
            request.setAddress(accountId);
            TokenResp tokenResp = ApiResultUtil.dealResult(tokenRemoteService.info(request));
            LpPoolInfoAlert build = LpPoolInfoAlert.builder()
                    .projectCode(projectCode)
                    .chain(chainTypeEnum.getTypeName())
                    .poolAddress(poolId)
                    .poolSymbol(poolSymbol)
                    .tokenSymbol(tokenResp.getSymbol())
                    .tokenAddress(accountId)
                    .tokenReserve(tokenReserve)
                    .snapshotTime(snapshotTime)
                    .deleted(YesNoEnum.NO.getValue()).build();
            OperatorUtil.buildCreatedAndModify(build,OperatorUtil.getSysModifyModel());
            newList.add(build);
        }
        return newList;
    }



}
