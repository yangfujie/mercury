package com.huobi.mercury.bas.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.huobi.mercury.bas.common.MessageTemplate;
import com.huobi.mercury.bas.config.AutoClaimSwapProperties;
import com.huobi.mercury.bas.controller.response.InvestDetailMainChainAssetListResp;
import com.huobi.mercury.bas.controller.response.InvestOverviewLedgerAssetInfoResp;
import com.huobi.mercury.bas.controller.response.UserBalanceListResp;
import com.huobi.mercury.bas.controller.response.UserLedgerListResp;
import com.huobi.mercury.bas.controller.response.common.TokenInfo;
import com.huobi.mercury.bas.dto.alarm.WalletBalanceAlaram;
import com.huobi.mercury.bas.job.MessageJob;
import com.huobi.mercury.bas.job.TxnRecordJob;
import com.huobi.mercury.bas.manager.BaseCommonManager;
import com.huobi.mercury.bas.manager.InvestDetailAssertManager;
import com.huobi.mercury.bas.manager.InvestOverviewManager;
import com.huobi.mercury.bas.manager.Web3Manager;
import com.huobi.mercury.bas.manager.contract.ContractFactory;
import com.huobi.mercury.bas.manager.contract.Erc20;
import com.huobi.mercury.bas.persistence.dao.ProjectClaimBatchDAO;
import com.huobi.mercury.bas.persistence.entity.ProjectClaimBatchEntity;
import com.huobi.mercury.bas.service.TxnService;
import com.huobi.mercury.bas.utils.TextFormatUtil;
import com.huobi.mercury.dataware.remote.SnapshotLendingProjectRemoteService;
import com.huobi.mercury.dataware.remote.UserProjectRemoteService;
import com.huobi.mercury.dataware.vo.UserProjectLendingHealthRequest;
import com.huobi.mercury.message.DingDingSender;
import com.huobi.mercury.support.common.result.ApiResult;
import com.huobi.mercury.support.common.utils.BigDecimalUtils;
import com.huobi.mercury.support.common.utils.DateTimeUtils;
import com.huobi.mercury.support.web3.MultiWe3jHolder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.web3j.protocol.core.methods.request.Transaction;
import org.web3j.protocol.core.methods.response.EthGetTransactionReceipt;
import org.web3j.protocol.core.methods.response.TransactionReceipt;

import javax.annotation.Resource;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * Created on 2022/3/16.
 *
 * @author cy
 */
@Slf4j
@RestController
@RequestMapping("/test")
public class TestController {

	@Autowired
	private UserProjectRemoteService            userProjectRemoteService;
	@Autowired
	private SnapshotLendingProjectRemoteService snapshotLendingProjectRemoteService;

	@RequestMapping("testReadTemplate")
	public ApiResult<Object> testReadTemplate() {
		String s = TextFormatUtil.readTemplateFile("template/message-single.ftl");
		log.info("readTemplateFile: {}", s);
		return ApiResult.success(s);
	}

	@Autowired
	private MessageJob messageJob;
	@RequestMapping("testJob")
	public ApiResult<Object> testJOb() {
		messageJob.messageJob();
		return ApiResult.success();
	}


	@RequestMapping("test1")
	public ApiResult<Object> test1() {
		return ApiResult.success(
				userProjectRemoteService.stakePrincipalAndInterest(
						"0x87fe3555E04fe1E34C28CF50b76A4dA0276929ca",
						"avax_platypus"
				)
		);
	}

	@RequestMapping("test2")
	public ApiResult<Object> test2() {
		return ApiResult.success(
				userProjectRemoteService.tokenToRepay(
						"0x87fe3555E04fe1E34C28CF50b76A4dA0276929ca",
						"avax_benqi",
						"AVAX"
				)
		);
	}

	@RequestMapping("test3")
	public ApiResult<Object> test3(UserProjectLendingHealthRequest request) {
		return ApiResult.success(
				userProjectRemoteService.health(request)
		);
	}

	@RequestMapping("test4")
	public ApiResult<Object> test4() {
		return ApiResult.success(
				snapshotLendingProjectRemoteService.liquidation("12312")
		);
	}

	@Autowired
	private Web3Manager web3Manager;

	@RequestMapping("gasPrice")
	public ApiResult<Object> gasPrice(String chain) {
		return ApiResult.success(
				web3Manager.gasPrice(chain)
		);
	}

