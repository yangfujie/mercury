package com.huobi.mercury.dataware.controller;

import com.huobi.mercury.dataware.service.UserLedgerTransferService;
import com.huobi.mercury.dataware.vo.UserTransferResp;
import com.huobi.mercury.support.common.result.ApiResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 用户交易资产流转 前端控制器
 *
 * @author xpq
 * @since 2022-04-22
 */
@RestController
@RequestMapping("/dataware/user-ledger-transfer")
public class UserLedgerTransferController {

    @Autowired
    private UserLedgerTransferService transferService;

    @PostMapping("/queryTransfersByHash")
    public ApiResult<Map<String, List<UserTransferResp>>> queryTransfersByHash(@RequestBody List<String> hashs) {
        return ApiResult.success(transferService.queryTransfersByHash(hashs));
    }

}
