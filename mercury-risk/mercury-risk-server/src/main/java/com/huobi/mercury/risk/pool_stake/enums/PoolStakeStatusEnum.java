package com.huobi.mercury.risk.pool_stake.enums;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 质押记录状态
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum PoolStakeStatusEnum {

    /**
     * 初始化
     */
    INIT(),
    /**
     * 确认
     */
    CONFIRM();


}
