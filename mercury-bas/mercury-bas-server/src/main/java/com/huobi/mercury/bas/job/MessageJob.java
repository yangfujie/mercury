package com.huobi.mercury.bas.job;

import cn.hutool.core.date.DateUtil;
import com.google.common.collect.ImmutableMap;
import com.huobi.mercury.bas.common.MessageTemplate;
import com.huobi.mercury.bas.controller.response.*;
import com.huobi.mercury.bas.dto.alarm.InvestOverviewAlarm;
import com.huobi.mercury.bas.dto.alarm.WalletBalanceAlaram;
import com.huobi.mercury.bas.manager.BaseCommonManager;
import com.huobi.mercury.bas.manager.InvestDetailAssertManager;
import com.huobi.mercury.bas.manager.InvestOverviewManager;
import com.huobi.mercury.bas.service.UserProjectService;
import com.huobi.mercury.bas.utils.TextFormatUtil;
import com.huobi.mercury.dataware.vo.TokenInfo;
import com.huobi.mercury.dataware.vo.UserProjectSnapshotRequest;
import com.huobi.mercury.message.DingDingSender;
import com.huobi.mercury.support.common.utils.BeanCopyUtils;
import com.huobi.mercury.support.common.utils.BigDecimalUtils;
import com.huobi.mercury.support.common.utils.DateTimeUtils;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;
import org.slf4j.helpers.MessageFormatter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;

/**
 * Created on 2022/6/7.
 *
 * @author cy
 */
@Slf4j
@Component
public class MessageJob {

    @Autowired
    private UserProjectService userProjectService;
    @Resource
    private InvestOverviewManager investOverviewManager;
    @Resource
    private BaseCommonManager baseCommonManager;
    @Resource
    private InvestDetailAssertManager investDetailAssertManager;
    @Resource
    private ThreadPoolExecutor messageThreadPool;

    @XxlJob("MessageJob")
    public void messageJob() {
        try {
            Map<String, String> mdc = MDC.getCopyOfContextMap();
            messageThreadPool.submit(() -> {
                if (mdc != null) {
                    MDC.setContextMap(mdc);
                }
                send1();
            });
        } catch (Exception e) {
            log.warn("send1 fail", e);
        }
        try {
            send2();
        } catch (Exception e) {
            log.warn("send2 fail", e);
        }
        try {
            send3();
        } catch (Exception e) {
            log.warn("send3 fail", e);
        }
    }

    private void send1() {
        List<UserLedgerListResp> onChainUserAddrList = baseCommonManager.userAddrList("on_chain");

        InvestOverviewAlarm investOverviewAlarm = new InvestOverviewAlarm();

        // 全部ledger资产总览
        InvestOverviewLedgerAssetInfoResp allInvestOverviewLedgerAssetInfo = investOverviewManager.investOverviewLedgerAssetInfo(null);
        investOverviewAlarm.setTotalAsset(allInvestOverviewLedgerAssetInfo.getTotalAsset());
        investOverviewAlarm.setInvestedAssets(allInvestOverviewLedgerAssetInfo.getInvestedAssets());
        investOverviewAlarm.setNonInvestedAssets(allInvestOverviewLedgerAssetInfo.getNonInvestedAssets());

        List<InvestOverviewAlarm.UserAddrInvestOverview> userAddrInvestOverviewList = new ArrayList<>();
        for (UserLedgerListResp userLedgerListResp : onChainUserAddrList) {
            String userAddr = userLedgerListResp.getAddress();

            InvestOverviewLedgerAssetInfoResp investOverviewLedgerAssetInfo = investOverviewManager.investOverviewLedgerAssetInfo(userAddr);
            // 总资产大于0发送
            if (BigDecimal.ZERO.compareTo(investOverviewLedgerAssetInfo.getTotalAsset()) < 0) {

                InvestOverviewAlarm.UserAddrInvestOverview userAddrInvestOverview = new InvestOverviewAlarm.UserAddrInvestOverview();
                userAddrInvestOverview.setUserAddress(userAddr);
                userAddrInvestOverview.setAcctName(userLedgerListResp.getLedgerCode());
                userAddrInvestOverview.setTotalAsset(investOverviewLedgerAssetInfo.getTotalAsset());
                userAddrInvestOverview.setInvestedAssets(investOverviewLedgerAssetInfo.getInvestedAssets());
                userAddrInvestOverview.setNonInvestedAssets(investOverviewLedgerAssetInfo.getNonInvestedAssets());

                // 计算比例
                userAddrInvestOverview.setInvestRate(BigDecimalUtils.getFloor(BigDecimalUtils.getDivideValue(userAddrInvestOverview.getTotalAsset(), investOverviewAlarm.getTotalAsset(), 8).multiply(new BigDecimal("100"))));

                userAddrInvestOverviewList.add(userAddrInvestOverview);
            }
        }
        investOverviewAlarm.setUserAddrInvestOverviewList(userAddrInvestOverviewList);

        Map<String, Object> messageParams = new HashMap<>();
        messageParams.put("params", investOverviewAlarm);
        messageParams.put("time", DateTimeUtils.timestampToDateTimeSecondString(Instant.now().toEpochMilli()));
        String msg = TextFormatUtil.formatWithFtl("template/message-wallet-balance.ftl", messageParams);
        if (StringUtils.isNotBlank(msg)) {
            DingDingSender.sendTextMessage("bot05", msg);
        }
    }