	@RequestMapping("getBalance")
	public ApiResult<Object> getBalance(String chain, String address) {
		return ApiResult.success(
				new BigDecimal(web3Manager.getBalance(chain, address)).divide(BigDecimal.TEN.pow(18), 18, RoundingMode.HALF_UP).stripTrailingZeros()
		);
	}

	@RequestMapping("estimateGas")
	public ApiResult<Object> estimateGas(String chain, @RequestBody Txn txn) {

		return ApiResult.success(web3Manager.estimateGas(chain, new Transaction(
				txn.getFrom(),
				txn.getNonce(),
				txn.getGasPrice(),
				txn.getGas(),
				txn.getTo(),
				txn.getValue(),
				txn.getData()
		)));
	}

	@Data
	public static class Txn {
		private String     from;
		private String     to;
		private BigInteger gas;
		private BigInteger gasPrice;
		private BigInteger value;
		private String     data;
		private BigInteger nonce; // nonce field is not present on eth_call/eth_estimateGas
		private BigInteger gasPremium;
		private BigInteger feeCap;

	}

	@Autowired
	private TxnService txnService;

	@RequestMapping("approve")
	public ApiResult<Object> approve() {
		txnService.approve("heco",
				"0x3a56BEe1B6fb09A01da296790Be7e9fD10bE3D9F",
				"0x25d2e80cb6b86881fd7e07dd263fb79f4abe033c",
				"0xed7d5f38c79115ca12fe6c0041abb22f0a06c300",
				BigInteger.valueOf(500007));
		return ApiResult.success();
	}

	@RequestMapping("event")
	public ApiResult<Object> event() throws IOException {
		EthGetTransactionReceipt transactionReceipt =
				MultiWe3jHolder.fromName("heco").ethGetTransactionReceipt("0x18fc246bce09bdca975f0ab6ddc7a351a84c5716c1d527ab1c57c00caf144658").send();
		TransactionReceipt receipt = transactionReceipt.getTransactionReceipt().get();
		System.out.println(receipt.getLogs());

		Erc20 erc20 = ContractFactory.of("heco").build(Erc20.class, null, null);
		System.out.println(JSONObject.toJSONString(erc20.getTransferEvents(receipt)));
		;
		return ApiResult.success();
	}

	@RequestMapping("hash")
	public ApiResult<Object> hash() throws IOException {
		TxnService.ReceiptWrapper wrapper = txnService.wrapperReceipt("heco", "0xa725c061d6c8c33975135b1a95bcd6aebff7fc6ad762e8dae10068414fc5dbd9");
		System.out.println(wrapper.getReceivedTokenAmount("0x25d2e80cb6b86881fd7e07dd263fb79f4abe033c"));
		return ApiResult.success();
	}

	@Resource
	private AutoClaimSwapProperties autoClaimSwapProperties;
	@Autowired
	private ThreadPoolExecutor      autoClaimThreadPool;

