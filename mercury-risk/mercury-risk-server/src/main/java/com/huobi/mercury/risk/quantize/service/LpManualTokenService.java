package com.huobi.mercury.risk.quantize.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.huobi.mercury.risk.authuser.model.ModifyModel;
import com.huobi.mercury.risk.quantize.entity.LpManual;
import com.huobi.mercury.risk.quantize.entity.LpManualToken;
import com.huobi.mercury.risk.quantize.vo.LpManualTokenVO;

import java.util.List;

/**
 * 手动添加LP-token关联表 服务类
 *
 * @author zhaoyc
 * @since 2022-04-19
 */
public interface LpManualTokenService extends IService<LpManualToken> {

    /**
     * 新增/编辑
     * @param tokenVOS
     * @param loginUser
     * @param latest
     */
    void operate(List<LpManualTokenVO> tokenVOS, ModifyModel loginUser, LpManual latest);
}
