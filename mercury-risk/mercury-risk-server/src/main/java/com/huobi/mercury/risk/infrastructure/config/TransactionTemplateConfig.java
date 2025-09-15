package com.huobi.mercury.risk.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * com.huobi.neptune.hermes.mgt.config
 *
 * @author zenghaifei
 * @version 1.0, 2021/10/28
 */
@Configuration
public class TransactionTemplateConfig {
    @Bean
    public TransactionTemplate transactionTemplate(PlatformTransactionManager transactionManager) {
        return new TransactionTemplate(transactionManager);
    }
}
