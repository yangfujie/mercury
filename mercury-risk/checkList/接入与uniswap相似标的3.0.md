1.数据库初始化字段

```
INSERT INTO `t_pool_project` (`f_chain`, `f_project_code`, `f_project_name`, `f_pool_address`, `f_pool_name`, `f_token_address`, `f_type`, `f_pid`, `f_is_delete`, `f_creator`, `f_creator_name`, `f_created_time`, `f_modifier`, `f_modifier_name`, `f_modified_time`) VALUES ('avalanche', 'avax_platypus', 'Platypus', '0x66357dcace80431aee0a7507e2e361b7e2402370', 'usdt.e', '0xc7198437980c041c805a1edcba50c1ce5db95118', 'SINGLE', -1, 0, 0, '', '2022-05-08 16:47:35', 0, '', '2022-05-10 15:17:02');
INSERT INTO `t_pool_project` (`f_chain`, `f_project_code`, `f_project_name`, `f_pool_address`, `f_pool_name`, `f_token_address`, `f_type`, `f_pid`, `f_is_delete`, `f_creator`, `f_creator_name`, `f_created_time`, `f_modifier`, `f_modifier_name`, `f_modified_time`) VALUES ('avalanche', 'avax_platypus', 'Platypus', '0x66357dcace80431aee0a7507e2e361b7e2402370', 'usdc.e', '0xa7d7079b0fead91f3e65f86e8915cb59c1a4c664', 'SINGLE', -1, 0, 0, '', '2022-05-08 16:50:10', 0, '', '2022-05-10 15:16:58');
INSERT INTO `t_pool_project` (`f_chain`, `f_project_code`, `f_project_name`, `f_pool_address`, `f_pool_name`, `f_token_address`, `f_type`, `f_pid`, `f_is_delete`, `f_creator`, `f_creator_name`, `f_created_time`, `f_modifier`, `f_modifier_name`, `f_modified_time`) VALUES ('avalanche', 'avax_platypus', 'Platypus', '0x66357dcace80431aee0a7507e2e361b7e2402370', 'dai', '0xd586e7f844cea2f87f50152665bcbc2c279d8d70', 'SINGLE', -1, 0, 0, '', '2022-05-08 16:50:13', 0, '', '2022-05-10 15:16:55');
INSERT INTO `t_pool_project` (`f_chain`, `f_project_code`, `f_project_name`, `f_pool_address`, `f_pool_name`, `f_token_address`, `f_type`, `f_pid`, `f_is_delete`, `f_creator`, `f_creator_name`, `f_created_time`, `f_modifier`, `f_modifier_name`, `f_modified_time`) VALUES ('avalanche', 'avax_alpha2', 'Alpha Homora V2', '0x21c630b7824d15bcdfeefa73cbd4e49cafe9f836', 'avax', '0x0000000000000000000000000000000000000000', 'SINGLE', -1, 0, 0, '', '2022-05-08 17:00:38', 0, '', '2022-05-08 17:03:49');
INSERT INTO `t_pool_project` (`f_chain`, `f_project_code`, `f_project_name`, `f_pool_address`, `f_pool_name`, `f_token_address`, `f_type`, `f_pid`, `f_is_delete`, `f_creator`, `f_creator_name`, `f_created_time`, `f_modifier`, `f_modifier_name`, `f_modified_time`) VALUES ('avalanche', 'avax_alpha2', 'Alpha Homora V2', '0x858d6353a52c25c53df1869230282d22b41f5790', 'usdt.e', '0xc7198437980c041c805a1edcba50c1ce5db95118', 'SINGLE', -1, 0, 0, '', '2022-05-08 17:00:40', 0, '', '2022-05-08 17:03:56');
```

2.apollo

```
        loan:
            loan-sync-data:
                supported-project-codes: cro_tectonic,avax_traderjoexyz_lending,avax_benqi,avax_defrost,matic_aave
```     
    
    
            