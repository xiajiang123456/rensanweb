-- ============================================================
-- 忍者必须死3 视频教学库 - 数据库初始化脚本
-- 适用于 MySQL 8.0+，字符集 utf8mb4
-- 说明：用户账号由后端启动时的 DataInitializer 自动写入（BCrypt 加密）
-- ============================================================

CREATE TABLE IF NOT EXISTS sys_user (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username     VARCHAR(64)  NOT NULL COMMENT '登录账号',
    password     VARCHAR(255) NOT NULL COMMENT '密码（BCrypt）',
    nickname     VARCHAR(64)  DEFAULT NULL COMMENT '昵称',
    role         VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT '角色：ADMIN / USER',
    avatar       VARCHAR(255) DEFAULT NULL COMMENT '头像',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

CREATE TABLE IF NOT EXISTS category (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name         VARCHAR(64)  NOT NULL COMMENT '分类名称',
    description  VARCHAR(255) DEFAULT NULL COMMENT '分类描述',
    icon         VARCHAR(32)  DEFAULT NULL COMMENT '图标（emoji）',
    sort         INT          NOT NULL DEFAULT 0 COMMENT '排序值，越小越靠前',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='视频分类表';

CREATE TABLE IF NOT EXISTS video (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    title        VARCHAR(200) NOT NULL COMMENT '视频标题',
    description  VARCHAR(1000) DEFAULT NULL COMMENT '简介',
    video_url    VARCHAR(500) NOT NULL COMMENT '视频地址：B站 iframe 链接或 mp4 地址',
    cover_url    VARCHAR(500) DEFAULT NULL COMMENT '封面地址（可留空，前端自动用占位图）',
    category_id  BIGINT       NOT NULL COMMENT '分类ID',
    boss_name    VARCHAR(100) DEFAULT NULL COMMENT '关卡 / Boss 名称，便于精准检索',
    difficulty   VARCHAR(20)  NOT NULL DEFAULT '入门' COMMENT '难度：入门 / 进阶 / 高难',
    duration     VARCHAR(32)  DEFAULT NULL COMMENT '时长，例如 08:32',
    tags         VARCHAR(255) DEFAULT NULL COMMENT '标签，逗号分隔',
    view_count   BIGINT       NOT NULL DEFAULT 0 COMMENT '播放量',
    like_count   BIGINT       NOT NULL DEFAULT 0 COMMENT '点赞数',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1上架 0下架',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_video_category (category_id),
    KEY idx_video_boss (boss_name),
    KEY idx_video_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教学视频表';

-- ---------------------------- 分类初始数据 ----------------------------
INSERT INTO category (id, name, description, icon, sort) VALUES
(1, '团本攻略', '家族团本、Boss 机制讲解与速通流程', '⚔️', 1),
(2, '无伤挑战', '零伤害通关、走位与闪避细节拆解', '🛡️', 2),
(3, '忍者试炼', '试炼塔分层打法与阵容推荐', '🔥', 3),
(4, '竞技场', '排位上分、连招与反打思路', '🏆', 4),
(5, '新手入门', '基础操作、角色养成与资源规划', '🌱', 5)
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- ---------------------------- 视频示例数据 ----------------------------
-- video_url 使用 B站官方播放器 iframe 地址演示，BV 号为占位示例，可自行替换
INSERT INTO video (id, title, description, video_url, cover_url, category_id, boss_name, difficulty, duration, tags, view_count, like_count, status) VALUES
(1, '雷王寺·困难团本 全流程速通教学', '从开场到 Boss 三阶段，逐帧讲解技能释放时机与站位，附阵容推荐。', 'https://player.bilibili.com/player.html?bvid=BV1GJ411x7h7&page=1&high_quality=1', '', 1, '雷王寺', '进阶', '12:36', '团本,速通,雷王寺', 12800, 962, 1),
(2, '血影 Boss 无伤通关：走位拆解', '全程不吃伤害，重点讲解二阶段十字斩的安全区判断。', 'https://player.bilibili.com/player.html?bvid=BV1xx411c7mD&page=1&high_quality=1', '', 2, '血影', '高难', '09:18', '无伤,血影,走位', 24600, 2310, 1),
(3, '忍者试炼第 15 层低配通关', '不依赖高阶式神，用基础角色搭配实现稳定过关。', 'https://player.bilibili.com/player.html?bvid=BV17x411w7KC&page=1&high_quality=1', '', 3, '试炼塔15层', '进阶', '10:05', '试炼,低配,通关', 8900, 640, 1),
(4, '竞技场新手上分：三套万金油阵容', '适合赛季初冲分，含连招顺序与替身术使用时机。', 'https://player.bilibili.com/player.html?bvid=BV1QZ4y1a7bE&page=1&high_quality=1', '', 4, '竞技场', '入门', '07:42', '竞技场,上分,阵容', 15600, 1180, 1),
(5, '零基础入门：操作设置与基础连跳', '新手必看，讲清二段跳、滑铲与忍术衔接的基本逻辑。', 'https://player.bilibili.com/player.html?bvid=BV1bW411n7fA&page=1&high_quality=1', '', 5, '新手教学', '入门', '06:20', '新手,基础,操作', 31200, 2870, 1),
(6, '狂鲨海域团本：机制全解析', '鲨鱼冲撞与漩涡机制的规避路线，团队分工建议。', 'https://player.bilibili.com/player.html?bvid=BV1Tt411q7uS&page=1&high_quality=1', '', 1, '狂鲨', '高难', '14:11', '团本,狂鲨,机制', 7600, 520, 1),
(7, '风空·隼白 无伤演示（含慢放）', '关键帧慢放解析，教你读懂起手动作。', 'https://player.bilibili.com/player.html?bvid=BV1Gx411A7hK&page=1&high_quality=1', '', 2, '隼白', '高难', '08:55', '无伤,隼白,慢放', 19800, 1740, 1),
(8, '试炼塔前 10 层速刷路线', '每日资源本高效路线，节省一半时间。', 'https://player.bilibili.com/player.html?bvid=BV1Yq4y1b7dL&page=1&high_quality=1', '', 3, '试炼塔', '入门', '05:48', '试炼,速刷,日常', 11200, 830, 1),
(9, '竞技场反打思路：替身术的博弈', '高阶对局常见心理战与反打窗口讲解。', 'https://player.bilibili.com/player.html?bvid=BV1pK4y1C7vR&page=1&high_quality=1', '', 4, '竞技场', '高难', '11:27', '竞技场,替身术,反打', 6800, 470, 1),
(10, '角色养成优先级与资源分配', '平民玩家的资源规划路线，避免走弯路。', 'https://player.bilibili.com/player.html?bvid=BV1nC411p7dM&page=1&high_quality=1', '', 5, '养成', '入门', '09:03', '养成,资源,平民', 22100, 1960, 1),
(11, '家族战团队协作： Boss 输出窗口', '队伍站位与忍术释放顺序，最大化输出效率。', 'https://player.bilibili.com/player.html?bvid=BV1dF411s7fN&page=1&high_quality=1', '', 1, '家族战', '进阶', '13:40', '家族战,团本,协作', 5400, 390, 1),
(12, '无伤挑战通用思路：预判与节奏', '不针对单一关卡，讲通用的无伤打法框架。', 'https://player.bilibili.com/player.html?bvid=BV1eS411y7gP&page=1&high_quality=1', '', 2, '通用', '进阶', '10:52', '无伤,思路,节奏', 14300, 1250, 1)
ON DUPLICATE KEY UPDATE title = VALUES(title);

-- 自增 ID 对齐（避免新增记录从 1 开始覆盖示例数据）
ALTER TABLE category AUTO_INCREMENT = 100;
ALTER TABLE video AUTO_INCREMENT = 100;
