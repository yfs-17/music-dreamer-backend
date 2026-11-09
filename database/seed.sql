-- ============================================================
-- Music Dreamer 开发用种子数据
-- 版本：v1.0
--
-- 用途：music.sql 只建表、不含数据，没有数据时首页/热门/搜索
--       只能返回空列表，联调看不出问题。本脚本灌入一批可直接播放的演示数据。
--
-- ⚠️ 会清空 t_singer / t_album / t_song / t_history 后再插入，
--    仅用于开发环境，不要在生产库执行。
--
-- 执行（在项目根目录，客户端必须显式指定 utf8mb4，否则中文会乱码）：
--   mysql -uroot -p --default-character-set=utf8mb4 < database/seed.sql
--
-- 音频与封面已上传到阿里云 OSS（bucket 已开公共读），
-- 地址直接使用 OSS 公网 URL；demo 音频为 SoundHelix 示例曲的约 50 秒片段，
-- 全部为纯音乐（占位音源无人声），lyric_text 保持 NULL，前端显示“纯音乐，请欣赏”。
-- ============================================================

SET NAMES utf8mb4;

-- ============================================================
-- 歌手（music_singer_db）
-- ============================================================
USE `music_singer_db`;

DELETE FROM `t_singer`;
ALTER TABLE `t_singer` AUTO_INCREMENT = 1;

INSERT INTO `t_singer`
(`id`, `user_id`, `singer_name`, `avatar_url`, `intro`, `region`, `follow_count`, `song_count`, `status`)
VALUES
(1, NULL, '星河乐队', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/5ba048b4561645fdaee0c49615240c81.jpg',
 '成立于北方的独立乐队，擅长用合成器铺陈夜晚的城市感。', '北京', 12800, 4, 1),
(2, NULL, '林晚', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/8b75edf2b1c7442f8a76672094ee2cd1.jpg',
 '民谣创作人，作品多取材于旧城生活与书信记忆。', '上海', 9650, 4, 1),
(3, NULL, 'Echo Park', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/d1d9766fb9e44dcda0cf82bc454a088f.jpg',
 '三人电子组合，音色明亮，节奏轻快。', '广州', 7420, 4, 1),
(4, NULL, '未签约歌手', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/9f06fa7008dc4e03a1bdec1a878db7d1.jpg',
 '用于验证下架状态的歌手。', NULL, 0, 0, 0);

-- ============================================================
-- 专辑 + 歌曲（music_music_db）
-- ============================================================
USE `music_music_db`;

DELETE FROM `t_history`;
DELETE FROM `t_banner`;
DELETE FROM `t_song`;
DELETE FROM `t_album`;
ALTER TABLE `t_album` AUTO_INCREMENT = 1;
ALTER TABLE `t_song` AUTO_INCREMENT = 1;
ALTER TABLE `t_history` AUTO_INCREMENT = 1;
ALTER TABLE `t_banner` AUTO_INCREMENT = 1;

INSERT INTO `t_album`
(`id`, `album_name`, `singer_id`, `singer_name`, `cover_url`, `intro`, `release_date`)
VALUES
(1, '夜航', 1, '星河乐队', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/fcd37391f0104c19b9631a1efa027b22.jpg',
 '一张关于夜间航行与城市灯火的专辑。', '2024-05-20'),
(2, '晚风信箱', 2, '林晚', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/3a3380213d534d2b99144136e56b723a.jpg',
 '收录了写给旧友与旧城的八封信。', '2023-11-02'),
(3, '回声公园', 3, 'Echo Park', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/8321d17ba98b45f19daa1908277f8371.jpg',
 '明亮、轻快，适合夏天傍晚散步时听。', '2025-03-15');

-- 歌曲 1-4 专辑《夜航》，5-8 专辑《晚风信箱》，9-12 专辑《回声公园》
INSERT INTO `t_song`
(`id`, `song_name`, `singer_id`, `singer_name`, `album_id`, `album_name`, `cover_url`,
 `audio_url`, `lyric_url`, `lyric_text`, `duration`, `tags`, `play_count`, `like_count`, `status`)
VALUES
(1, '夜航', 1, '星河乐队', 1, '夜航', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/fcd37391f0104c19b9631a1efa027b22.jpg',
 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/audio/2026/10/22/3c5093f4fba147d2b101180dce526e06.mp3', NULL,
 NULL, 50, '独立,夜晚,合成器', 15230, 860, 1),
(2, '灯塔', 1, '星河乐队', 1, '夜航', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/fcd37391f0104c19b9631a1efa027b22.jpg',
 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/audio/2026/10/22/2c5349df070f4f9da991de5d3d6270b6.mp3', NULL, NULL,
 50, '独立,治愈', 9820, 540, 1),
(3, '潮汐', 1, '星河乐队', 1, '夜航', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/fcd37391f0104c19b9631a1efa027b22.jpg',
 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/audio/2026/10/22/f9cd3c3bd0014defab50a57ca21b8399.mp3', NULL, NULL,
 50, '独立,纯音乐', 7310, 402, 1),
