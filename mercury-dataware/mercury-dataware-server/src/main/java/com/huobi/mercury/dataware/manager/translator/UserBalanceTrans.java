package com.huobi.mercury.dataware.manager.translator;

import com.alibaba.fastjson.JSONObject;
import com.huobi.mercury.dataware.model.po.UserBalance;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Slf4j
public class UserBalanceTrans {

    public static UserBalance transFromDebank(JSONObject item, UserBalance userBalance) {
        if (userBalance == null) {
            userBalance = new UserBalance();
        }
        userBalance.setChain(item.getString("chain"));
        userBalance.setSymbol(item.getString("symbol"));
        Long decimals =item.getLong("decimals") ;
        BigInteger balance = item.getBigDecimal("balance").toBigInteger();
        if(null != balance){
            userBalance.setAmount(getAmount(balance,decimals));
        }else{
            userBalance.setAmount(new BigDecimal(0));
        }
        userBalance.setDecimals(decimals);
        userBalance.setPrice(null != item.getBigDecimal("price") ?item.getBigDecimal("price"):new BigDecimal(0));
        userBalance.setLogTime(null != item.getLong("time_at") ?item.getLong("time_at"):LocalDateTime.now().toEpochSecond(ZoneOffset.of("+8")));
        userBalance.setCreateTime (LocalDateTime.now());
        return userBalance;
    }

    public static BigDecimal getAmount(BigInteger balance,Long decimals){
        double pow = Math.pow(10, decimals);
        BigInteger accuracy = BigInteger.valueOf(new Double(pow).longValue());
        BigDecimal amount = new BigDecimal(balance).divide(new BigDecimal(accuracy));
        return amount;
    }


    public static UserBalance transFromHoogleOverview(JSONObject item, UserBalance userBalance){
        if (userBalance == null) {
            userBalance = new UserBalance();
        }
        userBalance.setAmount(item.getBigDecimal("balance"));
        userBalance.setPrice(item.getBigDecimal("price"));
        userBalance.setDecimals(18L);
        return userBalance;

    }


    public static UserBalance transFromHoogleErc20Balance(JSONObject item, UserBalance userBalance){
        if (userBalance == null) {
            userBalance = new UserBalance();
        }
        userBalance.setSymbol(item.getString("tokenSymbol"));
        userBalance.setAmount(item.getBigDecimal("balance"));
        userBalance.setPrice(item.getBigDecimal("price"));
        if(null!= item.getLong("decimals")){
            userBalance.setDecimals(item.getLong("decimals"));
        }else{
            userBalance.setDecimals(18L);
        }
        return userBalance;

    }


    public static UserBalance transFromWavesOverview(JSONObject item, UserBalance userBalance){
        if (userBalance == null) {
            userBalance = new UserBalance();
        }
        BigDecimal  effectiveBalance = item.getBigDecimal("effectiveBalance");
        userBalance.setAmount(null == effectiveBalance ? new BigDecimal(0):effectiveBalance);
        userBalance.setPrice(item.getBigDecimal("nativePrice"));
        userBalance.setDecimals(8L);
        return userBalance;

    }

    public static UserBalance transFromWavesAssetsBalance(JSONObject item, UserBalance userBalance){
        if (userBalance == null) {
            userBalance = new UserBalance();
        }
        userBalance.setSymbol(item.getString("name"));
        userBalance.setAmount(item.getBigDecimal("balance"));
        userBalance.setPrice(item.getBigDecimal("price"));
        if(null!= item.getLong("decimals")){
            userBalance.setDecimals(item.getLong("decimals"));
        }else{
            userBalance.setDecimals(18L);
        }
        return userBalance;
    }

    public static UserBalance transFromNearOverview(JSONObject item, UserBalance userBalance){
        if (userBalance == null) {
            userBalance = new UserBalance();
        }
        userBalance.setAmount(item.getBigDecimal("balance"));
        userBalance.setPrice(item.getBigDecimal("nativePrice"));
        userBalance.setDecimals(24L);
        return userBalance;

    }

    public static UserBalance transFromNearAssetsBalance(JSONObject item, UserBalance userBalance){
        if (userBalance == null) {
            userBalance = new UserBalance();
        }
        userBalance.setSymbol(item.getString("symbol"));
        if(null!=item.getString("amount")) {
            userBalance.setAmount(item.getBigDecimal("amount"));
        }
        userBalance.setDecimals(item.getLong("decimals"));
        if(null!=item.getString("price")) {
            userBalance.setPrice(new BigDecimal(item.getString("price")));
        }
        if(null!= item.getLong("decimals")){
            userBalance.setDecimals(item.getLong("decimals"));
        }else{
            userBalance.setDecimals(18L);
        }

        return userBalance;
    }

}