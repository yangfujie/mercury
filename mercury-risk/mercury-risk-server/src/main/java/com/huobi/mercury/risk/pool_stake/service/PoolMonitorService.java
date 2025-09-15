package com.huobi.mercury.risk.pool_stake.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.huobi.mercury.risk.pool_stake.entity.PoolMonitor;
import com.huobi.mercury.risk.pool_stake.enums.PoolMonitorTypeEnum;
import com.huobi.mercury.risk.pool_stake.model.req.PoolMonitorAddReq;
import com.huobi.mercury.risk.pool_stake.model.req.PoolMonitorDeleteReq;
import com.huobi.mercury.risk.pool_stake.model.req.PoolMonitorQueryReq;
import com.huobi.mercury.risk.pool_stake.model.req.PoolMonitorUpdateReq;
import com.huobi.mercury.risk.pool_stake.model.vo.PoolMonitorVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 服务类
 *
 * @author zhaoxiangyu
 * @since 2022-03-15
 */
public interface PoolMonitorService extends IService<PoolMonitor> {

    /**
     * 新增矿池监控
     */
    Long addMonitor(PoolMonitorAddReq req);

    /**
     * 更新矿池监控
     */
    void updateMonitor(PoolMonitorUpdateReq updateReq);

    /**
     * 删除矿池监控
     */
    void deleteMonitor(PoolMonitorDeleteReq req);

    /**
     * 查询矿池监控
     */
    PoolMonitorVO getMonitor(PoolMonitorQueryReq poolMonitorQueryReq);

    /**
     * 查询开启状态的 监控矿池
     */
    List<PoolMonitor> getEnableMonitorList(PoolMonitorTypeEnum poolMonitorTypeEnum);

    /**
     * 查询当前的apy
     */
    BigDecimal getCurrentApy(PoolMonitor poolMonitor);

    /**
     * 查询TVL
     */
    BigDecimal getCurrentTVL(PoolMonitor poolMonitor);
}
