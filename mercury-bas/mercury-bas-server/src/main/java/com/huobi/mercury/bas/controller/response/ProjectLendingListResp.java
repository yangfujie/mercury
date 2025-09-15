package com.huobi.mercury.bas.controller.response;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName ProjectLendingListResp
 * @Description 借贷数据 projectList Resp
 * @Author zhaoyangchang
 * @Date 2022/3/2 下午5:08
 * @Version 1.0.0
 */
@Data
public class ProjectLendingListResp implements Serializable {
    private static final long serialVersionUID = 8618556948338104664L;

    /**
     * 投资项目Code
     */
    private String projectCode;

    /**
     * 投资项目Name
     */
    private String projectName;

    /**
     * 项目logo 图片地址
     */
    private String projectLogo;

    /**
     * 链
     */
    private String chain;

    /**
     * 存入总资产
     */
    private BigDecimal totalLend;

    /**
     * 借出总资产
     */
    private BigDecimal totalBorrow;

    /**
     * 矿池健康度
     */
    private BigDecimal health;

    /**
     * 总收益
     */
    private BigDecimal totalReward;

    /**
     * 已领取收益
     */
    private BigDecimal claimedReward;

    /**
     * 待领取收益
     */
    private BigDecimal pendingReward;

    /**
     * 单个用户存入天数
     */
    // private BigDecimal investmentDuration;

    /**
     * 实际收益率
     */
    private BigDecimal realApy;

    /**
     * 存入list
     */
    private List<UserProjectLendingListResp.Lend> lends;

    /**
     * 借出list
     */
    private List<UserProjectLendingListResp.Borrow> borrows;

    /**
     * claimReward list
     */
    private List<UserProjectLendingListResp.ClaimReward> claimRewards;

    /**
     * pendingReward list
     */
    private List<UserProjectLendingListResp.PendingReward> pendingRewards;

    /**
     * health list
     */
    private List<UserProjectLendingListResp.Health> healths;

}
