package com.huobi.mercury.dataware.manager.http;

import com.alibaba.fastjson.JSONObject;
import com.github.lianjiatech.retrofit.spring.boot.annotation.RetrofitClient;
import com.huobi.mercury.dataware.manager.http.interceptor.Header;
import com.huobi.mercury.dataware.manager.http.interceptor.RateLimit;
import retrofit2.http.GET;
import retrofit2.http.Query;

import java.util.List;
import java.util.Map;

/**
 * Created on 2022/2/23.
 *
 * @author cy
 */
@RetrofitClient(
        baseUrl="${debank-api.url:https://pro-openapi.debank.com}",
        connectTimeoutMs = 10000,
        readTimeoutMs = 10000,
        writeTimeoutMs = 10000,
        callTimeoutMs = 20000
)
@RateLimit(pps = "${debank-api.rate-limit:10}")
@Header(name = "AccessKey", value = "${debank-api.access-key:}")
public interface DebankBizApi {

    @GET("/v1/user/all_complex_protocol_list")
    Map<String, List<DebankProjectListResp.Project>> projectList(@Query("id") String address);

    @GET("/v1/user/all_history_list")
    JSONObject historyList(@Query("id") String userAddr,
                           @Query("start_time") long startTime,
                           @Query("page_count") int pageCount);
}
