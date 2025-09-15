package com.huobi.mercury.risk;

import com.alicp.jetcache.anno.config.EnableCreateCacheAnnotation;
import com.alicp.jetcache.anno.config.EnableMethodCache;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import springfox.documentation.oas.annotations.EnableOpenApi;

@SpringBootApplication
@EnableScheduling
@EnableOpenApi
@EnableTransactionManagement
@EnableCreateCacheAnnotation
@EnableMethodCache(basePackages = "com.huobi.mercury.risk")
public class MercuryRiskApplication {
    public static void main(String[] args) {
        SpringApplication.run(MercuryRiskApplication.class, args);
    }
}
