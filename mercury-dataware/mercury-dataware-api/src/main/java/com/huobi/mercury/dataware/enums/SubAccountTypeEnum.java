package com.huobi.mercury.dataware.enums;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 交易所账户类型
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum SubAccountTypeEnum {
    COIN("coin","01"),
    CONTRACT("contract","02"),
    OPTION("option","03");


    private final String code;
    private final String value;
}
