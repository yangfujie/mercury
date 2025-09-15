package com.huobi.mercury.bas.manager;

import com.huobi.mercury.account.enums.BooleanIntegerEnum;
import com.huobi.mercury.account.vo.AccountResVO;
import com.huobi.mercury.account.vo.AllAccountListReqVO;
import com.huobi.mercury.bas.controller.response.MainChainListResp;
import com.huobi.mercury.bas.controller.response.ProjectListResp;
import com.huobi.mercury.bas.controller.response.UserLedgerListResp;
import com.huobi.mercury.bas.controller.response.common.TokenInfo;
import com.huobi.mercury.bas.persistence.entity.DictTokenEntity;
import com.huobi.mercury.bas.persistence.model.DictProjectModel;
import com.huobi.mercury.bas.service.DictCommonService;
import com.huobi.mercury.dataware.enums.ExchangeEnum;
import com.huobi.mercury.dataware.enums.ExchangeTypeEnum;
import com.huobi.mercury.support.common.result.ApiResult;
import com.huobi.mercury.support.common.result.CommonResultCode;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author zhangnailong
 * @Date 2022/3/1 10:24 上午
 * @Version 1.0
 */

@Component
public class BaseCommonManager extends AbstractManager {

	@Resource
	private DictCommonService dictCommonService;

	/**
	 * 账本列表
	 *
	 * @return
	 */
	public List<UserLedgerListResp> userAddrList(String chainType) {
		List<AccountResVO> accountList = new ArrayList<>();
		if ("all".equalsIgnoreCase(chainType) || "on_chain".equalsIgnoreCase(chainType)) {
			accountList.addAll(super.accountProxyService.userAccountList(ExchangeTypeEnum.ON_CHAIN));
		}
		if ("all".equalsIgnoreCase(chainType) || "off_chain".equalsIgnoreCase(chainType)) {
			accountList.addAll(super.accountProxyService.userAccountList(ExchangeTypeEnum.OFF_CHAIN));
		}

		List<UserLedgerListResp> userAddrList = new ArrayList<>();
		for (AccountResVO accountResVO : accountList) {
			UserLedgerListResp userLedgerResp = new UserLedgerListResp();
			userLedgerResp.setAddress(accountResVO.getAddress());
			userLedgerResp.setLedgerCode(accountResVO.getLedgerCode());
			userLedgerResp.setChainType(accountResVO.getExchangeType());
			userLedgerResp.setChainCodeList(accountResVO.getExchangeCode());
			userLedgerResp.setRemark(accountResVO.getRemark());
			userAddrList.add(userLedgerResp);
		}
		return userAddrList;
	}

	/**
	 * 获取项目列表
	 *
	 * @param chain
	 * @return
	 */
	public List<ProjectListResp> getProjectList(String chain) {
		List<DictProjectModel> projectList         = dictCommonService.getProjectList(chain);
		List<ProjectListResp>  projectListRespList = new ArrayList<ProjectListResp>();
		if (!CollectionUtils.isEmpty(projectList)) {
			for (DictProjectModel projectModel : projectList) {
				ProjectListResp resp = new ProjectListResp();
				resp.setChain(projectModel.getChain());
				resp.setProjectCode(projectModel.getProjectCode());
				resp.setProjectName(projectModel.getProjectName());
				projectListRespList.add(resp);
			}
		}
		return projectListRespList;
	}

	/**
	 * 获取项目code和项目名称映射
	 *
	 * @param chain
	 * @return
	 */
	public Map<String, String> projectNameMapper(String chain) {
		return getProjectList(null)
				.stream().collect(Collectors.toMap(ProjectListResp::getProjectCode, ProjectListResp::getProjectName));
	}

	/**
	 * 获取主链列表信息
	 *
	 * @return
	 */
	public List<MainChainListResp> mainChainList() {
		return Arrays.stream(ExchangeEnum.values())
				.filter(exchangeEnum -> exchangeEnum.getType().equals(ExchangeTypeEnum.ON_CHAIN))
				.map(exchange -> {
					MainChainListResp resp = new MainChainListResp();
					resp.setCode(exchange.getCode());
					resp.setName(exchange.getName());
					return resp;
				})
				.collect(Collectors.toList());
	}

	/**
	 * 查询Chain-Token列表
	 *
	 * @param chainType
	 * @return
	 */
	public Map<String, List<TokenInfo>> chainTokenList(String chainType) {
		// 查询token列表
		List<DictTokenEntity> entityList = dictCommonService.selectTokenList(chainType);

		Map<String, List<TokenInfo>> resultMap = new HashMap<>();
		entityList.forEach(entity -> {
			List<TokenInfo> tokenList = resultMap.computeIfAbsent(entity.getChain(), key -> new ArrayList<>());

			TokenInfo tokenInfo = new TokenInfo();
			tokenInfo.setSymbol(entity.getSymbol());
			tokenInfo.setAddress(entity.getAddress());
			tokenList.add(tokenInfo);
		});

		return resultMap;
	}
}
