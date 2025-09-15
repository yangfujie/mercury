package com.huobi.mercury.risk.lp_management.common.adapter;

import com.google.common.collect.Lists;
import com.huobi.mercury.risk.infrastructure.common.NumberConstant;
import com.huobi.mercury.risk.infrastructure.service.IJsonService;
import com.huobi.mercury.risk.lp_management.dto.LpRecordDto;
import com.huobi.mercury.risk.lp_management.entity.LpDetail;
import com.huobi.mercury.risk.lp_management.entity.LpDetailToken;
import com.huobi.mercury.risk.lp_management.enums.LpDetailStatusEnum;
import com.huobi.mercury.risk.lp_management.vo.LpDetailListVo;
import org.apache.commons.collections4.CollectionUtils;

import java.math.RoundingMode;
import java.sql.Date;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class LpDetailAdapter {


    public static LpDetail adapterAddedLpDetail(LpRecordDto lpRecordDto, IJsonService jsonService) {
        if (lpRecordDto == null) {
            return null;
        }
        LpDetail lpDetail = new LpDetail();
        lpDetail.setProjectCode(lpRecordDto.getProjectCode());
        lpDetail.setUserAddr(lpRecordDto.getUserAddr());
        lpDetail.setLpTokenAddr(lpRecordDto.getLpTokenAddr());
        lpDetail.setChain(lpRecordDto.getChain());
        List<String> tokenSymbols = jsonService.jsonStringToList(lpRecordDto.getTokenSymbols());

        final String lpName =
                tokenSymbols.stream()
                        .collect(Collectors.joining("-"));
        lpDetail.setLpName(lpName);
        lpDetail.setToAddress(lpRecordDto.getToAddress());
        lpDetail.setSubIndex(lpRecordDto.getSubIndex());
        lpDetail.setAddTxHash(lpRecordDto.getTrxHash());
        lpDetail.setLpStatus(LpDetailStatusEnum.NOT_REMOVED.getCode());
        lpDetail.setType(lpRecordDto.getLpType());
        lpDetail.setInitialAmount(lpRecordDto.getLpTokenAmount());
        lpDetail.setCurrentAmount(lpRecordDto.getLpTokenAmount());
        lpDetail.setCurrentUsdValue(lpRecordDto.getLpTokenPrice());
        lpDetail.setCreatedTime(lpRecordDto.getCreateTime());
        lpDetail.setModifiedTime(lpRecordDto.getModifiedTime());
        return lpDetail;
    }

    public static List<LpDetailListVo> adapterLpDetailListVoList(List<LpDetail> list, Map<Long, List<LpDetailToken>> lpDetailTokenMap) {
        if (CollectionUtils.isEmpty(list) || Objects.isNull(lpDetailTokenMap)) {
            return Lists.newArrayList();
        }
        return list.stream().map(detail -> adapterLpDetailListVo(detail, lpDetailTokenMap.get(detail.getId()))).filter(Objects::nonNull).collect(Collectors.toList());
    }

    public static LpDetailListVo adapterLpDetailListVo(LpDetail lpDetail, List<LpDetailToken> detailTokenList) {
        if (lpDetail == null) {
            return null;
        }
        LpDetailListVo lpDetailListVo = new LpDetailListVo();
        lpDetailListVo.setId(lpDetail.getId());
        lpDetailListVo.setLpName(lpDetail.getLpName());
        lpDetailListVo.setLpStatus(lpDetail.getLpStatus());
        lpDetailListVo.setLpStatusDescription(LpDetailStatusEnum.getDescription(lpDetail.getLpStatus()));
        lpDetailListVo.setSubAccountId(lpDetail.getSubIndex());
        lpDetailListVo.setCurrentLpAmount(lpDetail.getCurrentAmount());
        lpDetailListVo.setCurrentLpUsdValue(lpDetail.getCurrentAmount().multiply(lpDetail.getCurrentUsdValue()).setScale(10, RoundingMode.DOWN));
        lpDetailListVo.setUserAddr(lpDetail.getUserAddr());
        lpDetailListVo.setModifyTime(Date.from(lpDetail.getModifiedTime().atZone(ZoneId.systemDefault()).toInstant()));
        if (CollectionUtils.isEmpty(detailTokenList)) {
            return lpDetailListVo;
        }
        List<LpDetailToken> token0List = detailTokenList.stream().filter(detailToken -> Objects.equals(detailToken.getTokenName(), "token0")).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(token0List)) {
            LpDetailToken token0 = token0List.get(NumberConstant.ZERO);
            lpDetailListVo.setCurrentTokenZeroAmount(token0.getCurrentEstimateAmount());
            lpDetailListVo.setCurrentTokenZeroUsdValue(token0.getCurrentEstimateAmount().multiply(token0.getCurrentUsdValue()).setScale(10, RoundingMode.DOWN));
            lpDetailListVo.setInitialTokenZeroAmount(token0.getDiscountedInitialAmount());
            lpDetailListVo.setInitialTokenZeroUsdValue(token0.getDiscountedInitialAmount().multiply(token0.getCurrentUsdValue()).setScale(10, RoundingMode.DOWN));
            lpDetailListVo.setCurrentLoseTokenZeroAmount(token0.getCurrentLoseAmount());
            lpDetailListVo.setCurrentLoseTokenZeroUsdValue(token0.getCurrentLoseAmount().multiply(token0.getCurrentUsdValue()).setScale(10, RoundingMode.DOWN));
            lpDetailListVo.setCurrentEstimateTokenZeroLoseAmount(token0.getCurrentEstimateLoseAmount());
            lpDetailListVo.setCurrentEstimateTokenZeroLoseUsdValue(token0.getCurrentEstimateLoseAmount().multiply(token0.getCurrentUsdValue()).setScale(10, RoundingMode.DOWN));
            lpDetailListVo.setTokenZeroLpTradingFee(token0.getLpTradingFee());
            lpDetailListVo.setTokenZeroLpTradingFeeUsdValue(token0.getLpTradingFee().multiply(token0.getCurrentUsdValue()).setScale(10, RoundingMode.DOWN));
            lpDetailListVo.setTokenZeroLpEstimateTradingFee(token0.getLpEstimateTradingFee());
            lpDetailListVo.setTokenZeroLpEstimateTradingFeeUsdValue(token0.getLpEstimateTradingFee().multiply(token0.getCurrentUsdValue()).setScale(10, RoundingMode.DOWN));
        }
        List<LpDetailToken> token1List = detailTokenList.stream().filter(detailToken -> Objects.equals(detailToken.getTokenName(), "token1")).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(token1List)) {
            LpDetailToken token1 = token1List.get(NumberConstant.ZERO);
            lpDetailListVo.setCurrentTokenOneAmount(token1.getCurrentEstimateAmount());
            lpDetailListVo.setCurrentTokenOneUsdValue(token1.getCurrentEstimateAmount().multiply(token1.getCurrentUsdValue()).setScale(10, RoundingMode.DOWN));
            lpDetailListVo.setInitialTokenOneAmount(token1.getDiscountedInitialAmount());
            lpDetailListVo.setInitialTokenOneUsdValue(token1.getDiscountedInitialAmount().multiply(token1.getCurrentUsdValue()).setScale(10, RoundingMode.DOWN));
            lpDetailListVo.setCurrentLoseTokenOneAmount(token1.getCurrentLoseAmount());
            lpDetailListVo.setCurrentLoseTokenOneUsdValue(token1.getCurrentLoseAmount().multiply(token1.getCurrentUsdValue()).setScale(10, RoundingMode.DOWN));
            lpDetailListVo.setCurrentEstimateTokenOneLoseAmount(token1.getCurrentEstimateLoseAmount());
            lpDetailListVo.setCurrentEstimateTokenOneLoseUsdValue(token1.getCurrentEstimateLoseAmount().multiply(token1.getCurrentUsdValue()).setScale(10, RoundingMode.DOWN));
            lpDetailListVo.setTokenOneLpTradingFee(token1.getLpTradingFee());
            lpDetailListVo.setTokenOneLpTradingFeeUsdValue(token1.getLpTradingFee().multiply(token1.getCurrentUsdValue()).setScale(10, RoundingMode.DOWN));
            lpDetailListVo.setTokenOneLpEstimateTradingFee(token1.getLpEstimateTradingFee());
            lpDetailListVo.setTokenOneLpEstimateTradingFeeUsdValue(token1.getLpEstimateTradingFee().multiply(token1.getCurrentUsdValue()).setScale(10, RoundingMode.DOWN));
        }
        return lpDetailListVo;
    }

}
