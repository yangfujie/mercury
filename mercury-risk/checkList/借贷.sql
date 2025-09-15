CREATE TABLE `t_loan` (
      `f_id`                  bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',
      `f_user_addr`           varchar(128)    NOT NULL COMMENT '用户地址',
      `f_chain`               varchar(128)    NOT NULL COMMENT '交易链',
      `f_project_code`        varchar(128)    NOT NULL COMMENT '投资项目',
      `f_project_clear_rate`  decimal(36, 18) NOT NULL DEFAULT '0' COMMENT '项目清算度',
      `f_current_health_rate` decimal(36, 18) NOT NULL DEFAULT '0' COMMENT '当前健康度',
      `f_total_supply_value`  decimal(36, 18) NOT NULL COMMENT '总存款本息+收益 价值',
      `f_status`              varchar(20)     NOT NULL DEFAULT 'pendingRepay' COMMENT '状态（pendingRepay:待还款;repayed:已结清;）',
      `f_created_time`        timestamp       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
      `f_modified_time`       timestamp       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '编辑时间',
      PRIMARY KEY (`f_id`)
) ENGINE=InnoDB AUTO_INCREMENT=81881 DEFAULT CHARSET=utf8mb4 COMMENT='借贷表';

create table t_loan_item
(
    `f_id` bigint(20) unsigned auto_increment comment 'id',
    `f_user_addr` varchar(128) NOT NULL COMMENT '用户地址',
    `f_chain` varchar(128) NOT NULL COMMENT '交易链',
    `f_project_code` varchar(128) NOT NULL COMMENT '投资项目',
    `f_borrow_token_symbol` varchar(50) NOT NULL DEFAULT '' COMMENT '借款币种',
    `f_borrow_token_address` varchar(128) NOT NULL DEFAULT '' COMMENT '借款币种地址',
    `f_sub_index` varchar(128) default '' NOT NULL COMMENT '子账户索引',
    `f_pool_address` varchar(128) DEFAULT NULL COMMENT '矿池地址',
    `f_borrow_apy` decimal(36,18) NOT NULL DEFAULT '0' COMMENT '借款年化',
    `f_borrow_amount` decimal(36,18) NOT NULL DEFAULT '0' COMMENT '借款数量',
    `f_current_usd_value` decimal(36,18) NOT NULL DEFAULT '0' COMMENT '单位币价',
    `f_status` varchar(20) NOT NULL DEFAULT '' COMMENT '状态（borrowing:借款中;repaying:还款中;repayed:已结清;）',
    `f_change_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    `f_created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `f_modified_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '编辑时间',
    primary key (f_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='借出币种表';


CREATE TABLE `t_loan_record` (
     `f_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
     `f_user_addr` varchar(128) NOT NULL DEFAULT '' COMMENT '用户地址',
     `f_chain` varchar(128) NOT NULL DEFAULT '' COMMENT '项目链',
     `f_project_code` varchar(128) NOT NULL DEFAULT '' COMMENT '所属项目',
     `f_trx_hash` varchar(128) NOT NULL DEFAULT '' COMMENT '交易hash',
     `f_type` varchar(32) NOT NULL DEFAULT '' COMMENT '操作类型',
     `f_func_name` varchar(128) NOT NULL DEFAULT '' COMMENT '方法名',
     `f_token0_addr` varchar(128) NOT NULL DEFAULT '' COMMENT 'token0 地址',
     `f_token0_symbol` varchar(128) NOT NULL DEFAULT '' COMMENT 'token0币种',
     `f_token0_amount` decimal(36,18) NOT NULL DEFAULT '0.000000000000000000' COMMENT '操作token0数量',
     `f_token0_price` decimal(36,18) NOT NULL DEFAULT '0.000000000000000000' COMMENT 'token0 价格',
     `f_token1_addr` varchar(128) NOT NULL DEFAULT '' COMMENT 'token1 地址',
     `f_token1_symbol` varchar(128) NOT NULL DEFAULT '' COMMENT 'token1币种',
     `f_token1_amount` decimal(36,18) NOT NULL DEFAULT '0.000000000000000000' COMMENT '操作token1数量',
     `f_token1_price` decimal(36,18) NOT NULL DEFAULT '0.000000000000000000' COMMENT 'token1 价格',
     `f_sub_index` varchar(128) DEFAULT '' COMMENT '子索引',
     `f_eth_gas_fee` decimal(36,18) DEFAULT '0.000000000000000000' COMMENT '原币gas_fee',
     `f_usd_gas_fee` decimal(36,18) DEFAULT '0.000000000000000000',
     `f_time_at` bigint(20) NOT NULL DEFAULT '0' COMMENT '秒数',
     `f_create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
     `f_modifier` bigint(20) NOT NULL DEFAULT '0' COMMENT '编辑者id',
     `f_modifier_name` varchar(128) NOT NULL DEFAULT '' COMMENT '编辑者姓名',
     `f_modified_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '编辑时间',
     `f_to_address` varchar(128) NOT NULL DEFAULT '' COMMENT 'to合约地址',
     PRIMARY KEY (`f_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1496799302087692127 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='借贷流水表';

create table t_loan_config
(
    `f_id` bigint(20) unsigned auto_increment comment 'id',
    `f_chain` varchar(128) NOT NULL COMMENT '交易链',
    `f_project_code` varchar(128) NOT NULL COMMENT '投资项目',
    `f_trigger_health_rate` decimal(36,18) NOT NULL DEFAULT '0' COMMENT '触发健康度还款配置',
    `f_target_health_rate` decimal(36,18) NOT NULL DEFAULT '0' COMMENT '目标安全健康度',
    `f_auto_enable` int(4) NOT NULL DEFAULT '0' COMMENT '开关（0:关闭；1开启）',
    `f_status` int(4) NOT NULL DEFAULT '1' COMMENT '是否有效（0:无效；1:有效）',
    `f_creator_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '创建人id',
    `f_creator_name` varchar(50) NOT NULL DEFAULT 'sys' COMMENT '创建人姓名',
    `f_created_time`  timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `f_modifier_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '修改人id',
    `f_modifier_name` varchar(50) NOT NULL DEFAULT 'sys' COMMENT '修改人姓名',
    `f_modified_time`  timestamp  NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    primary key (f_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='策略健康度还款配置';