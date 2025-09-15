package com.huobi.mercury.dataware.enums;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum ProjectCodeEnum {
    //p0
    VVS_Finance("cronos_vvs", "cro", "cro_vvs"),
    MM_Finance("cronos_mm", "cro", "cro_mmf"),
    Sushi("arbitrum_sushi", "arb", "arb_sushiswap"),
    ProtoFi("ftm_protofi", "ftm", "ftm_protofi"),

    //
    Platypus("avax_platypus", "avax", "avax_platypus"),
    Alpha_Homora_V2("avax_alpha", "avax", "avax_alpha2"),
    Solidex("ftm_solidex", "ftm", "ftm_solidex"),
    MM_VAULT("cronos_mm_vault", "cro", "cro_vaultmmf"),


    //新增p0
    HECO_HERMES_V1("heco_hermes_v1", "heco", "heco_hermes_v1"),
    HECO_HERMES_V2("heco_hermes_v2", "heco", "heco_hermes_v2"),
    BSC_HERMES_V2("bsc_hermes_v2", "bsc", "bsc_hermes_v2"),

    //p1-p0
    QuickSwap("polygon_quickswap", "matic", "matic_quickswap"),
    NETSWAP("metis_netswap", "metis", "metis_netswap"),
    //三币挖矿
    AVAX_CURVE("avax_curve", "avax", "avax_curve"),

    //p1-p1
    Balancer_V2("polygon_balancer", "matic", "matic_balancer2"),
    HECO_MDEX("heco_mdex", "heco", "heco_mdex"),

    ETH_Balancer_V2("eth_balancer", "eth", "balancer2"),
    SushiSwap("eth_sushi", "eth", "sushiswap"),
    Tokenmak("eth_tokenmak", "eth", "tokemak"),

    // P2
    Yearn("ftm_yearn", "ftm", "ftm_yearn2"),
    SOLO_TOP("polygon_solotop", "matic", "matic_solo"),

    Alpaca_Finance("bsc_alpaca", "bsc", "bsc_alpacafinance"),
    BSC_MDEX("bsc_mdex", "bsc", "bsc_mdex"),
    Biswap("bsc_biswap", "bsc", "bsc_biswap"),

//    Raydium("","sol",""),
//    Marinade_Finance("","sol",""),
//    Francium("","sol",""),

    //混合项目
    Defrost_LP("avax_defrost_lp", "avax", "avax_defrost_lp"),
    DeFrost_SINGLE("avax_defrost_single", "avax", "avax_defrost_single"),

    //二期项目
    BSC_SOLO_TOP("bsc_solotop", "bsc", "bsc_solo"),
    Shiba_Fantom("ftm_shibaswap", "ftm", "ftm_shibafantom"),

    BSC_STARGATE("bsc_stargate", "bsc", "bsc_stargate"),
    POLY_STARGATE("polygon_stargate", "matic", "matic_stargate"),
    ARB_STARGATE("arbitrum_stargate", "arb", "arb_stargate"),
    STARGATE("eth_stargate", "eth", "stargate"),
    HECO_BOOSTER_LP("heco_booster_lp", "heco", "heco_booster_lp"),
    METIS_Starstream("metis_starstream", "metis", "metis_starstream"),

    AURORA_Trisolaris("aurora_trisolaris", "aurora", "aurora_trisolaris"),
    Vector("avax_vector", "avax", "avax_vector"),
    IZUMI("arbitrum_izumi", "arb", "arb_izumi"),

    Capricorn_TEST("test_cube_capricorn", "cubetest", "cubetest_capswap"),
    Capricorn("cube_capricorn", "cube", "cube_capswap"),

    BSC_PancakeSwap("bsc_pancake", "bsc", "bsc_pancakeswap"),
    AVAX_STARGATE("avax_stargate", "avax", "avax_stargate"),
    ShibaSwap("eth_shibaswap", "eth", "shibaswap"),
    TRANCHESS("bsc_tranchess", "bsc", "bsc_tranchess"),
    REF_FINACE("near_ref_finance", "near", "near_ref_finance"),
    HECO_SOLO_TOP("heco_solotop", "heco", "heco_solo"),
    ETH_CURVE("eth_curve","eth","curve"),
    POLYGON_CURVE("polygon_curve","matic","matic_curve"),
    ETH_CONVEX("eth_convex","eth","convex"),



    //风控专需

    SOLIDLY("", "ftm", "ftm_solidly"),

    Alpha_Homora("", "bsc", "bsc_alpha");


    /**
     * Hoogle上的项目code
     */
    private String hoogleProjectCode;

    /**
     * 所属交易链
     */
    private String chainType;

    /**
     * 项目编码
     */
    private String projectCode;


    public static ProjectCodeEnum fromProjectCode(String code) {
        return Arrays.stream(ProjectCodeEnum.values()).filter(item -> item.getProjectCode().equals(code)).findFirst().orElse(null);
    }
}
