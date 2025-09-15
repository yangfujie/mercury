package com.huobi.mercury.risk.lp_management;

import com.huobi.mercury.risk.lp_management.service.ILpRemoveTaskExecuteService;
import com.huobi.mercury.risk.lp_management.service.impl.RemoveLpServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * com.huobi.mercury.risk.lp_management
 *
 * @author zenghaifei
 * @version 1.0, 2022/3/10
 */
@SpringBootTest
@Slf4j
public class TradingFeeTest {
    @Resource
    private RemoveLpServiceImpl removeLpService;

    @Test
    public void test() {
        // Ref: http://phabricator.huobidev.com/w/financial-product-center/hermes/prd/trading_fee%E8%AE%A1%E7%AE%97%E5%85%AC%E5%BC%8F/
        BigDecimal token0InitAmount = new BigDecimal("2891.64306013330612605");
        BigDecimal token1InitAmount = new BigDecimal("11844098.075577");

        BigDecimal token0Price = new BigDecimal("44176019.507427").divide(new BigDecimal("11934.861407518939983141"), 18, RoundingMode.DOWN);

        BigDecimal rate = new BigDecimal("0.124841784404643574").divide(new BigDecimal("0.48905926591731174"), 18, RoundingMode.DOWN);
        BigDecimal token0CurrentAmount = new BigDecimal("11934.861407518939983141").multiply(rate);
        BigDecimal token1CurrentAmount = new BigDecimal("44176019.507427").multiply(rate);

        log.info(removeLpService.calculateTradingFee(token0Price, token0InitAmount, token1InitAmount, token0CurrentAmount, token1CurrentAmount).toString());
    }

    @Resource
    private ILpRemoveTaskExecuteService lpRemoveTaskExecuteService;

    @Test
    public void test2() {
        this.lpRemoveTaskExecuteService.updateTasksRemovingStatus();
    }
}
