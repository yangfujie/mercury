package com.huobi.mercury.bas.remote;

import com.github.lianjiatech.retrofit.spring.boot.annotation.RetrofitClient;
import com.huobi.mercury.bas.remote.vo.ExchangeLedgerWalletBalanceVO;
import com.huobi.mercury.support.common.result.ApiResult;
import org.springframework.web.bind.annotation.GetMapping;
import retrofit2.http.GET;
import retrofit2.http.Query;

import java.util.List;

/**
 * 交易所ledger投资概览Remote Service
 *
 * @author xueqi
 * @date 2022/3/18
 */
@RetrofitClient(baseUrl = "${baseUrl.bas:http://mercury-bas.test-1.huobiapps.com}")
public interface ExchangeLedgerAssetRemoteService {

	/**
	 * 交易所钱包余额
	 *
	 * @param uid
	 * @param exchange
	 * @param symbol
	 * @return
	 */
	@GET("/api/v1/exchange-ledger-asset/wallet-balance")
	ApiResult<List<ExchangeLedgerWalletBalanceVO>> exchangeWalletBalance(@Query("uid") String uid, @Query("exchange") String exchange, @Query("symbol") String symbol);

}