(4, '无人码头', 1, '星河乐队', 1, '夜航', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/fcd37391f0104c19b9631a1efa027b22.jpg',
 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/audio/2026/10/22/5b978287b67a46f3961adde46aa8c865.mp3', NULL, NULL,
 50, '独立,低吟', 5210, 311, 1),
(5, '晚风信箱', 2, '林晚', 2, '晚风信箱', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/3a3380213d534d2b99144136e56b723a.jpg',
 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/audio/2026/10/22/e8469f71f3db411f9018d815605b38c4.mp3', NULL,
 NULL, 50, '民谣,城市', 18450, 1230, 1),
(6, '纸飞机', 2, '林晚', 2, '晚风信箱', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/3a3380213d534d2b99144136e56b723a.jpg',
 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/audio/2026/10/22/8b9c5662664844758365ee685256113f.mp3', NULL, NULL,
 50, '民谣,校园', 11200, 780, 1),
(7, '旧城', 2, '林晚', 2, '晚风信箱', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/3a3380213d534d2b99144136e56b723a.jpg',
 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/audio/2026/10/22/ff82358095e14c6ebc20753e24f1559b.mp3', NULL, NULL,
 50, '民谣,怀旧', 8640, 512, 1),
(8, '月光邮差', 2, '林晚', 2, '晚风信箱', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/3a3380213d534d2b99144136e56b723a.jpg',
 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/audio/2026/10/22/81eec5fc2b5b4657b0b4c2ad2f94a94a.mp3', NULL, NULL,
 50, '民谣,夜晚', 6790, 430, 1),
(9, '回声公园', 3, 'Echo Park', 3, '回声公园', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/8321d17ba98b45f19daa1908277f8371.jpg',
 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/audio/2026/10/22/3c5093f4fba147d2b101180dce526e06.mp3', NULL,
 NULL, 50, '电子,轻快', 21800, 1560, 1),
(10, '逆行列车', 3, 'Echo Park', 3, '回声公园', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/8321d17ba98b45f19daa1908277f8371.jpg',
 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/audio/2026/10/22/2c5349df070f4f9da991de5d3d6270b6.mp3', NULL, NULL,
 50, '电子,节奏', 13400, 920, 1),
(11, '夏日限时', 3, 'Echo Park', 3, '回声公园', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/8321d17ba98b45f19daa1908277f8371.jpg',
 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/audio/2026/10/22/f9cd3c3bd0014defab50a57ca21b8399.mp3', NULL, NULL,
 50, '电子,夏天', 10500, 690, 1),
-- 下架歌曲：用于验证 /music/song/{id} 与列表过滤逻辑
(12, '下架的Demo', 3, 'Echo Park', 3, '回声公园', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/8321d17ba98b45f19daa1908277f8371.jpg',
 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/audio/2026/10/22/5b978287b67a46f3961adde46aa8c865.mp3', NULL, NULL,
 50, 'Demo', 1, 0, 0);