    private void send2() {
        List<UserLedgerListResp> onChainUserAddrList = baseCommonManager.userAddrList("on_chain");
        List<String> chainList = investDetailAssertManager.chainList(null);

        // 告警数据列表
        List<WalletBalanceAlaram> alaramList = new ArrayList<>();

        for (UserLedgerListResp userLedgerListResp : onChainUserAddrList) {
            String userAddr = userLedgerListResp.getAddress();

            WalletBalanceAlaram walletBalanceAlaram = new WalletBalanceAlaram();
            walletBalanceAlaram.setUserAddress(userAddr);
            walletBalanceAlaram.setAcctName(userLedgerListResp.getLedgerCode());

            // 查询钱包总资产
            InvestOverviewLedgerAssetInfoResp investOverviewLedgerAssetInfo = investOverviewManager.investOverviewLedgerAssetInfo(userAddr);
            // 总资产不为0的继续处理
            if (BigDecimal.ZERO.compareTo(investOverviewLedgerAssetInfo.getTotalAsset()) < 0) {
                // 钱包总资产
                walletBalanceAlaram.setTotalAsset(investOverviewLedgerAssetInfo.getTotalAsset());
                // 钱包余额
                walletBalanceAlaram.setBalance(investOverviewLedgerAssetInfo.getNonInvestedAssets());
                // 已投出资产
                walletBalanceAlaram.setInvestedAssets(investOverviewLedgerAssetInfo.getInvestedAssets());
                alaramList.add(walletBalanceAlaram);

                // 链数据
                List<WalletBalanceAlaram.WalletBalanceChainAlarmInfo> chainAlarmInfoList = new ArrayList<>();
                for (String chain : chainList) {
                    List<InvestDetailMainChainAssetListResp> mainChainAssetList = investDetailAssertManager.queryMainChainAssetList(userAddr, chain);
                    if (!CollectionUtils.isEmpty(mainChainAssetList)) {
                        // 链总资产不为0继续处理
                        if (BigDecimal.ZERO.compareTo(mainChainAssetList.get(0).getAssetAmount()) < 0) {
                            WalletBalanceAlaram.WalletBalanceChainAlarmInfo chainAlarmInfo = new WalletBalanceAlaram.WalletBalanceChainAlarmInfo();
                            // 所属链
                            chainAlarmInfo.setChain(chain);
                            // 总资产
                            chainAlarmInfo.setTotalAsset(mainChainAssetList.get(0).getAssetAmount());
                            // 主链余额
                            chainAlarmInfo.setMainChainBalance(mainChainAssetList.get(0).getUserBalance());
                            // 已投出资产
                            chainAlarmInfo.setInvestedAssets(mainChainAssetList.get(0).getInvestedAssets());

                            // token余额信息
                            List<WalletBalanceAlaram.TokenBalanceInfo> tokenBalanceInfoList = new ArrayList<>();
                            UserBalanceListResp userBalanceList = investDetailAssertManager.queryUserBalanceList(userAddr, chain);
                            for (UserBalanceListResp.UserBalanceItem userBalanceItem : userBalanceList.getUserBalanceList()) {
                                WalletBalanceAlaram.TokenBalanceInfo tokenBalanceInfo = new WalletBalanceAlaram.TokenBalanceInfo();

                                tokenBalanceInfo.setSymbol(userBalanceItem.getTokenSymbol());
                                tokenBalanceInfo.setAmount(userBalanceItem.getUserInitialAssetPart().add(userBalanceItem.getUserBorrowedAssetPart()).add(userBalanceItem.getUserRewardedAssetPart()));
                                tokenBalanceInfo.setValue(userBalanceItem.getTotalValueInUSD());

                                tokenBalanceInfoList.add(tokenBalanceInfo);
                            }
                            chainAlarmInfo.setTokenInfoList(tokenBalanceInfoList);

                            // 添加链数据
                            chainAlarmInfoList.add(chainAlarmInfo);
                        }
                    }
                }
                walletBalanceAlaram.setChainInfoList(chainAlarmInfoList);
            }
        }

        // 拆分两组
        for (int i = 0; i < alaramList.size(); i++) {
            WalletBalanceAlaram alaram = alaramList.get(i);

            Map<String, Object> messageParams = new HashMap<>();
            messageParams.put("alaram", alaram);
            messageParams.put("time", DateTimeUtils.timestampToDateTimeSecondString(Instant.now().toEpochMilli()));
            String msg = TextFormatUtil.formatWithFtl("template/message-wallet-balance.ftl", messageParams);
            if (StringUtils.isNotBlank(msg)) {
                // 前20个使用bot05
                if (i < 20) {
                    DingDingSender.sendTextMessage("bot05", msg);
                } else {
                    DingDingSender.sendTextMessage("bot06", msg);
                }
            }
        }
    }

