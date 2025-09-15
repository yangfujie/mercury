package com.huobi.mercury.dataware.manager.translator;

import com.huobi.mercury.dataware.model.po.UserLedgerRecord;
import com.huobi.mercury.dataware.model.po.UserRewardSwap;

public class UserRewardSwapTrans {
    public static UserRewardSwap trans(UserLedgerRecord ledgerRecord, UserRewardSwap userRewardSwap) {
        if (userRewardSwap == null) {
            userRewardSwap = new UserRewardSwap();
        }
        userRewardSwap.setUserAddr(ledgerRecord.getUserAddr());
        userRewardSwap.setChain(ledgerRecord.getChain());
        userRewardSwap.setRouterAddr(ledgerRecord.getToAddress());
        userRewardSwap.setToken0Addr(ledgerRecord.getToken0Addr());
        userRewardSwap.setToken0Symbol(ledgerRecord.getToken0Symbol());
        userRewardSwap.setToken0Amount(ledgerRecord.getToken0Amount());
        userRewardSwap.setToken0Price(ledgerRecord.getToken0Price());
        userRewardSwap.setToken1Addr(ledgerRecord.getToken1Addr());
        userRewardSwap.setToken1Symbol(ledgerRecord.getToken1Symbol());
        userRewardSwap.setToken1Amount(ledgerRecord.getToken1Amount());
        userRewardSwap.setToken1Price(ledgerRecord.getToken1Price());
        userRewardSwap.setTrxHash(ledgerRecord.getTrxHash());
        userRewardSwap.setType(ledgerRecord.getType());
        userRewardSwap.setTimeAt(ledgerRecord.getTimeAt());

        return userRewardSwap;
    }
}
