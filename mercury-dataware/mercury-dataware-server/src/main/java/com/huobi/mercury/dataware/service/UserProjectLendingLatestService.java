package com.huobi.mercury.dataware.service;

import com.huobi.mercury.dataware.model.po.UserProjectLendingLatest;
import com.baomidou.mybatisplus.extension.service.IService;
import com.huobi.mercury.dataware.vo.UserProjectLendingResponse;
import com.huobi.mercury.dataware.vo.UserProjectSnapshotRequest;

import java.util.List;

/**
 * 用户借贷项目实时表 服务类
 *
 * @author cyj
 * @since 2022-05-17
 */
public interface UserProjectLendingLatestService extends IService<UserProjectLendingLatest> {

    List<UserProjectLendingResponse> latest(UserProjectSnapshotRequest request);
}
