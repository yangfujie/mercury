package com.huobi.mercury.risk.lp_management.enums;

import com.google.common.collect.Lists;
import com.huobi.mercury.risk.lp_management.vo.DictVo;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * lp_detail status枚举
 *
 * @author wangchong
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum LpDetailStatusEnum {

    /**
     * 未移除
     */
    NOT_REMOVED("NOT_REMOVED", "未拆除"),
    /**
     * 移除中
     */
    REMVING("REMVING", "拆除中"),
    /**
     * 已移除
     */
    REMOVED("REMOVED", "已拆除");

    private final String code;

    private final String description;


    public static String getDescription(String code) {
        if (StringUtils.isEmpty(code)) {
            return StringUtils.EMPTY;
        }
        for (LpDetailStatusEnum lpDetailStatusEnum : LpDetailStatusEnum.values()) {
            if (Objects.equals(lpDetailStatusEnum.code, code)) {
                return lpDetailStatusEnum.getDescription();
            }
        }
        return StringUtils.EMPTY;
    }

    public static List<DictVo> toDict() {
        return Lists.newArrayList(LpDetailStatusEnum.values()).stream()
                .map(statusEnum -> new DictVo(statusEnum.getDescription(), statusEnum.getCode()))
                .collect(Collectors.toList());
    }


}