    private void send3() {
        sendTotal(sendSingle(), sendLp(), sendLend());
    }

    public static final BigDecimal THOUSAND = BigDecimal.valueOf(1000);

    private List<UserProjectFarmingResp<UserProjectFarmingResp.Single>> sendSingle() {
        List<UserProjectFarmingResp<UserProjectFarmingResp.Single>> single = userProjectService.single(UserProjectSnapshotRequest.builder().build());

        single = single.stream().filter(item -> {
            return item.getTotalSupply().compareTo(THOUSAND) > 0 || item.getPendingReward().compareTo(THOUSAND) > 0;
        }).collect(Collectors.toList());

        single.forEach(item -> {
            item.setPools(
                    item.getPools().stream().filter(
                            p -> {
                                if (null != p.getSupplyAmountValue()) {
                                    if (THOUSAND.compareTo(p.getSupplyAmountValue()) < 0) {
                                        return true;
                                    }
                                }
                                if (null != p.getPendingRewards()) {
                                    BigDecimal sum = BigDecimalUtils.sum(p.getPendingRewards().stream().map(TokenInfo::getValue).collect(Collectors.toList()));
                                    if (THOUSAND.compareTo(sum) < 0) {
                                        return true;
                                    }
                                }
                                return false;
                            }
                    ).collect(Collectors.toList())
            );

            String msg = TextFormatUtil.formatWithFtl("template/message-single.ftl", item);
            if (StringUtils.isNotBlank(msg)) {
                System.out.println(msg);
                DingDingSender.sendTextMessage("bot01", msg);
            }
        });
        return single;
    }

    private List<UserProjectFarmingResp<UserProjectFarmingResp.Lp>> sendLp() {
        List<UserProjectFarmingResp<UserProjectFarmingResp.Lp>> lp = userProjectService.lp(UserProjectSnapshotRequest.builder().build());

        lp = lp.stream().filter(item -> {
            return item.getTotalSupply().compareTo(THOUSAND) > 0 || item.getPendingReward().compareTo(THOUSAND) > 0;
        }).collect(Collectors.toList());

        lp.forEach(item -> {
            item.setPools(
              item.getPools().stream().filter(
                      p -> {
                          if (null != p.getSupplyTokens()) {
                              BigDecimal sum = BigDecimalUtils.sum(p.getSupplyTokens().stream().map(TokenInfo::getValue).collect(Collectors.toList()));
                              if (THOUSAND.compareTo(sum) < 0) {
                                  return true;
                              }
                          }
                          if (null != p.getPendingRewards()) {
                              BigDecimal sum = BigDecimalUtils.sum(p.getPendingRewards().stream().map(TokenInfo::getValue).collect(Collectors.toList()));
                              if (THOUSAND.compareTo(sum) < 0) {
                                  return true;
                              }
                          }
                          return false;
                      }
              ).collect(Collectors.toList())
            );
            String msg = TextFormatUtil.formatWithFtl("template/message-lp.ftl", item);
            if (StringUtils.isNotBlank(msg)) {
                System.out.println(msg);
                DingDingSender.sendTextMessage("bot02", msg);
            }
        });
        return lp;
    }

    private List<ProjectLendingListResp> sendLend() {
        List<ProjectLendingListResp> listResps = userProjectService.lending(new UserProjectSnapshotRequest());
        if (CollectionUtils.isEmpty(listResps)) {
            return new ArrayList<>();
        }
        // 投资资产/存借余额/待领取收益 都在1000刀以下的数据进行过滤
        List<ProjectLendingListResp> filters = listResps
                .stream()
                .filter(projectLendingListResp ->
                        new BigDecimal(1000).compareTo(projectLendingListResp.getTotalLend()) < 0
                                || new BigDecimal(1000).compareTo(projectLendingListResp.getTotalBorrow()) < 0
                                || new BigDecimal(1000).compareTo(projectLendingListResp.getPendingReward()) < 0)
                .collect(Collectors.toList());

        // 每个项目 content
        filters
                .stream()
                .forEach(projectLendingListResp -> {
                    ProjectLendingListResp resp = reBuildResp(projectLendingListResp);
                    // 每个项目汇总
                    String projectTotalContent = TextFormatUtil.formatWithFtl("template/message-lending.ftl", resp);
                    DingDingSender.sendTextMessage("bot03", projectTotalContent);
                });
        return listResps;
    }

