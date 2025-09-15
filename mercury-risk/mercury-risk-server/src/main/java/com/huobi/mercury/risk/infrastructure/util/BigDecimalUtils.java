package com.huobi.mercury.risk.infrastructure.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * BigDecimal工具类
 *
 * @author Zhihong Miao
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class BigDecimalUtils {

    /**
     * 获取四舍五入后的值
     *
     * @param value 输入值
     * @return 四射五人后的值
     * @author Zhihong Miao
     */
    public static BigDecimal getHalfUpValue(BigDecimal value) {
        if (Objects.isNull(value) || BigDecimal.ZERO.compareTo(value) == 0) {
            return new BigDecimal("0.00");
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 舍去多余位
     *
     * @param value 输入值
     * @return 舍去多余位后的值
     * @author Zhihong Miao
     */
    public static BigDecimal getFloor(BigDecimal value) {
        return getFloor(value, 2);
    }

    /**
     * 舍去多余位
     *
     * @param value 输入值
     * @return 舍去多余位后的值
     * @author Zhihong Miao
     */
    public static BigDecimal getFormat(BigDecimal value) {
        if (Objects.isNull(value) || BigDecimal.ZERO.compareTo(value) == 0) {
            return new BigDecimal("0.00");
        }
        return value;
    }


    /**
     * 舍去多余位
     *
     * @param value 输入值
     * @param scale 小数位
     * @return 舍去多余位后的值
     * @author Zhihong Miao
     */
    public static BigDecimal getFloor(BigDecimal value, int scale) {
        if (Objects.isNull(value) || BigDecimal.ZERO.compareTo(value) == 0) {
            return new BigDecimal("0.00");
        }
        return value.setScale(scale, RoundingMode.FLOOR);
    }

    public static String getFloorString(BigDecimal value, int scale){
        if (Objects.isNull(value) || BigDecimal.ZERO.compareTo(value) == 0) {
            return new BigDecimal("0.00").setScale(scale, RoundingMode.FLOOR).stripTrailingZeros().toPlainString();
        }
        return value.setScale(scale, RoundingMode.FLOOR).stripTrailingZeros().toPlainString();
    }
}
