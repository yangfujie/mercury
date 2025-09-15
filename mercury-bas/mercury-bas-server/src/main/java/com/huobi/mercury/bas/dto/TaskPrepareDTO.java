package com.huobi.mercury.bas.dto;

import com.huobi.mercury.bas.controller.response.common.TokenInfo;
import com.huobi.mercury.bas.enums.ProjectType;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * Created on 2022/5/12.
 *
 * @author cy
 */
@Data
public class TaskPrepareDTO {
    // 项目信息
    @NotNull
    private Project project;
    // 项目矿池类型（lp:LP挖矿；single:单币挖矿；lending:借贷挖矿）
    @NotBlank
    private String projectType;
    // 待领取矿池记录
    @NotEmpty(message = "矿池列表不能为空")
    private List<Pool> pools;

    @Data
    public static class Project {
        private String code;
        private String name;
        private String chain;
    }

    @Data
    public static class Pool {
        // 钱包地址
        @NotBlank
        private String userAddr;
        // 矿池名称
        @NotBlank
        private String poolName;
        // 矿池地址
        private String poolAddress;
        // 关联借贷信息
        private LendInfo lendInfo;
        // 存入信息
        private List<TokenInfo> supplyInfo;
        // 待领取收益信息
        private List<TokenInfo> pendingClaimInfo;
        // 是否swap：如果t_project_claim_config表中无项目矿池的记录，默认否
        private Integer enableSwap;
        // config id: 0: 无个性化配置， 大于0: 有个性化配置
        private long configId;
    }

    @Data
    public static class LendInfo {
        private String projectCode;

        private String projectName;

        private List<TokenInfo> supplyInfo;
    }

//    @Data
//    public static class TokenInfo {
//        // 地址
//        private String address;
//
//        // 币种符号
//        private String symbol;
//
//        // 金额
//        private BigDecimal amount;
//
//        // 价格
//        private BigDecimal price;
//
//        // 价值
//        private BigDecimal value;
//
//        // 占比
//        private BigDecimal rate;
//    }
}
