-- 创建数据库
DROP DATABASE IF EXISTS campus_share;
CREATE DATABASE campus_share CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE campus_share;

-- =====================================================
-- 1. 用户表
-- =====================================================
CREATE TABLE `user` (
                        `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
                        `username` varchar(50) NOT NULL COMMENT '用户名（唯一）',
                        `password_hash` varchar(255) NOT NULL COMMENT '加密后的密码',
                        `student_id` varchar(20) NOT NULL UNIQUE COMMENT '学工号（唯一）',
                        `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名（实名认证后更新）',
                        `nickname` varchar(50) NOT NULL COMMENT '昵称',
                        `avatar_url` varchar(500) DEFAULT NULL COMMENT '头像URL',
                        `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
                        `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
                        `college` varchar(100) DEFAULT NULL COMMENT '学院',
                        `major` varchar(100) DEFAULT NULL COMMENT '专业',
                        `grade` varchar(20) DEFAULT NULL COMMENT '年级',
                        `role` tinyint(1) NOT NULL DEFAULT 1 COMMENT '角色：1-普通用户，2-管理员',
                        `status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '状态：1-正常，2-冻结，3-注销',
                        `is_real_name_verified` tinyint(1) DEFAULT 0 COMMENT '是否实名认证：0-否，1-是',
                        `last_login_time` datetime DEFAULT NULL COMMENT '最后登录时间',
                        `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                        `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                        `deleted` tinyint(1) DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
                        PRIMARY KEY (`id`),
                        UNIQUE KEY `uk_username` (`username`),
                        UNIQUE KEY `uk_student_id` (`student_id`),
                        KEY `idx_phone` (`phone`),
                        KEY `idx_college` (`college`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- =====================================================
-- 2. 用户信用分表
-- =====================================================
CREATE TABLE `user_credit` (
                               `user_id` bigint(20) NOT NULL COMMENT '用户ID',
                               `current_score` int NOT NULL DEFAULT 100 COMMENT '当前信用分（范围0-100）',
                               `credit_level` varchar(10) NOT NULL DEFAULT '良好' COMMENT '信用等级：优秀/良好/中等/差',
                               `total_completed_orders` int DEFAULT 0 COMMENT '累计完成订单数',
                               `positive_reviews` int DEFAULT 0 COMMENT '好评数',
                               `neutral_reviews` int DEFAULT 0 COMMENT '中评数',
                               `negative_reviews` int DEFAULT 0 COMMENT '差评数',
                               `complaints_received` int DEFAULT 0 COMMENT '被投诉次数',
                               `late_returns` int DEFAULT 0 COMMENT '逾期归还次数',
                               `last_calculation_time` datetime DEFAULT NULL COMMENT '最后计算时间',
                               `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                               PRIMARY KEY (`user_id`),
                               CONSTRAINT `fk_credit_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信用分表';

-- =====================================================
-- 3. 用户账户表
-- =====================================================
CREATE TABLE `user_account` (
                                `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '账户ID',
                                `user_id` bigint(20) NOT NULL COMMENT '用户ID',
                                `available_balance` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '可用余额',
                                `frozen_balance` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '冻结余额（押金等）',
                                `total_recharge` decimal(10,2) DEFAULT 0.00 COMMENT '累计充值',
                                `total_withdraw` decimal(10,2) DEFAULT 0.00 COMMENT '累计提现',
                                `pay_password` varchar(255) DEFAULT NULL COMMENT '支付密码哈希',
                                `version` int DEFAULT 0 COMMENT '乐观锁版本号',
                                `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                PRIMARY KEY (`id`),
                                UNIQUE KEY `uk_user_id` (`user_id`),
                                CONSTRAINT `fk_account_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户虚拟账户表';

-- =====================================================
-- 4. 物品分类表
-- =====================================================
CREATE TABLE `category` (
                            `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '分类ID',
                            `name` varchar(50) NOT NULL COMMENT '分类名称',
                            `parent_id` bigint(20) DEFAULT NULL COMMENT '父分类ID',
                            `icon_url` varchar(500) DEFAULT NULL COMMENT '分类图标',
                            `sort_order` int DEFAULT 0 COMMENT '排序值',
                            `description` varchar(200) DEFAULT NULL COMMENT '分类描述',
                            `status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '状态：1-启用，0-停用',
                            `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                            PRIMARY KEY (`id`),
                            KEY `idx_parent_id` (`parent_id`),
                            CONSTRAINT `fk_category_parent` FOREIGN KEY (`parent_id`) REFERENCES `category` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物品分类表';

-- =====================================================
-- 5. 物品表
-- =====================================================
CREATE TABLE `item` (
                        `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '物品ID',
                        `owner_id` bigint(20) NOT NULL COMMENT '发布者ID',
                        `category_id` bigint(20) NOT NULL COMMENT '分类ID',
                        `title` varchar(100) NOT NULL COMMENT '物品标题',
                        `description` text COMMENT '物品详细描述',
                        `rental_type` tinyint(1) NOT NULL DEFAULT 1 COMMENT '租借类型：1-按天租，2-按周租，3-按月租，4-长期租',
                        `price_per_unit` decimal(8,2) NOT NULL COMMENT '单位价格（每天/每周/每月）',
                        `deposit` decimal(8,2) NOT NULL COMMENT '押金',
                        `min_rental_days` int DEFAULT 1 COMMENT '最短租借天数',
                        `max_rental_days` int DEFAULT NULL COMMENT '最长租借天数',
                        `location` varchar(200) NOT NULL COMMENT '取货地点',
                        `campus_area` varchar(50) DEFAULT NULL COMMENT '校区：高要/鼎湖',
                        `status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '状态：1-可租，2-租借中，3-已下架',
                        `view_count` int DEFAULT 0 COMMENT '浏览数',
                        `favorite_count` int DEFAULT 0 COMMENT '收藏数',
                        `condition_level` tinyint(1) DEFAULT 3 COMMENT '成色等级：1-全新，2-良好，3-一般，4-较差',
                        `is_verified` tinyint(1) DEFAULT 0 COMMENT '是否平台验证：0-否，1-是',
                        `verification_notes` varchar(500) DEFAULT NULL COMMENT '验证备注',
                        `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                        `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                        PRIMARY KEY (`id`),
                        KEY `idx_owner_status` (`owner_id`, `status`),
                        KEY `idx_category_status` (`category_id`, `status`),
                        KEY `idx_location` (`campus_area`, `location`(50)),
                        FULLTEXT KEY `ft_title_desc` (`title`, `description`),
                        CONSTRAINT `fk_item_owner` FOREIGN KEY (`owner_id`) REFERENCES `user` (`id`),
                        CONSTRAINT `fk_item_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物品信息表';

-- =====================================================
-- 6. 物品图片表
-- =====================================================
CREATE TABLE `item_image` (
                              `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '图片ID',
                              `item_id` bigint(20) NOT NULL COMMENT '物品ID',
                              `image_url` varchar(500) NOT NULL COMMENT '图片URL',
                              `thumbnail_url` varchar(500) DEFAULT NULL COMMENT '缩略图URL',
                              `is_main` tinyint(1) DEFAULT 0 COMMENT '是否主图：0-否，1-是',
                              `sort_order` int DEFAULT 0 COMMENT '排序值',
                              `upload_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
                              PRIMARY KEY (`id`),
                              KEY `idx_item_order` (`item_id`, `sort_order`),
                              CONSTRAINT `fk_image_item` FOREIGN KEY (`item_id`) REFERENCES `item` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物品图片表';

-- =====================================================
-- 7. 订单表
-- =====================================================
CREATE TABLE `order` (
                         `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '订单ID',
                         `order_no` varchar(32) NOT NULL UNIQUE COMMENT '订单编号（规则：YYYYMMDD+8位随机）',
                         `item_id` bigint(20) NOT NULL COMMENT '物品ID',
                         `renter_id` bigint(20) NOT NULL COMMENT '租借方ID',
                         `owner_id` bigint(20) NOT NULL COMMENT '物主ID',
                         `status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '订单状态：1-待确认，2-已确认，3-租借中，4-待归还，5-已完成，6-已取消，7-纠纷中',
                         `rental_type` tinyint(1) NOT NULL COMMENT '租借类型（冗余存储）',
                         `unit_price` decimal(8,2) NOT NULL COMMENT '单位价格（冗余存储）',
                         `deposit_amount` decimal(8,2) NOT NULL COMMENT '押金金额',
                         `rental_days` int NOT NULL COMMENT '租借天数',
                         `total_amount` decimal(10,2) NOT NULL COMMENT '总租金',
                         `start_date` date NOT NULL COMMENT '租借开始日期',
                         `end_date` date NOT NULL COMMENT '租借结束日期',
                         `actual_return_date` date DEFAULT NULL COMMENT '实际归还日期',
                         `renter_confirm_time` datetime DEFAULT NULL COMMENT '租借方确认收货时间',
                         `owner_confirm_time` datetime DEFAULT NULL COMMENT '物主确认归还时间',
                         `cancel_reason` varchar(200) DEFAULT NULL COMMENT '取消原因',
                         `cancel_time` datetime DEFAULT NULL COMMENT '取消时间',
                         `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                         `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                         PRIMARY KEY (`id`),
                         UNIQUE KEY `uk_order_no` (`order_no`),
                         KEY `idx_renter_status` (`renter_id`, `status`),
                         KEY `idx_owner_status` (`owner_id`, `status`),
                         KEY `idx_item_status` (`item_id`, `status`),
                         KEY `idx_create_time` (`create_time`),
                         CONSTRAINT `fk_order_item` FOREIGN KEY (`item_id`) REFERENCES `item` (`id`),
                         CONSTRAINT `fk_order_renter` FOREIGN KEY (`renter_id`) REFERENCES `user` (`id`),
                         CONSTRAINT `fk_order_owner` FOREIGN KEY (`owner_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- =====================================================
-- 8. 订单支付记录表
-- =====================================================
CREATE TABLE `order_payment` (
                                 `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '支付ID',
                                 `order_id` bigint(20) NOT NULL COMMENT '订单ID',
                                 `payment_type` tinyint(1) NOT NULL COMMENT '支付类型：1-押金冻结，2-租金支付，3-押金解冻，4-赔偿扣除，5-退款',
                                 `amount` decimal(10,2) NOT NULL COMMENT '金额',
                                 `payer_id` bigint(20) NOT NULL COMMENT '付款方ID',
                                 `payee_id` bigint(20) DEFAULT NULL COMMENT '收款方ID（可为空，如平台扣款）',
                                 `transaction_no` varchar(50) DEFAULT NULL COMMENT '交易流水号',
                                 `payment_status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '支付状态：1-待处理，2-成功，3-失败',
                                 `notes` varchar(200) DEFAULT NULL COMMENT '备注',
                                 `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                 `complete_time` datetime DEFAULT NULL COMMENT '完成时间',
                                 PRIMARY KEY (`id`),
                                 UNIQUE KEY `uk_transaction_no` (`transaction_no`),
                                 KEY `idx_order_type` (`order_id`, `payment_type`),
                                 KEY `idx_payer_time` (`payer_id`, `create_time`),
                                 CONSTRAINT `fk_payment_order` FOREIGN KEY (`order_id`) REFERENCES `order` (`id`),
                                 CONSTRAINT `fk_payment_payer` FOREIGN KEY (`payer_id`) REFERENCES `user` (`id`),
                                 CONSTRAINT `fk_payment_payee` FOREIGN KEY (`payee_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单支付记录表';

-- =====================================================
-- 9. 消息表
-- =====================================================
CREATE TABLE `message` (
                           `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '消息ID',
                           `sender_id` bigint(20) NOT NULL COMMENT '发送者ID',
                           `receiver_id` bigint(20) NOT NULL COMMENT '接收者ID',
                           `content` text NOT NULL COMMENT '消息内容',
                           `message_type` tinyint(1) NOT NULL DEFAULT 1 COMMENT '消息类型：1-普通消息，2-系统通知，3-订单提醒',
                           `related_order_id` bigint(20) DEFAULT NULL COMMENT '关联订单ID',
                           `is_read` tinyint(1) DEFAULT 0 COMMENT '是否已读：0-未读，1-已读',
                           `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
                           `send_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
                           PRIMARY KEY (`id`),
                           KEY `idx_sender_receiver` (`sender_id`, `receiver_id`),
                           KEY `idx_receiver_unread` (`receiver_id`, `is_read`),
                           KEY `idx_order` (`related_order_id`),
                           CONSTRAINT `fk_message_sender` FOREIGN KEY (`sender_id`) REFERENCES `user` (`id`),
                           CONSTRAINT `fk_message_receiver` FOREIGN KEY (`receiver_id`) REFERENCES `user` (`id`),
                           CONSTRAINT `fk_message_order` FOREIGN KEY (`related_order_id`) REFERENCES `order` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息表';

-- =====================================================
-- 10. 收藏表
-- =====================================================
CREATE TABLE `favorite` (
                            `user_id` bigint(20) NOT NULL COMMENT '用户ID',
                            `item_id` bigint(20) NOT NULL COMMENT '物品ID',
                            `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
                            PRIMARY KEY (`user_id`, `item_id`),
                            KEY `idx_item_favorites` (`item_id`, `create_time`),
                            CONSTRAINT `fk_favorite_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
                            CONSTRAINT `fk_favorite_item` FOREIGN KEY (`item_id`) REFERENCES `item` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏表';

-- =====================================================
-- 11. 举报表
-- =====================================================
CREATE TABLE `complaint` (
                             `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '举报ID',
                             `reporter_id` bigint(20) NOT NULL COMMENT '举报人ID',
                             `reported_user_id` bigint(20) NOT NULL COMMENT '被举报人ID',
                             `related_order_id` bigint(20) DEFAULT NULL COMMENT '关联订单ID',
                             `complaint_type` tinyint(1) NOT NULL COMMENT '举报类型：1-欺诈，2-物品不符，3-恶意违约，4-骚扰，5-其他',
                             `description` text NOT NULL COMMENT '举报描述',
                             `evidence_urls` json DEFAULT NULL COMMENT '证据图片URL数组',
                             `status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '处理状态：1-待处理，2-处理中，3-已处理，4-已驳回',
                             `handled_by` bigint(20) DEFAULT NULL COMMENT '处理人ID（管理员）',
                             `handling_result` varchar(500) DEFAULT NULL COMMENT '处理结果描述',
                             `punishment_type` tinyint(1) DEFAULT NULL COMMENT '处罚类型：1-警告，2-信用分扣除，3-账户冻结，4-永久封禁',
                             `punishment_details` json DEFAULT NULL COMMENT '处罚详情（如扣除分数、冻结天数等）',
                             `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                             `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                             PRIMARY KEY (`id`),
                             KEY `idx_reported_user` (`reported_user_id`, `status`),
                             KEY `idx_reporter_time` (`reporter_id`, `create_time`),
                             KEY `idx_order_id` (`related_order_id`),
                             CONSTRAINT `fk_complaint_reporter` FOREIGN KEY (`reporter_id`) REFERENCES `user` (`id`),
                             CONSTRAINT `fk_complaint_reported` FOREIGN KEY (`reported_user_id`) REFERENCES `user` (`id`),
                             CONSTRAINT `fk_complaint_order` FOREIGN KEY (`related_order_id`) REFERENCES `order` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='举报投诉表';

-- =====================================================
-- 12. 实名认证表
-- =====================================================
CREATE TABLE `real_name_auth` (
                                  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '认证记录ID',
                                  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
                                  `real_name` varchar(50) NOT NULL COMMENT '真实姓名',
                                  `id_card_number` varchar(20) NOT NULL COMMENT '身份证号',
                                  `id_card_front_url` varchar(500) NOT NULL COMMENT '身份证正面URL',
                                  `id_card_back_url` varchar(500) NOT NULL COMMENT '身份证反面URL',
                                  `student_card_url` varchar(500) NOT NULL COMMENT '学生证URL',
                                  `status` tinyint(1) NOT NULL DEFAULT 0 COMMENT '状态：0-待审核，1-通过，2-拒绝',
                                  `reject_reason` varchar(200) DEFAULT NULL COMMENT '拒绝原因',
                                  `handled_by` bigint(20) DEFAULT NULL COMMENT '处理人ID（管理员）',
                                  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
                                  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                  PRIMARY KEY (`id`),
                                  KEY `idx_user_id` (`user_id`),
                                  KEY `idx_status` (`status`),
                                  CONSTRAINT `fk_realname_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
                                  CONSTRAINT `fk_realname_handler` FOREIGN KEY (`handled_by`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实名认证申请表';

-- =====================================================
-- 13. 订单评价表
-- =====================================================
CREATE TABLE `order_evaluation` (
                                    `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '评价ID',
                                    `order_id` bigint(20) NOT NULL COMMENT '订单ID',
                                    `evaluator_id` bigint(20) NOT NULL COMMENT '评价人ID',
                                    `evaluated_id` bigint(20) NOT NULL COMMENT '被评价人ID',
                                    `rating` tinyint(1) NOT NULL COMMENT '评分 1-5',
                                    `content` varchar(500) DEFAULT NULL COMMENT '评语',
                                    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
                                    PRIMARY KEY (`id`),
                                    UNIQUE KEY `uk_order_evaluator` (`order_id`, `evaluator_id`),
                                    KEY `idx_evaluated` (`evaluated_id`),
                                    CONSTRAINT `fk_eval_order` FOREIGN KEY (`order_id`) REFERENCES `order` (`id`) ON DELETE CASCADE,
                                    CONSTRAINT `fk_eval_evaluator` FOREIGN KEY (`evaluator_id`) REFERENCES `user` (`id`),
                                    CONSTRAINT `fk_eval_evaluated` FOREIGN KEY (`evaluated_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单评价表';

-- =====================================================
-- 14. 账户交易流水表
-- =====================================================
CREATE TABLE `account_transaction` (
                                       `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '流水ID',
                                       `transaction_no` varchar(32) NOT NULL UNIQUE COMMENT '交易流水号',
                                       `user_id` bigint(20) NOT NULL COMMENT '用户ID',
                                       `type` tinyint(1) NOT NULL COMMENT '交易类型：1-充值，2-提现，3-租金支付，4-押金冻结，5-押金解冻，6-赔偿扣除，7-退款',
                                       `amount` decimal(10,2) NOT NULL COMMENT '交易金额',
                                       `before_balance` decimal(10,2) DEFAULT NULL COMMENT '交易前可用余额',
                                       `after_balance` decimal(10,2) NOT NULL COMMENT '交易后可用余额',
                                       `before_frozen` decimal(10,2) DEFAULT NULL COMMENT '交易前冻结余额',
                                       `after_frozen` decimal(10,2) NOT NULL COMMENT '交易后冻结余额',
                                       `related_order_id` bigint(20) DEFAULT NULL COMMENT '关联订单ID',
                                       `related_user_id` bigint(20) DEFAULT NULL COMMENT '关联用户ID（对方）',
                                       `status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '状态：1-处理中，2-成功，3-失败',
                                       `notes` varchar(200) DEFAULT NULL COMMENT '备注',
                                       `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                       `complete_time` datetime DEFAULT NULL COMMENT '完成时间',
                                       PRIMARY KEY (`id`),
                                       KEY `idx_user_id` (`user_id`),
                                       KEY `idx_order_id` (`related_order_id`),
                                       KEY `idx_transaction_no` (`transaction_no`),
                                       CONSTRAINT `fk_trans_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
                                       CONSTRAINT `fk_trans_order` FOREIGN KEY (`related_order_id`) REFERENCES `order` (`id`),
                                       CONSTRAINT `fk_trans_related_user` FOREIGN KEY (`related_user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='账户交易流水表';

-- =====================================================
-- 15. 系统配置表
-- =====================================================
CREATE TABLE `system_config` (
                                 `config_key` varchar(50) NOT NULL COMMENT '配置键',
                                 `config_value` text COMMENT '配置值',
                                 `config_type` varchar(20) DEFAULT 'string' COMMENT '配置类型：string/number/json/boolean',
                                 `description` varchar(200) DEFAULT NULL COMMENT '配置描述',
                                 `is_public` tinyint(1) DEFAULT 0 COMMENT '是否公开：0-否，1-是',
                                 `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                 PRIMARY KEY (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 初始化一些关键配置
INSERT INTO `system_config` VALUES
                                ('credit.score.initial', '100', 'number', '初始信用分', 1, NOW()),
                                ('credit.score.min', '0', 'number', '最低信用分', 1, NOW()),
                                ('credit.score.max', '100', 'number', '最高信用分', 1, NOW()),
                                ('deposit.freeze.days', '3', 'number', '押金解冻等待天数（订单完成后）', 1, NOW()),
                                ('max.rental.days.default', '30', 'number', '默认最长租借天数', 1, NOW()),
                                ('platform.commission.rate', '0.05', 'number', '平台佣金比例', 0, NOW());

ALTER TABLE campus_share.message MODIFY COLUMN sender_id BIGINT NULL;

ALTER TABLE campus_share.real_name_auth MODIFY COLUMN id_card_front_url VARCHAR(255) DEFAULT NULL, MODIFY COLUMN id_card_back_url VARCHAR(255) DEFAULT NULL, MODIFY COLUMN student_card_url VARCHAR(255) DEFAULT NULL;

ALTER TABLE real_name_auth MODIFY COLUMN id_card_front_url VARCHAR(255) DEFAULT NULL;
