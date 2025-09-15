package com.huobi.mercury.bas.manager;

import com.huobi.mercury.account.enums.BooleanIntegerEnum;
import com.huobi.mercury.account.feign.AccountRemoteService;
import com.huobi.mercury.account.vo.AccountResVO;
import com.huobi.mercury.account.vo.AllAccountListReqVO;
import com.huobi.mercury.dataware.enums.ExchangeTypeEnum;
import com.huobi.mercury.dataware.vo.UserProjectSnapshotRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Created on 2022/3/2.
 *
 * @author cy
 */
@Slf4j
@Component
public class AccountManager {

    @Autowired
    private AccountRemoteService accountRemoteService;

    // 构建账户地址MAP
    public Map<String, AccountResVO> accountMap(UserProjectSnapshotRequest request) {
       return accountMap(ExchangeTypeEnum.ON_CHAIN, request.getUserAddr(), BooleanIntegerEnum.YES);
    }

    public Map<String, AccountResVO> accountMap(ExchangeTypeEnum exchangeType) {
        return accountMap(exchangeType, BooleanIntegerEnum.YES);
    }

    public Map<String, AccountResVO> accountMap(ExchangeTypeEnum exchangeType, BooleanIntegerEnum accountStatus) {
        return accountMap(exchangeType, null, accountStatus);
    }

    // 构建账户地址MAP
    public Map<String, AccountResVO> accountMap(ExchangeTypeEnum exchangeTypeEnum, String userAddr, BooleanIntegerEnum accountStatus) {
        AllAccountListReqVO.AllAccountListReqVOBuilder allAccountListReqVOBuilder = AllAccountListReqVO.builder()
                .exchangeType(exchangeTypeEnum.getCode())
                .accountStatus(null == accountStatus ? null : accountStatus.getLabel());
        if (StringUtils.isNotBlank(userAddr)) {
            allAccountListReqVOBuilder.address(userAddr);
        }
        return accountRemoteService.list(allAccountListReqVOBuilder.build())
                .getData()
                .stream()
                .collect(
                        Collectors.toMap(
                                i -> i.getAddress().toLowerCase(),
                                i -> i,
                                (v1, v2) ->  v1
                        )
                );
    }

}
