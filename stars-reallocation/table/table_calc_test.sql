drop table IF EXISTS `t_strategy`;
create TABLE `t_strategy` (
    `f_id`         bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT 'id',
    `f_chain`      varchar(255)        NOT NULL COMMENT '链名称',
    `f_project`    varchar(255)        NOT NULL COMMENT '项目名称',
    `f_currency0`  varchar(255)        NOT NULL COMMENT '币种0',
    `f_currency1`  varchar(255) COMMENT '币种1',
    `f_enabled`    bool                         default false comment '是否开启',
    `f_created_at` timestamp           NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `f_updated_at` timestamp           NOT NULL DEFAULT CURRENT_TIMESTAMP ON update CURRENT_TIMESTAMP,
    PRIMARY KEY (`f_id`) /*T![clustered_index] CLUSTERED */
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin COMMENT ='投资策略表';


insert into t_strategy(f_chain, f_project, f_currency0, f_currency1, f_enabled)
values ('solana', 'radium', 'eth', 'usdc', true),
       ('solana', 'orca',   'eth', 'usdc', true),
       ('polygon', 'quickswap', 'eth', 'usdc', true),
       ('polygon', 'quickswap', 'eth', 'usdt', true),
       ('bsc', 'biswap', 'eth', 'usdt', true),
       ('bsc', 'biswap', 'btc', 'usdt', true),
       ('bsc', 'biswap', 'usdc','usdt', true),
       ('cronos', 'cronaswap', 'usdc',  'usdt', true),
       ('cronos', 'vvs', 'usdc','usdt', true);


drop table IF EXISTS `t_currency`;
create TABLE `t_currency` (
    `f_id`          bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT 'id',
    `f_name`        varchar(255)        NOT NULL COMMENT '名称',
    `f_cross_min`   decimal(20, 8) COMMENT '跨链的最小额度',
    `f_invest_min`  decimal(20, 8) COMMENT '投资的最小额度',
    `f_cross_scale` integer COMMENT '跨链的最小精度',
    `f_created_at`  timestamp           NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `f_updated_at`  timestamp           NOT NULL DEFAULT CURRENT_TIMESTAMP ON update CURRENT_TIMESTAMP,
    PRIMARY KEY (`f_id`) /*T![clustered_index] CLUSTERED */
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin COMMENT ='资产表';


insert into t_currency(f_name, f_cross_min, f_invest_min, f_cross_scale)
values ('btc', 0.001,0.0001, 3),
       ('eth', 0.01, 0.01, 2),
       ('usdt', 10, 1, 0),
       ('usdc', 10, 1, 0);


drop table IF EXISTS `t_token`;
create TABLE `t_token` (
    `f_id`           bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT 'id',
    `f_currency`     varchar(255)        NOT NULL COMMENT '币种',
    `f_chain`        varchar(255)        NOT NULL COMMENT '链',
    `f_symbol`       varchar(255)        NOT NULL COMMENT 'token symbol',
    `f_address`      varchar(255)        NOT NULL COMMENT 'token contract address',
    `f_decimal`      integer             NOT NULL COMMENT '精度',
    `f_cross_symbol` varchar(255) COMMENT 'cross bridge symbol',
    `f_created_at`   timestamp           NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `f_updated_at`   timestamp           NOT NULL DEFAULT CURRENT_TIMESTAMP ON update CURRENT_TIMESTAMP,
    PRIMARY KEY (`f_id`) /*T![clustered_index] CLUSTERED */
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin COMMENT ='币种表';

insert into t_token(f_currency, f_chain, f_symbol, f_address, f_decimal, f_cross_symbol)
values
       ('btc', 'bsc', 'BTCB', '0x7130d2a12b9bcbfae4f2634d864a1ee1ce3ead9c', 18, 'btc'),
       ('btc', 'polygon', 'WBTC', '0x1bfd67037b42cf73acf2047067bd4f2c47d9bfd6', 8, 'btc'),
       ('eth', 'bsc', 'ETH', '0x2170ed0880ac9a755fd29b2688956bd959f933f8', 18, 'eth'),
       ('eth', 'polygon', 'WETH', '0x7ceb23fd6bc0add59e62ac25578270cff1b9f619', 18, 'eth'),
       ('eth', 'solana', 'WEWETH', '7vfCXTUXx5WJV5JADk17DUJ4ksgau7utNKj4b963voxs', 18, 'eth'),
       ('usdc', 'solana', 'USDC', 'BXXkv6z8ykpG1yuvUDPgh732wzVHB69RnB9YgSYh3itW', 18, 'usdc'),
       ('usdt', 'bsc', 'USDT', '0x55d398326f99059ff775485246999027b3197955', 18, 'usdt'),
       ('usdt', 'polygon', 'USDT', '0xc2132d05d31c914a87c6611c10748aeb04b58e8f', 6, 'usdt'),
       ('usdc', 'polygon', 'USDC', '0x2791bca1f2de4661ed88a30c99a7a9449aa84174', 6, 'usdc');

