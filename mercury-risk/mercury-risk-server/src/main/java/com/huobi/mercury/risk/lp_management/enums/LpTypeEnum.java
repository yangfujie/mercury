package com.huobi.mercury.risk.lp_management.enums;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * lp 挖矿类型
 *
 * @author wangchong
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum LpTypeEnum {
    UNISWAP_V2_ALIKE,
    CURVE_ALIKE
}
