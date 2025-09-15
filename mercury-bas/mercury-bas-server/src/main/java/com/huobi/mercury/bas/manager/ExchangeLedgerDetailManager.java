package com.huobi.mercury.bas.manager;

import com.github.pagehelper.PageInfo;
import com.huobi.mercury.account.vo.AccountResVO;
import com.huobi.mercury.bas.controller.response.HedgeQuantitativeSpotListResp;
import com.huobi.mercury.bas.dto.qry.PageQryResult;
import com.huobi.mercury.bas.dto.qry.UserTradeSpotDetailQry;
import com.huobi.mercury.bas.persistence.entity.UserTradeSpotEntity;
import com.huobi.mercury.bas.service.UserTradeDetailService;
import com.huobi.mercury.dataware.enums.ExchangeTypeEnum;
import com.huobi.mercury.support.common.utils.BigDecimalUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author xueqi
 * @date 2022/3/18
 */
@Component
public class ExchangeLedgerDetailManager extends AbstractManager {

	@Resource
	private UserTradeDetailService userTradeDetailService;
	@Autowired
	private AccountManager accountManager;

	/**
	 * 分页查询现货交易记录
	 *
	 * @param uid
	 * @param exchange
	 * @param tradeType
	 * @param pageSize
	 * @param pageNum
	 * @return
	 */
	public PageInfo<HedgeQuantitativeSpotListResp> hedgeQuantitativeSpotList(String uid, String exchange, String tradeType,
	                                                                         int pageSize, int pageNum) {

		UserTradeSpotDetailQry qry = new UserTradeSpotDetailQry();
		qry.uid(uid)
				.exchange(exchange)
				.tradeType(tradeType)
				.pageSize(pageSize)
				.pageNum(pageNum);

		PageQryResult<UserTradeSpotEntity> result = userTradeDetailService.querySpotPageList(qry);

		Map<String, AccountResVO> stringAccountResVOMap = accountManager.accountMap(ExchangeTypeEnum.OFF_CHAIN, null); // 所有状态的账户

		List<HedgeQuantitativeSpotListResp> list = result.dataList().stream().map(entity -> {
			HedgeQuantitativeSpotListResp resp = new HedgeQuantitativeSpotListResp();

			String tradeCategory = entity.getBaseToken() + "/" + entity.getQuoteToken();

			AccountResVO accountResVO = stringAccountResVOMap.get(entity.getUid());
			if (null != accountResVO) {
				resp.setAccountId(accountResVO.getId());
				resp.setLedgerName(accountResVO.getRemark());
			}

			resp.setLedgerUid(entity.getUid());
			resp.setExchange(entity.getExchange());
			resp.setTradeCategory(tradeCategory);
			resp.setTradeAction(entity.getTradeType());
			resp.setEntrustNumber(BigDecimalUtils.getFloor(entity.getAmount(), AbstractManager.COMMON_SCALA));
			resp.setEntrustSymbol(entity.getBaseToken());
			resp.setDealAveragePrice(BigDecimalUtils.getFloor(entity.getPrice(), AbstractManager.COMMON_SCALA));
			resp.setDealSymbol(entity.getQuoteToken());
			resp.setFee(BigDecimalUtils.getFloor(entity.getFee(), AbstractManager.COMMON_SCALA));
			resp.setFeeSymbol(entity.getFeeToken());
			resp.setTradeTime(entity.getTradeTime());

			return resp;
		}).collect(Collectors.toList());

		PageInfo<HedgeQuantitativeSpotListResp> pageInfo = PageInfo.of(list);
		pageInfo.setTotal(result.totalCount());

		return pageInfo;
	}
}
