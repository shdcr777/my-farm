-- 种子类型字典 (仅当表中无数据时插入)
INSERT INTO t_seed_type (id, name) VALUES (1, '炫彩') ON CONFLICT (id) DO NOTHING;
INSERT INTO t_seed_type (id, name) VALUES (2, '金') ON CONFLICT (id) DO NOTHING;
INSERT INTO t_seed_type (id, name) VALUES (3, '银') ON CONFLICT (id) DO NOTHING;
INSERT INTO t_seed_type (id, name) VALUES (4, '铜') ON CONFLICT (id) DO NOTHING;
INSERT INTO t_seed_type (id, name) VALUES (5, '普通') ON CONFLICT (id) DO NOTHING;

-- 土地需求字典（仅4种：金/红/黑/黄）
-- 先修正已有的记录，再清理多余数据
INSERT INTO t_land_require (id, name) VALUES (1, '金土地') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name;
INSERT INTO t_land_require (id, name) VALUES (2, '红土地') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name;
INSERT INTO t_land_require (id, name) VALUES (3, '黑土地') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name;
INSERT INTO t_land_require (id, name) VALUES (4, '黄土地') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name;
-- 如有种子引用多余土地类型，先置空再删除
UPDATE t_seed SET land_require_id = NULL WHERE land_require_id NOT IN (1,2,3,4);
DELETE FROM t_land_require WHERE id NOT IN (1,2,3,4);
SELECT setval(pg_get_serial_sequence('t_land_require', 'id'), 4);

-- 作物状态字典（先清旧数据再插入）
DELETE FROM t_crop_status;
INSERT INTO t_crop_status (id, name) VALUES (1, '种子阶段');
INSERT INTO t_crop_status (id, name) VALUES (2, '生长阶段');
INSERT INTO t_crop_status (id, name) VALUES (3, '成熟阶段');
INSERT INTO t_crop_status (id, name) VALUES (4, '枯草期');

-- 重置序列，确保后续新增从5开始
SELECT setval(pg_get_serial_sequence('t_crop_status', 'id'), 4);
