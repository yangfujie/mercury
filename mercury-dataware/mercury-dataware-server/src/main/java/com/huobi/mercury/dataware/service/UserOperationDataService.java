package com.huobi.mercury.dataware.service;

import com.huobi.mercury.dataware.model.po.UserOperationData;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 用户原始交易数据 服务类
 *
 * @author xpq
 * @since 2022-06-09
 */
public interface UserOperationDataService extends IService<UserOperationData> {

    void batchSaveOrUpdateByHash(List<UserOperationData> operDataList);
}
