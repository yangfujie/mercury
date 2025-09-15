package com.huobi.mercury.dataware.enums;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum OperTypeEnum {

    ADD_LIQUIDITY("addLiquidity", "添加流动性"),
    REMOVE_LIQUIDITY("removeLiquidity", "移除流动性"),
    CLAIM("claim", "提取奖励"),
    SWAP("swap", "兑换"),
    STAKE("stake", "质押"),
    UNSTAKE("unstake", "撤出质押"),
    SUPPLY("supply", "存款"),
    REDEEM("redeem","取款"),
    BORROW("borrow", "借款"),
    REPAY("repay", "还款"),
    SUPPLY_AND_BORROW("supplyAndBorrow", "存和借"),
    ADD_LIQUIDITY_AND_STAKE("addLiquidityAndStake", "添加流动性并质押"),
    REMOVE_LIQUIDITY_AND_UNSTAKE("removeLiquidityAndUnstake", "取回并移除流动性"),

    CLAIM_FEE("claimFee", "领取手续费"),

    STAKE_OR_UNSTAKE("stakeOrUnstake", "质押或取款"),
    REQUEST_STAKE("requestStake", "质押申请"),
    REQUEST_UNSTAKE("requestUnstake", "申请取款"),
    STAKE_AND_STAKE("stakeAndStake", "质押再质押"),
    BATCH_STAKE_OR_UNSTAKE("batchStakeOrUnstake", "批量质押或取款"),

    UN_STAKE_OR_STAKE_AND_STAKE("unStakeOrStakeAndStake", "取款或质押再质押"),
    ;

    private final String code;
    private final String name;

    public static OperTypeEnum fromCode(String code){
        return Arrays.stream(OperTypeEnum.values())
                .filter(item -> item.code.equals(code))
                .findFirst().orElse(null);
    }
}