-- 首页推荐位：指向歌单 / 歌曲 / 专辑 / 歌手
INSERT INTO `t_banner`
(`id`, `title`, `subtitle`, `image_url`, `target_type`, `target_id`, `sort`, `status`)
VALUES
(1, '夏日通勤', '通勤路上听点轻快的', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/2d58d2f7215948d4b599b0de2e015824.jpg', 2, 2, 1, 1),
(2, '回声公园', 'Echo Park 热门单曲', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/8321d17ba98b45f19daa1908277f8371.jpg', 1, 9, 2, 1),
(3, '夜航', '一张关于夜间航行与城市灯火的专辑', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/fcd37391f0104c19b9631a1efa027b22.jpg', 4, 1, 3, 1),
(4, '林晚', '民谣创作人，唱给旧城与旧友', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/8b75edf2b1c7442f8a76672094ee2cd1.jpg', 3, 2, 4, 1);

-- ============================================================
-- 歌单（music_list_db）
-- 歌曲信息冗余存储，播放歌单时无需跨服务查询
-- ============================================================
USE `music_list_db`;

DELETE FROM `t_playlist_song`;
DELETE FROM `t_playlist`;
ALTER TABLE `t_playlist` AUTO_INCREMENT = 1;
ALTER TABLE `t_playlist_song` AUTO_INCREMENT = 1;

INSERT INTO `t_playlist`
(`id`, `user_id`, `creator_nickname`, `title`, `cover_url`, `description`,
 `song_count`, `play_count`, `like_count`, `is_public`)
VALUES
(1, 2, '林晚', '深夜电台', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/81664c2bad2549c9b1430a4416c3a25a.jpg',
 '适合深夜循环的三首歌，音量调小一点。', 3, 8600, 320, 1),
(2, 2, '林晚', '夏日通勤', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/2d58d2f7215948d4b599b0de2e015824.jpg',
 '明亮的电子与轻快节奏，适合夏天上班路上。', 3, 12400, 510, 1),
(3, 1, '星河乐队', '民谣收藏夹', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/68f17354ea434259b3218ccd9be5b167.jpg',
 '写给旧城和晚风的歌。', 4, 5200, 210, 1),
-- 私密歌单：用于验证只有创建者可见
(4, 2, '林晚', '私密草稿', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/3bc2ed2866944164879cf4250b3b5156.jpg',
 '仅自己可见。', 1, 0, 0, 0);

INSERT INTO `t_playlist_song`
(`playlist_id`, `song_id`, `song_name`, `singer_name`, `cover_url`, `audio_url`, `duration`, `sort`)
VALUES
(1, 1, '夜航', '星河乐队', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/fcd37391f0104c19b9631a1efa027b22.jpg',
 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/audio/2026/10/22/3c5093f4fba147d2b101180dce526e06.mp3', 50, 1),
(1, 2, '灯塔', '星河乐队', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/fcd37391f0104c19b9631a1efa027b22.jpg',
 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/audio/2026/10/22/2c5349df070f4f9da991de5d3d6270b6.mp3', 50, 2),
(1, 5, '晚风信箱', '林晚', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/3a3380213d534d2b99144136e56b723a.jpg',
 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/audio/2026/10/22/e8469f71f3db411f9018d815605b38c4.mp3', 50, 3),
(2, 9, '回声公园', 'Echo Park', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/8321d17ba98b45f19daa1908277f8371.jpg',
 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/audio/2026/10/22/3c5093f4fba147d2b101180dce526e06.mp3', 50, 1),
(2, 10, '逆行列车', 'Echo Park', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/8321d17ba98b45f19daa1908277f8371.jpg',
 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/audio/2026/10/22/2c5349df070f4f9da991de5d3d6270b6.mp3', 50, 2),
(2, 11, '夏日限时', 'Echo Park', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/8321d17ba98b45f19daa1908277f8371.jpg',
 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/audio/2026/10/22/f9cd3c3bd0014defab50a57ca21b8399.mp3', 50, 3),
(3, 5, '晚风信箱', '林晚', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/3a3380213d534d2b99144136e56b723a.jpg',
 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/audio/2026/10/22/e8469f71f3db411f9018d815605b38c4.mp3', 50, 1),
(3, 6, '纸飞机', '林晚', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/3a3380213d534d2b99144136e56b723a.jpg',
 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/audio/2026/10/22/8b9c5662664844758365ee685256113f.mp3', 50, 2),
(3, 7, '旧城', '林晚', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/3a3380213d534d2b99144136e56b723a.jpg',
 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/audio/2026/10/22/ff82358095e14c6ebc20753e24f1559b.mp3', 50, 3),
(3, 8, '月光邮差', '林晚', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/3a3380213d534d2b99144136e56b723a.jpg',
 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/audio/2026/10/22/81eec5fc2b5b4657b0b4c2ad2f94a94a.mp3', 50, 4),
(4, 1, '夜航', '星河乐队', 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/cover/2026/10/22/fcd37391f0104c19b9631a1efa027b22.jpg',
 'https://music-test111.oss-cn-beijing.aliyuncs.com/music/audio/2026/10/22/3c5093f4fba147d2b101180dce526e06.mp3', 50, 1);

-- ============================================================
-- 消息（music_msg_db）
-- user_id=2 对应联调测试账号 testlogin02；生产环境由业务动作写入
-- ============================================================
USE `music_msg_db`;

DELETE FROM `t_message`;
ALTER TABLE `t_message` AUTO_INCREMENT = 1;

INSERT INTO `t_message` (`user_id`, `title`, `content`, `type`, `is_read`)
VALUES
(2, '欢迎使用音乐纯享', '登录成功。在这里可以创建歌单、收藏喜欢的歌曲。', 1, 0),
(2, '你收藏的歌曲更新了', '《晚风信箱》的歌手发布了新作品，去听听吧。', 3, 0),
(2, '歌曲审核通过', '你提交的歌曲已通过审核并上架。', 2, 1),
(1, '系统维护通知', '今晚 23:00 起进行例行维护，预计持续 30 分钟。', 1, 0);

-- ============================================================
-- 公告（music_admin_db）
-- ============================================================
USE `music_admin_db`;

DELETE FROM `t_notice`;
ALTER TABLE `t_notice` AUTO_INCREMENT = 1;

INSERT INTO `t_notice` (`admin_id`, `admin_name`, `title`, `content`, `status`)
VALUES
(1, '管理员', '音乐纯享 v0.1 上线',
 '首页推荐、搜索、歌单与收藏功能已开放。欢迎反馈问题。', 1),
(1, '管理员', '社区规范更新',
 '请勿上传侵犯版权的内容。歌单标题与描述需遵守社区规范。', 1),
(1, '管理员', '草稿公告（不应出现在前台）',
 '这条公告尚未发布，用于验证前台只返回已发布公告。', 0);

-- ============================================================
-- 完成
-- ============================================================
SELECT 'Seed 数据导入完成：4 位歌手（1 下架）、3 张专辑、12 首歌曲（1 下架）、4 个歌单（1 私密）、4 条消息、3 条公告（1 草稿）' AS message;
