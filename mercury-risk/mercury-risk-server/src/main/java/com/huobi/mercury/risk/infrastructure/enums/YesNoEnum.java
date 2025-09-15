package com.huobi.mercury.risk.infrastructure.enums;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum YesNoEnum {

    NO(0,"否"),
    YES(1,"是");

    private final Integer value;

    private final String Description;

    public static YesNoEnum getByValue(Integer value) {
        if (Objects.isNull(value)) {
            return null;
        }
        for (YesNoEnum yesNoEnum : YesNoEnum.values()) {
            if (Objects.equals(yesNoEnum.getValue(), value)) {
                return yesNoEnum;
            }
        }
        return null;
    }

}
