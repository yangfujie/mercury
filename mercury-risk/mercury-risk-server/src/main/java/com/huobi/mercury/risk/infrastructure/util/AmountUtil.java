package com.huobi.mercury.risk.infrastructure.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;

/**
 * @author zhaoxiangyu
 * @since 2022/4/27 4:22 下午
 */
public class AmountUtil {

    /**
     * 转成ether
     */
    public static BigDecimal getAmountEther(BigDecimal amount, int decimal) {
        AssertUtil.notNull(amount, "amount can not be null");
        return amount.divide(BigDecimal.TEN.pow(decimal), decimal, RoundingMode.DOWN);
    }

    /**
     * 转成ether
     */
    public static BigDecimal getAmountEther(BigInteger amount, int decimal) {
        AssertUtil.notNull(amount, "amount can not be null");
        return new BigDecimal(amount).divide(BigDecimal.TEN.pow(decimal), decimal, RoundingMode.DOWN);
    }

    /**
     * 转成wei
     */
    public static BigInteger getAmountWei(BigDecimal amount, int decimal) {
        return amount.multiply(BigDecimal.TEN.pow(decimal)).setScale(decimal, RoundingMode.DOWN).toBigInteger();
    }
}
