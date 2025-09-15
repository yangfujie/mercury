CREATE TABLE `t_multi_lp_info`
(
    `f_id`               bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `f_chain`            varchar(128)        NOT NULL DEFAULT '' COMMENT '项目链',
    `f_project_code`     varchar(128)        NOT NULL DEFAULT '' COMMENT '所属项目',
    `f_lp_name`          varchar(30)         NOT NULL DEFAULT '' COMMENT 'lp标识',
    `f_lp_token_address` varchar(512)        NOT NULL DEFAULT '' COMMENT 'lpToken地址',
    `f_pool_address`     varchar(512)        NOT NULL DEFAULT '' COMMENT '矿池地址',
    `f_pool_id`          varchar(512)        NOT NULL DEFAULT '' COMMENT '矿池id',
    `f_tokens_json`      varchar(512)        NOT NULL DEFAULT '' COMMENT '币种json symbol tokenAddress index',
    `f_offset_json`      varchar(512)        NOT NULL DEFAULT '' COMMENT '深度/偏移量json',
    `f_exchange_json`    varchar(512)        NOT NULL DEFAULT '' COMMENT '汇率json',
    `f_config_enable`    int(2)              NOT NULL DEFAULT '0' COMMENT '是否配置风控（0：未配置；1：已配置；）',
    `f_on_off`           int(2)              NOT NULL DEFAULT '0' COMMENT '总开关(0:关；1:开)',
    `f_deleted`          int(4)              NOT NULL DEFAULT '0' COMMENT '是否删除（0:未删除；1:已删除）',
    `f_creator_id`       bigint(20)          NOT NULL DEFAULT '0' COMMENT '创建人id',
    `f_creator_name`     varchar(50)         NOT NULL DEFAULT 'sys' COMMENT '创建人姓名',
    `f_created_time`     timestamp           NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `f_modifier_id`      bigint(20)          NOT NULL DEFAULT '0' COMMENT '修改人id',
    `f_modifier_name`    varchar(50)         NOT NULL DEFAULT 'sys' COMMENT '修改人姓名',
    `f_modified_time`    timestamp           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`f_id`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8mb4 COMMENT ='多币信息表';

CREATE TABLE `t_multi_lp_strategy`
(
    `f_id`                     bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `f_info_id`                bigint(20)          NOT NULL DEFAULT '0' COMMENT '多币信息表主键',
    `f_type`                   varchar(20)         NOT NULL DEFAULT '' COMMENT '偏移量/汇率',
    `f_on_off`                 int(2)              NOT NULL DEFAULT '0' COMMENT '开关（0:关；1:开）',
    `f_exchange_time_interval` bigint(20)          NOT NULL DEFAULT '0' COMMENT '比价时间频率（s）',
    `f_deleted`                int(4)              NOT NULL DEFAULT '0' COMMENT '是否删除（0:未删除；1:已删除）',
    `f_creator_id`             bigint(20)          NOT NULL DEFAULT '0' COMMENT '创建人id',
    `f_creator_name`           varchar(50)         NOT NULL DEFAULT 'sys' COMMENT '创建人姓名',
    `f_created_time`           timestamp           NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `f_modifier_id`            bigint(20)          NOT NULL DEFAULT '0' COMMENT '修改人id',
    `f_modifier_name`          varchar(50)         NOT NULL DEFAULT 'sys' COMMENT '修改人姓名',
    `f_modified_time`          timestamp           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`f_id`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8mb4 COMMENT ='多币开关表';

CREATE TABLE `t_multi_lp_exchange_snapshot`
(
    `f_id`                       bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `f_info_id`                  bigint(20)          NOT NULL DEFAULT '0' COMMENT '多币信息表主键',
    `f_strategy_id`              bigint(20)          NOT NULL DEFAULT '0' COMMENT '多币开关表主键',
    `f_token1_symbol`     varchar(200)        NOT NULL DEFAULT '' COMMENT 'token1币种',
    `f_token1_address`    varchar(512)        NOT NULL DEFAULT '' COMMENT 'token1币种地址',
    `f_token1_amount`    decimal(36, 18)     NOT NULL DEFAULT '0' COMMENT 'token1汇率',
    `f_token2_symbol`     varchar(200)        NOT NULL DEFAULT '' COMMENT 'token2币种',
    `f_token2_address`    varchar(512)        NOT NULL DEFAULT '' COMMENT 'token2币种地址',
    `f_token2_amount`    decimal(36, 18)     NOT NULL DEFAULT '0' COMMENT 'token2汇率',
    `f_snapshot_time`   timestamp           NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '快照时间',
    `f_deleted`                  int(4)              NOT NULL DEFAULT '0' COMMENT '是否删除（0:未删除；1:已删除）',
    `f_creator_id`               bigint(20)          NOT NULL DEFAULT '0' COMMENT '创建人id',
    `f_creator_name`             varchar(50)         NOT NULL DEFAULT 'sys' COMMENT '创建人姓名',
    `f_created_time`             timestamp           NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `f_modifier_id`              bigint(20)          NOT NULL DEFAULT '0' COMMENT '修改人id',
    `f_modifier_name`            varchar(50)         NOT NULL DEFAULT 'sys' COMMENT '修改人姓名',
    `f_modified_time`            timestamp           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`f_id`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8mb4 COMMENT ='多币汇率镜像表';

CREATE TABLE `t_multi_lp_strategy_rule`
(
    `f_id`                       bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `f_strategy_id`              bigint(20)          NOT NULL DEFAULT '0' COMMENT '多币开关表主键',
    `f_monitor_token_symbol`     varchar(200)        NOT NULL DEFAULT '' COMMENT '监控币种',
    `f_monitor_token_address`    varchar(512)        NOT NULL DEFAULT '' COMMENT '监控币种地址',
    `f_comparable_token_symbol`  varchar(200)        NOT NULL DEFAULT '' COMMENT '比价币种',
    `f_comparable_token_address` varchar(512)        NOT NULL DEFAULT '' COMMENT '比价币种地址',
    `f_remove_type`              varchar(20)         NOT NULL DEFAULT 0 COMMENT '撤出方式（单币撤出;全量撤出;）',
    `f_remove_token_symbol`      varchar(200)        NOT NULL DEFAULT '' COMMENT '撤出币种',
    `f_remove_token_address`     varchar(512)        NOT NULL DEFAULT '' COMMENT '撤出币种地址',
    `f_threshold`                decimal(36, 18)     NOT NULL DEFAULT '0.000000000000000000' COMMENT '阈值',
    `f_remove_rate`              decimal(36, 18)     NOT NULL DEFAULT '0.000000000000000000' COMMENT '拆除比例',
    `f_trigger_info`             varchar(512)        NOT NULL DEFAULT '' COMMENT '触发时币种镜像信息',
    `f_remark`                   varchar(512)        NOT NULL DEFAULT '' COMMENT '备注',
    `f_execute_status`           varchar(50)         NOT NULL DEFAULT '' COMMENT '任务状态',
    `f_deleted`                  int(4)              NOT NULL DEFAULT '0' COMMENT '是否删除（0:未删除；1:已删除）',
    `f_creator_id`               bigint(20)          NOT NULL DEFAULT '0' COMMENT '创建人id',
    `f_creator_name`             varchar(50)         NOT NULL DEFAULT 'sys' COMMENT '创建人姓名',
    `f_created_time`             timestamp           NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `f_modifier_id`              bigint(20)          NOT NULL DEFAULT '0' COMMENT '修改人id',
    `f_modifier_name`            varchar(50)         NOT NULL DEFAULT 'sys' COMMENT '修改人姓名',
    `f_modified_time`            timestamp           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`f_id`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8mb4 COMMENT ='多币规则表';


CREATE TABLE `t_multi_lp_rule_item`
(
    `f_id`                bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `f_rule_id`           bigint(20)          NOT NULL COMMENT '多币策略表主键',
    `f_lp_detail_id`      bigint(20)          NOT NULL DEFAULT 0 COMMENT 'lp_detail_id',
    `f_lp_remove_task_no` varchar(512)        NOT NULL DEFAULT '' COMMENT '任务编号',
    `f_remove_rate`       decimal(36, 18)     NOT NULL DEFAULT '0.000000000000000000' COMMENT '拆除比例',
    `f_execute_time`      int(2)              NOT NULL DEFAULT 1 COMMENT 'lpDetailId执行次数',
    `f_remark`            varchar(512)        NOT NULL DEFAULT '' COMMENT '备注',
    `f_execute_status`    varchar(50)         NOT NULL DEFAULT '' COMMENT '任务状态',
    `f_creator_id`        bigint(20)          NOT NULL DEFAULT '0' COMMENT '创建人id',
    `f_creator_name`      varchar(50)         NOT NULL DEFAULT 'sys' COMMENT '创建人姓名',
    `f_created_time`      timestamp           NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `f_modifier_id`       bigint(20)          NOT NULL DEFAULT '0' COMMENT '修改人id',
    `f_modifier_name`     varchar(50)         NOT NULL DEFAULT 'sys' COMMENT '修改人姓名',
    `f_modified_time`     timestamp           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`f_id`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8mb4 COMMENT ='多币任务关联表';


