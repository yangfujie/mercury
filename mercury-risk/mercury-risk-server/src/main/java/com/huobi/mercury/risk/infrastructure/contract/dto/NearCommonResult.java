package com.huobi.mercury.risk.infrastructure.contract.dto;

import lombok.Data;

@Data
public class NearCommonResult {

    private String block_hash;
    private String block_height;
    private Character[] result;
}
