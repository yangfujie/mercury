package com.huobi.mercury.bas.service;

import com.huobi.mercury.bas.config.DingConfig;
import com.huobi.mercury.message.DingDingSender;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @ClassName DingMessageService
 * @Description 钉钉消息 Service
 * @Author zhaoyangchang
 * @Date 2022/5/13 上午10:08
 * @Version 1.0.0
 */
@Service
@Slf4j
public class DingMessageService {

    @Autowired
    private DingConfig          dingConfig;
    @Autowired
    private DingDingSender      dingDingSender;

    /**
     * 发送钉钉消息
     * @param name
     * @param content
     */
    public void sendMsg(String name, String content) {

        try {
            log.info("send Ding msg: {}", content);
            dingDingSender.sendTextMessage(name, content);
        } catch (Exception e) {
            log.warn("send Ding msg failed", e);
        }

    }

}