    /**
     * 过滤借贷数据
     *
     * @param projectLendingListResp
     * @return
     */
    private ProjectLendingListResp reBuildResp(ProjectLendingListResp projectLendingListResp) {

        ProjectLendingListResp resp = BeanCopyUtils.copyProperties(projectLendingListResp, ProjectLendingListResp::new);

        // 过滤存款小于1000的
        resp.setLends(
                projectLendingListResp.getLends()
                        .stream()
                        .filter(lend -> new BigDecimal(1000).compareTo(lend.getAsset()) < 0)
                        .collect(Collectors.toList())
        );
        // 过滤借款小于1000的
        resp.setBorrows(
                projectLendingListResp.getBorrows()
                        .stream()
                        .filter(borrow -> new BigDecimal(1000).compareTo(borrow.getAsset()) < 0)
                        .collect(Collectors.toList())
        );
        // 过滤待领取收益小于0的
        resp.setPendingRewards(
                projectLendingListResp.getPendingRewards()
                        .stream()
                        .filter(pendingReward -> BigDecimal.ZERO.compareTo(pendingReward.getRewardValue()) < 0)
                        .collect(Collectors.toList())
        );
        return resp;
    }

    private void sendTotal(
            List<UserProjectFarmingResp<UserProjectFarmingResp.Single>> single,
            List<UserProjectFarmingResp<UserProjectFarmingResp.Lp>> lp,
            List<ProjectLendingListResp> lending
    ) {
        InvestOverviewLedgerAssetInfoResp resp = investOverviewManager.investOverviewLedgerAssetInfo("");
        // 投出总金额
        BigDecimal investedAssets = resp.getInvestedAssets();
        // 总待领取收益
        BigDecimal pendingRewardAmount = resp.getPendingRewardAmount();
        Map<String, Object> map = buildSummary(single, lp, lending);


        String msg = MessageFormatter.arrayFormat(MessageTemplate.TEMPLATE_SUMMARY, List.of(DateUtil.format(new Date(), "yyyy-MM-dd HH:00"), "$" + DecimalFormat.getInstance().format(investedAssets.setScale(2, RoundingMode.HALF_UP).doubleValue()), "$" + DecimalFormat.getInstance().format(pendingRewardAmount.setScale(2, RoundingMode.HALF_UP).doubleValue()), map.get("投资链数量"), map.get("投资钱包数量"), map.get("投资项目数量")).toArray()).getMessage();
        System.out.println(msg);
        DingDingSender.sendTextMessage("bot04", msg);
    }

    private Map<String, Object> buildSummary(List<UserProjectFarmingResp<UserProjectFarmingResp.Single>> single, List<UserProjectFarmingResp<UserProjectFarmingResp.Lp>> lp, List<ProjectLendingListResp> lending) {
        Set<String> chainSet1 = single.stream().map(item -> item.getChainCode()).collect(Collectors.toSet());
        Set<String> chainSet2 = lp.stream().map(item -> item.getChainCode()).collect(Collectors.toSet());
        Set<String> chainSet3 = lending.stream().map(item -> item.getChain()).collect(Collectors.toSet());
        chainSet1.addAll(chainSet2);
        chainSet1.addAll(chainSet3);

        Set<String> addressSet = new HashSet<>();
        for (UserProjectFarmingResp<UserProjectFarmingResp.Single> singleUserProjectFarmingResp : single) {
            for (UserProjectFarmingResp.Single pool : singleUserProjectFarmingResp.getPools()) {
                addressSet.add(pool.getUserAddr().toLowerCase());
            }
        }
        for (UserProjectFarmingResp<UserProjectFarmingResp.Lp> lpUserProjectFarmingResp : lp) {
            for (UserProjectFarmingResp.Lp pool : lpUserProjectFarmingResp.getPools()) {
                addressSet.add(pool.getUserAddr().toLowerCase());
            }
        }
        for (ProjectLendingListResp projectLendingListResp : lending) {
            for (UserProjectLendingListResp.Lend lend : projectLendingListResp.getLends()) {
                addressSet.add(lend.getUserAddr().toLowerCase());
            }
        }

        Set<String> projectSet1 = single.stream().map(item -> item.getProjectCode()).collect(Collectors.toSet());
        Set<String> projectSet2 = lp.stream().map(item -> item.getProjectCode()).collect(Collectors.toSet());
        Set<String> projectSet3 = lending.stream().map(item -> item.getProjectCode()).collect(Collectors.toSet());
        projectSet1.addAll(projectSet2);
        projectSet1.addAll(projectSet3);

        return ImmutableMap.of("投资链数量", chainSet1.size(), "投资钱包数量", addressSet.size(), "投资项目数量", projectSet1.size());
    }
}
