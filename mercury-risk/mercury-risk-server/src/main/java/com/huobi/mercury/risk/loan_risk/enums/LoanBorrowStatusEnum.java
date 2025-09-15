package com.huobi.mercury.risk.loan_risk.enums;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * com.huobi.mercury.risk.loan
 *
 * @author zenghaifei
 * @version 1.0, 2022/3/14
 */
@Getter
public enum LoanBorrowStatusEnum {
    Borrowing("borrowing"),
    Repaying("repaying"),
    Repayed("repayed");

    private String typeName;

    LoanBorrowStatusEnum(String typeName) {
        this.typeName = typeName;
    }

    public static LoanBorrowStatusEnum getLoanBorrowStatusEnum(String typeName) {
        if (StringUtils.isBlank(typeName)) {
            return null;
        }
        for (LoanBorrowStatusEnum loanBorrowStatusEnum : LoanBorrowStatusEnum.values()) {
            if (Objects.equals(loanBorrowStatusEnum.typeName, typeName)) {
                return loanBorrowStatusEnum;
            }
        }
        return null;
    }
}
