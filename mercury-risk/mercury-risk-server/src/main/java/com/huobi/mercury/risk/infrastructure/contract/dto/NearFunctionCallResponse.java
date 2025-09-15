package com.huobi.mercury.risk.infrastructure.contract.dto;

import lombok.Data;

import java.util.Map;

/**
 * cn.freeriver.javaplayground.blockchain.dto
 *
 * @author zenghaifei
 * @version 1.0, 2022/5/24
 */
@Data
public class NearFunctionCallResponse {
    private Map<String,Object> result;
}
