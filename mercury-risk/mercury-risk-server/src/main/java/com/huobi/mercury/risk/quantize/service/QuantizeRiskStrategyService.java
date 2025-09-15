package com.huobi.mercury.risk.quantize.service;

import com.huobi.mercury.risk.quantize.entity.QuantizeRiskStrategy;
import com.baomidou.mybatisplus.extension.service.IService;
import com.huobi.mercury.risk.quantize.vo.SaveQuantizeRiskStrategyVo;

import java.util.List;

/**
 * 量化风控策略 服务类
 *
 * @author zzb
 * @since 2022-06-11
 */
public interface QuantizeRiskStrategyService extends IService<QuantizeRiskStrategy> {

    List<QuantizeRiskStrategy> getStrategyListByQuantizeId(Integer quantizeId);

    void saveStrategyList(SaveQuantizeRiskStrategyVo vo);
}
