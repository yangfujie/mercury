package com.huobi.mercury.dataware.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

public interface HoogleService {
    JSONObject txDetail(String txHash, String chainId);

    JSONArray evmTxsList(String address, String chainId, Integer pageSize, Integer page);

    JSONArray wavesTxsList(String address, Integer pageSize, Integer page);

    JSONArray nearTxsList(String address, Integer pageSize, Integer page);
}
