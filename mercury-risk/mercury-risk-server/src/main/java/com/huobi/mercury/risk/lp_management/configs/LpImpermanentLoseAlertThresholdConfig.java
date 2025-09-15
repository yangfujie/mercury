package com.huobi.mercury.risk.lp_management.configs;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.Map;

/**
 * com.huobi.mercury.risk.lp_management.configs
 *
 * @author zenghaifei
 * @version 1.0, 2022/6/7
 */

@Data
@Configuration
@ConfigurationProperties(prefix = "lp-monitoring.impermanent-lose-alert-threshold")
public class LpImpermanentLoseAlertThresholdConfig {
    private static final String DEFAULT_KEY = "DEFAULT";
    private Map<String, BigDecimal> lpNameThresholdMap;

    public BigDecimal getLpNameThreshold(String lpName) {
        BigDecimal threshold = this.lpNameThresholdMap.get(lpName);
        if (threshold != null) {
            return threshold;
        }
        threshold = this.lpNameThresholdMap.get(DEFAULT_KEY);
        if (threshold != null) {
            return threshold;
        }
        return BigDecimal.valueOf(1000);
    }
}
