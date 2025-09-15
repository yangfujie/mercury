package com.huobi.mercury.risk.lp_management.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.huobi.mercury.risk.lp_management.dto.LpRecordDto;
import com.huobi.mercury.risk.lp_management.dto.RemoveLpUpdateTokenDto;
import com.huobi.mercury.risk.lp_management.entity.LpDetailToken;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * lp明细的关联token信息 服务类
 * </p>
 *
 * @author colin
 * @since 2022-02-23
 */
public interface LpDetailTokenService extends IService<LpDetailToken> {

    List<LpDetailToken> generateLpDetailTokens(LpRecordDto lpRecordDto);

    List<LpDetailToken> generateTokensByDiscountedAndLoseAndTrading(RemoveLpUpdateTokenDto tokenDto);

    void deleteByLpDetailId(Long lpDetailId);

    List<LpDetailToken> getByDetailIds(List<Long> detailIds);

    Map<String,LpDetailToken> getMapByLpDetailId(Long lpDetailId);

    Map<Long, List<LpDetailToken>> getMapByDetailIds(List<Long> lpDetailIds);

    LpDetailToken findToken0(Long lpDetailId);

    LpDetailToken findToken1(Long lpDetailId);

    void updateRemovedByDiscountedInitialAmountIsZero();

    List<LpDetailToken> getValidByTokenAddress(List<Long> lpDetailIds,String tokenAddress);

}
