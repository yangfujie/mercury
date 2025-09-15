package com.huobi.mercury.dataware.common.config;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 线程池配置
 * Created on 2022/4/7.
 *
 * @author cy
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "thread-pool")
public class ThreadPoolConfig {

    public ThreadPoolProperties userProject = ThreadPoolProperties.builder()
            .nameFormat("thread-up-%d")
            .coreSize(8)
            .maxSize(8)
            .keepAlive(60)
            .queueCapacity(10000)
            .allowCoreThreadTimeout(false)
            .build();

    @Bean
    public ThreadPoolExecutor userProjectThreadPool() {
        return creat(userProject);
    }

    private ThreadPoolExecutor creat(ThreadPoolProperties properties) {
        ThreadFactory threadFactory = new ThreadFactoryBuilder().setNameFormat(properties.getNameFormat())
                .build();
        ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(
                properties.getCoreSize(),
                properties.getMaxSize(),
                properties.getKeepAlive(),
                TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(properties.getQueueCapacity(), true),
                threadFactory, new ThreadPoolExecutor.CallerRunsPolicy());
        threadPoolExecutor.allowCoreThreadTimeOut(properties.isAllowCoreThreadTimeout());
        return threadPoolExecutor;
    }

}
