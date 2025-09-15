package com.huobi.mercury.risk.lp_management.service.alert;

import com.google.common.collect.Lists;
import com.huobi.mercury.dataware.enums.ProjectCodeEnum;
import com.huobi.mercury.dataware.remote.TokenRemoteService;
import com.huobi.mercury.dataware.vo.TokenInfoRequest;
import com.huobi.mercury.dataware.vo.TokenResp;
import com.huobi.mercury.risk.authuser.util.OperatorUtil;
import com.huobi.mercury.risk.infrastructure.enums.ChainTypeEnum;
import com.huobi.mercury.risk.infrastructure.enums.YesNoEnum;
import com.huobi.mercury.risk.infrastructure.util.ApiResultUtil;
import com.huobi.mercury.risk.lp_management.dto.EthBalancerV2PoolTokens;
import com.huobi.mercury.risk.lp_management.entity.LpPoolInfoAlert;
import com.huobi.mercury.risk.lp_management.project.EthBalancerV2Impl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.generated.Uint256;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
@Slf4j
public class EthBalancerAlertServiceImpl extends AbstractLpOffsetAndDeepAlert{

    @Resource
    private EthBalancerV2Impl ethBalancerV2;
    @Resource
    private TokenRemoteService tokenRemoteService;

    public EthBalancerAlertServiceImpl() {
        super(ProjectCodeEnum.ETH_Balancer_V2.getProjectCode(), ChainTypeEnum.ETH);
    }

    @Override
    public void process() {
        supportOffsetAlertConfig.getEthBalancerMap().forEach(this :: doProcess);
    }

    @Override
    public List<LpPoolInfoAlert> gatherThreePoolInfo(String poolId, String poolSymbol){
        LocalDateTime snapshotTime = LocalDateTime.now();
        EthBalancerV2PoolTokens poolTokens = ethBalancerV2.getPoolTokens(poolId);

        if(Objects.isNull(poolTokens)
                || CollectionUtils.isEmpty(poolTokens.getTokens())
                || CollectionUtils.isEmpty(poolTokens.getBalances())){
            return Lists.newArrayList();
        }
        List<Uint256> balances = poolTokens.getBalances();
        List<Address> tokens = poolTokens.getTokens();
        List<LpPoolInfoAlert> newList = Lists.newArrayList();
        for(int i =0;i<tokens.size();i++){
            String tokenAddress = tokens.get(i).getValue();
            Uint256 tokenReserve = balances.get(i);
            TokenInfoRequest request = new TokenInfoRequest();
            request.setChain(chainTypeEnum.getTypeName());
            request.setAddress(tokenAddress);
            TokenResp tokenResp = ApiResultUtil.dealResult(tokenRemoteService.info(request));
            LpPoolInfoAlert build = LpPoolInfoAlert.builder()
                    .projectCode(projectCode)
                    .chain(chainTypeEnum.getTypeName())
                    .poolAddress(poolId.toLowerCase(Locale.ROOT))
                    .poolSymbol(poolSymbol)
                    .tokenSymbol(tokenResp.getSymbol())
                    .tokenAddress(tokenAddress.toLowerCase(Locale.ROOT))
                    .tokenReserve(new BigDecimal(tokenReserve.getValue()).divide(new BigDecimal(10).pow(tokenResp.getDecimals().intValue()), tokenResp.getDecimals().intValue(), RoundingMode.DOWN))
                    .snapshotTime(snapshotTime)
                    .deleted(YesNoEnum.NO.getValue()).build();
            OperatorUtil.buildCreatedAndModify(build,OperatorUtil.getSysModifyModel());
            newList.add(build);
        }
        return newList;
    }



}