	@RequestMapping("autoRefresh")
	public ApiResult<Object> autoRefresh() {
		autoClaimThreadPool.execute(() -> {
			for (int i = 0; i < 1000; i++) {
				log.info(JSON.toJSONString(autoClaimSwapProperties));
				try {
					Thread.sleep(1000);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}
		});

		return ApiResult.success(autoClaimSwapProperties);
	}

	@RequestMapping("web3j")
	public ApiResult<Object> web3j() throws IOException {
		ContractFactory.of("heco");
		ContractFactory.of("avax");
		System.out.println();
		return ApiResult.success();
	}

	@Resource
	private TxnRecordJob txnRecordJob;

	@RequestMapping("txnTimeoutEnrich")
	public ApiResult<Object> txnTimeoutEnrich() throws IOException {
		txnRecordJob.txnTimeoutEnrich();
		return ApiResult.success();
	}

	@Resource
	private ProjectClaimBatchDAO projectClaimBatchDAO;

	@RequestMapping("testDecimal")
	public ApiResult<Object> testDecimal() {
		projectClaimBatchDAO.updateByPrimaryKeySelective(
				ProjectClaimBatchEntity.builder()
						.id(2227L)
						.rewardInfo(
								List.of(
										TokenInfo.builder()
												.price(new BigDecimal("0.081674"))
												.value(new BigDecimal("0.00004413902531286268"))
												.amount(new BigDecimal("123.88282834313952612312312321312"))
												.symbol("MMF")
												.address("MM0x97749c9b61f878a880dfe312d2594ae07aed7656F")
												.decimals(18)
												.build()
								)
						)
						.build()
		);

		return ApiResult.success();
	}

	@Resource
	private InvestDetailAssertManager investDetailAssertManager;
	@Resource
	private InvestOverviewManager     investOverviewManager;
	@Resource
	private BaseCommonManager         baseCommonManager;

	@RequestMapping("testInvestOverviewAlarm")
	public ApiResult<Object> testInvestOverviewAlarm() {
		List<UserLedgerListResp> onChainUserAddrList = baseCommonManager.userAddrList("on_chain");

		InvestOverviewAlarm investOverviewAlarm = new InvestOverviewAlarm();

		// 全部ledger资产总览
		InvestOverviewLedgerAssetInfoResp allInvestOverviewLedgerAssetInfo = investOverviewManager.investOverviewLedgerAssetInfo(null);
		investOverviewAlarm.setTotalAsset(allInvestOverviewLedgerAssetInfo.getTotalAsset());
		investOverviewAlarm.setInvestedAssets(allInvestOverviewLedgerAssetInfo.getInvestedAssets());
		investOverviewAlarm.setNonInvestedAssets(allInvestOverviewLedgerAssetInfo.getNonInvestedAssets());

		List<UserAddrInvestOverview> userAddrInvestOverviewList = new ArrayList<>();
		for (UserLedgerListResp userLedgerListResp : onChainUserAddrList) {
			String userAddr = userLedgerListResp.getAddress();

			InvestOverviewLedgerAssetInfoResp investOverviewLedgerAssetInfo = investOverviewManager.investOverviewLedgerAssetInfo(userAddr);
			// 总资产大于0发送
			if (BigDecimal.ZERO.compareTo(investOverviewLedgerAssetInfo.getTotalAsset()) < 0) {

				UserAddrInvestOverview userAddrInvestOverview = new UserAddrInvestOverview();
				userAddrInvestOverview.setUserAddress(userAddr);
				userAddrInvestOverview.setAcctName(userLedgerListResp.getLedgerCode());
				userAddrInvestOverview.setTotalAsset(investOverviewLedgerAssetInfo.getTotalAsset());
				userAddrInvestOverview.setInvestedAssets(investOverviewLedgerAssetInfo.getInvestedAssets());
				userAddrInvestOverview.setNonInvestedAssets(investOverviewLedgerAssetInfo.getNonInvestedAssets());

				// 计算比例
				userAddrInvestOverview.setInvestRate(
						BigDecimalUtils.getFloor(
								BigDecimalUtils.getDivideValue(userAddrInvestOverview.getTotalAsset(), investOverviewAlarm.getTotalAsset(), 8)
										.multiply(new BigDecimal("100"))
						)
				);

				userAddrInvestOverviewList.add(userAddrInvestOverview);
			}
		}
		investOverviewAlarm.setUserAddrInvestOverviewList(userAddrInvestOverviewList);

		Map<String, Object> messageParams = new HashMap<>();
		messageParams.put("params", investOverviewAlarm);
		messageParams.put("time", DateTimeUtils.timestampToDateTimeSecondString(Instant.now().toEpochMilli()));
//		String msg = TextFormatUtil.format(MessageTemplate.TEMPLATE_INVEST_OVERVIEW, messageParams);
		/*if (StringUtils.isNotBlank(msg)) {
			DingDingSender.sendTextMessage("bot05", msg);
		}*/
		System.out.println("#################################");
//		System.out.println(msg);
		System.out.println("#################################");

		return ApiResult.success(investOverviewAlarm);
	}

	@Data
	public static class InvestOverviewAlarm {
		/**
		 * 总资产
		 */
		private BigDecimal                   totalAsset;
		/**
		 * 已投出资产
		 */
		private BigDecimal                   investedAssets;
		/**
		 * 未投出资产
		 */
		private BigDecimal                   nonInvestedAssets;
		/**
		 * 用户投资概览信息
		 */
		private List<UserAddrInvestOverview> userAddrInvestOverviewList;
	}

	@Data
	public static class UserAddrInvestOverview {
		// 钱包地址
		private String     userAddress;
		// 账户名称
		private String     acctName;
		// 总资产
		private BigDecimal totalAsset;
		// 已投出资产
		private BigDecimal investedAssets;
		// 未投出资产
		private BigDecimal nonInvestedAssets;
		// 投资占比
		private BigDecimal investRate;
	}

	@RequestMapping("testWalletBalanceAlarm")
	public ApiResult<Object> testWalletBalanceAlarm() {
		List<UserLedgerListResp> onChainUserAddrList = baseCommonManager.userAddrList("on_chain");
		List<String>             chainList           = investDetailAssertManager.chainList(null);

		/*
		List<UserLedgerListResp> onChainUserAddrList = new ArrayList<>();
		UserLedgerListResp       resp1               = new UserLedgerListResp();
		resp1.setAddress("0x74938228ae77e5fcc3504ad46fac4a965d210761");
		resp1.setRemark("TEST");
		onChainUserAddrList.add(resp1);
		List<String> chainList = investDetailAssertManager.chainList("bsc");*/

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
				List<WalletBalanceChainAlarmInfo> chainAlarmInfoList = new ArrayList<>();
				for (String chain : chainList) {
					List<InvestDetailMainChainAssetListResp> mainChainAssetList = investDetailAssertManager.queryMainChainAssetList(userAddr, chain);
					if (!CollectionUtils.isEmpty(mainChainAssetList)) {
						// 链总资产不为0继续处理
						if (BigDecimal.ZERO.compareTo(mainChainAssetList.get(0).getAssetAmount()) < 0) {
							WalletBalanceChainAlarmInfo chainAlarmInfo = new WalletBalanceChainAlarmInfo();
							// 所属链
							chainAlarmInfo.setChain(chain);
							// 总资产
							chainAlarmInfo.setTotalAsset(mainChainAssetList.get(0).getAssetAmount());
							// 主链余额
							chainAlarmInfo.setMainChainBalance(mainChainAssetList.get(0).getUserBalance());
							// 已投出资产
							chainAlarmInfo.setInvestedAssets(mainChainAssetList.get(0).getInvestedAssets());

							// token余额信息
							List<TokenBalanceInfo> tokenBalanceInfoList = new ArrayList<>();
							UserBalanceListResp    userBalanceList      = investDetailAssertManager.queryUserBalanceList(userAddr, chain);
							for (UserBalanceListResp.UserBalanceItem userBalanceItem : userBalanceList.getUserBalanceList()) {
								TokenBalanceInfo tokenBalanceInfo = new TokenBalanceInfo();

								tokenBalanceInfo.setSymbol(userBalanceItem.getTokenSymbol());
								tokenBalanceInfo.setAmount(userBalanceItem.getUserInitialAssetPart()
										.add(userBalanceItem.getUserBorrowedAssetPart())
										.add(userBalanceItem.getUserRewardedAssetPart()));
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
//			String msg = TextFormatUtil.format(MessageTemplate.TEMPLATE_WALLET_BALANCE, messageParams);
//			System.out.println("#################################");
//			System.out.println(msg);
//			System.out.println("#################################");
			/*if (StringUtils.isNotBlank(msg)) {
				// 前5个使用bot05
				if (i < 5) {
					DingDingSender.sendTextMessage("bot05", msg);
				} else {
					DingDingSender.sendTextMessage("bot04", msg);
				}
			}*/
		}

		return ApiResult.success(alaramList);
	}

	@Data
	public static class WalletBalanceAlaram {
		// 钱包地址
		private String                            userAddress;
		// 账户名称
		private String                            acctName;
		// 钱包总资产
		private BigDecimal                        totalAsset;
		// 钱包余额
		private BigDecimal                        balance;
		// 已投出资产
		private BigDecimal                        investedAssets;
		// 链数据
		private List<WalletBalanceChainAlarmInfo> chainInfoList;

	}

	@Data
	public static class WalletBalanceChainAlarmInfo {
		// 所属链
		private String                 chain;
		// 总资产
		private BigDecimal             totalAsset;
		// 主链余额
		private BigDecimal             mainChainBalance;
		// 已投出资产
		private BigDecimal             investedAssets;
		// token余额信息
		private List<TokenBalanceInfo> tokenInfoList;
	}

	@Data
	public static class TokenBalanceInfo {
		// 币种
		private String     symbol;
		// 数量
		private BigDecimal amount;
		// 价值
		private BigDecimal value;
	}
}

