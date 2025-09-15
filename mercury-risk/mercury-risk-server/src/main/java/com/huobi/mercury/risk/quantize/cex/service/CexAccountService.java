package com.huobi.mercury.risk.quantize.cex.service;

import com.alibaba.fastjson.JSON;
import com.alicp.jetcache.anno.CacheType;
import com.alicp.jetcache.anno.Cached;
import com.huobi.client.AccountClient;
import com.huobi.client.req.account.AccountBalanceRequest;
import com.huobi.client.req.account.AccountLedgerRequest;
import com.huobi.constant.enums.AccountLedgerTransactTypeEnum;
import com.huobi.constant.enums.QuerySortEnum;
import com.huobi.mercury.risk.quantize.cex.model.Account;
import com.huobi.mercury.risk.quantize.cex.vo.CexAccountBalanceRespVo;
import com.huobi.mercury.risk.quantize.cex.vo.CexAccountBalanceVo;
import com.huobi.model.account.AccountBalance;
import com.huobi.model.account.AccountLedgerResult;
import com.huobi.model.account.Balance;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author zhouzengbao
 */
@Slf4j
@Service
public class CexAccountService {

    @Resource
    private CexAccountService cexAccountService;

    @Resource
    private CexClientsService cexClientsService;

    public List<CexAccountBalanceRespVo> getAccountBalance(Long exchangeId) {
        final List<Account> accounts = cexAccountService.getAccounts(exchangeId);
        log.info("当前 {} 所有账户 -> {}", exchangeId, JSON.toJSONString(accounts));

        List<CexAccountBalanceRespVo> result = new LinkedList<>();
        accounts.forEach(v -> {

            final AccountBalance accountBalance = accountBalance(exchangeId, v.getId());
            log.info("当前 {} 账户 {} 余额 -> {}", exchangeId, v.getId(), JSON.toJSONString(accountBalance));

            final CexAccountBalanceRespVo build = CexAccountBalanceRespVo.builder().id(v.getId())
                    .type(v.getType())
                    .state(v.getState())
                    .subtype(v.getSubtype())
                    .balance(new LinkedList<>())
                    .build();
            for (Balance balance : accountBalance.getList()) {
                build.getBalance().add(
                        CexAccountBalanceVo.builder()
                                .balance(balance.getBalance())
                                .currency(balance.getCurrency())
                                .type(balance.getType()).build()
                );
            }
            result.add(build);
        });
        return result;
    }

    @Cached(name = ":CexAccountService:getAccounts:", key = "#exchangeId", expire = 15, timeUnit = TimeUnit.HOURS, cacheType = CacheType.REMOTE)
    public List<Account> getAccounts(Long exchangeId) {
        final AccountClient accountClient = cexClientsService.getAccountClient(exchangeId);
        List<com.huobi.model.account.Account> accounts = accountClient.getAccounts();
        return accounts.stream()
                .map(
                        v ->
                                Account
                                        .builder()
                                        .state(v.getState())
                                        .id(v.getId())
                                        .type(v.getType())
                                        .subtype(v.getSubtype())
                                        .build())
                .collect(Collectors.toList());
    }

    private AccountBalance accountBalance(Long exchangeId, Long id) {
        final AccountClient accountClient = cexClientsService.getAccountClient(exchangeId);
        return accountClient.getAccountBalance(AccountBalanceRequest.builder().accountId(id).build());
    }


    public Long getCexSpotAccountId(Long exchangeId) {
        final List<Account> accounts = cexAccountService.getAccounts(exchangeId);
        for (Account account : accounts) {
            if ("spot".equals(account.getType())) {
                return account.getId();
            }
        }
        return null;
    }

    public AccountLedgerResult getLedgerTransfer(Long exchangeId, Long accountId, String currency, List<String> transactTypes, Long startTime, Long endTime, String sort, Integer limit, Long fromId) {

        final AccountClient accountClient = cexClientsService.getAccountClient(exchangeId);
        List<AccountLedgerTransactTypeEnum> transctTypes = new LinkedList<>();
        for (AccountLedgerTransactTypeEnum value : AccountLedgerTransactTypeEnum.values()) {
            if (transactTypes.contains(value.getCode())) {
                transctTypes.add(value);
            }
        }
        QuerySortEnum sortEnum = null;
        for (QuerySortEnum value : QuerySortEnum.values()) {
            if (value.getSort().equals(sort)) {
                sortEnum = value;
            }
        }

        final AccountLedgerRequest build = AccountLedgerRequest.builder()
                .accountId(accountId)
                .currency(currency)
                .types(transctTypes)
                .startTime(startTime)
                .endTime(endTime)
                .fromId(fromId)
                .sort(sortEnum)
                .limit(limit)
                .build();


        final AccountLedgerResult accountLedger = accountClient.getAccountLedger(build);

        log.info("账号 {} 划转记录查询结果 {}", accountId, JSON.toJSONString(accountLedger));

        return accountLedger;

    }
}
