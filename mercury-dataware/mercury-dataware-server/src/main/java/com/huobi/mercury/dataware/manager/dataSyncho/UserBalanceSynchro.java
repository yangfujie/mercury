package com.huobi.mercury.dataware.manager.dataSyncho;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.huobi.mercury.account.vo.AccountResVO;
import com.huobi.mercury.dataware.enums.ExchangeTypeEnum;
import com.huobi.mercury.dataware.job.UserBalanceEnrichJob;
import com.huobi.mercury.dataware.model.po.UserBalance;
import com.huobi.mercury.dataware.service.UserBalanceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

/***
 * @title AccountDataSyncho
 * @author chuyijiang
 * @version 1.0.0
 * @create 2022/5/17
 **/
@Slf4j
@Component
public class UserBalanceSynchro extends DataSynchroBase {


    @Autowired
    private UserBalanceService userBalanceService;

    @Autowired
    private UserBalanceEnrichJob userBalanceEnrichJob;


    @Override
    public void execute(HashMap<String, HashSet<String>> address) { userBalanceSynchro(address); }


    /**
     * 账户余额同步
     * @param
     */
    @Transactional
    public void userBalanceSynchro(HashMap<String, HashSet<String>> address){
        List<String> adders = new ArrayList<>(address.keySet());

        if(adders.isEmpty()){
            log.info("待同步消息数：0");
            return;
        }


        //同步时间
        Long synchroTime = LocalDateTime.now().toEpochSecond(ZoneOffset.of("+8"));


        //待处理链上项目
        List<AccountResVO>  accountOnChainResVOList = super.listOfAccountsOnSynchro(adders,ExchangeTypeEnum.ON_CHAIN);
        if(accountOnChainResVOList.size()>0){
            log.info("userBalanceSynchro account onchain, size {}",accountOnChainResVOList.size());
            //同步链上项目
            userBalanceEnrichJob.enrichOnChainUserBalance(synchroTime,accountOnChainResVOList);

        }

        //待处理链下项目
        List<AccountResVO>  accountOffChainResVOList = super.listOfAccountsOnSynchro(adders,ExchangeTypeEnum.OFF_CHAIN);
        if(accountOffChainResVOList.size()>0){
            log.info("userBalanceSynchro account offchain, size {}",accountOffChainResVOList.size());
            //同步链上项目
            userBalanceEnrichJob.enrichOffChainUserBalance(synchroTime,accountOffChainResVOList);
        }


        //处理项目地址列表
        List<String> dealAccounts = accountOnChainResVOList.stream().map(AccountResVO::getAddress).collect(Collectors.toList());
        dealAccounts.addAll(accountOffChainResVOList.stream().map(AccountResVO::getAddress).collect(Collectors.toList()));


        if(dealAccounts.size()>0){
            //删除上次记录
            userBalanceService.remove(new UpdateWrapper<UserBalance>().lambda()
                    .lt(UserBalance::getSnapshotTime,synchroTime)
                    .in(UserBalance::getUserAddr,dealAccounts)
            );

            log.info("userBalanceSynchro end size {},address{}",dealAccounts.size(),dealAccounts);
        }

    }





}
