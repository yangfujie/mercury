package com.huobi.mercury.dataware.kafka.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/***
 * @title RiskTargetBase
 * @author chuyijiang
 * @version 1.0.0
 * @create 2022/7/6
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskTargetBase {


    private Long index;
    private String chain;


}
