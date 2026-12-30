CREATE TABLE IF NOT EXISTS equip_affix_affixes (
  id INTEGER NOT NULL PRIMARY KEY,
  affix_key TEXT NOT NULL UNIQUE,
  name TEXT NOT NULL,
  slots TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS equip_affix_bonuses (
  affix_id INTEGER NOT NULL,
  ordinal INTEGER NOT NULL,
  stat TEXT NOT NULL,
  min_value INTEGER NOT NULL,
  max_value INTEGER NOT NULL,
  PRIMARY KEY (affix_id, ordinal)
);
CREATE TABLE IF NOT EXISTS equip_affix_count_weights (
  affix_count INTEGER NOT NULL PRIMARY KEY,
  weight INTEGER NOT NULL
);
CREATE TABLE IF NOT EXISTS equip_affix_mob_count_weights (
  mob_id INTEGER NOT NULL,
  affix_count INTEGER NOT NULL,
  weight INTEGER NOT NULL,
  PRIMARY KEY (mob_id, affix_count)
);
CREATE TABLE IF NOT EXISTS equip_affix_mob_affix_weights (
  mob_id INTEGER NOT NULL,
  affix_id INTEGER NOT NULL,
  weight INTEGER NOT NULL,
  PRIMARY KEY (mob_id, affix_id)
);

INSERT INTO equip_affix_count_weights (affix_count, weight) VALUES (0, 15);
INSERT INTO equip_affix_count_weights (affix_count, weight) VALUES (1, 50);
INSERT INTO equip_affix_count_weights (affix_count, weight) VALUES (2, 25);
INSERT INTO equip_affix_count_weights (affix_count, weight) VALUES (3, 10);
INSERT INTO equip_affix_mob_count_weights (mob_id, affix_count, weight) VALUES (2220000, 0, 0);
INSERT INTO equip_affix_mob_count_weights (mob_id, affix_count, weight) VALUES (2220000, 1, 50);
INSERT INTO equip_affix_mob_count_weights (mob_id, affix_count, weight) VALUES (2220000, 2, 25);
INSERT INTO equip_affix_mob_count_weights (mob_id, affix_count, weight) VALUES (2220000, 3, 25);
INSERT INTO equip_affix_affixes (id, affix_key, name, slots) VALUES (10001, 'green_slime', '绿水灵的', '全部');
INSERT INTO equip_affix_bonuses (affix_id, ordinal, stat, min_value, max_value) VALUES (10001, 0, '跳跃力', 1, 5);
INSERT INTO equip_affix_affixes (id, affix_key, name, slots) VALUES (10002, 'red_snail', '红蜗牛的', '全部');
INSERT INTO equip_affix_bonuses (affix_id, ordinal, stat, min_value, max_value) VALUES (10002, 0, '最大HP', 50, 100);
INSERT INTO equip_affix_affixes (id, affix_key, name, slots) VALUES (10003, 'blue_snail', '蓝蜗牛的', '全部');
INSERT INTO equip_affix_bonuses (affix_id, ordinal, stat, min_value, max_value) VALUES (10003, 0, '最大MP', 20, 60);
INSERT INTO equip_affix_affixes (id, affix_key, name, slots) VALUES (10004, 'mushroom_boy', '蘑菇仔的', '全部');
INSERT INTO equip_affix_bonuses (affix_id, ordinal, stat, min_value, max_value) VALUES (10004, 0, '物理防御力', 2, 5);
INSERT INTO equip_affix_affixes (id, affix_key, name, slots) VALUES (10005, 'stump', '木妖的', '全部');
INSERT INTO equip_affix_bonuses (affix_id, ordinal, stat, min_value, max_value) VALUES (10005, 0, '物理防御力', 3, 8);
INSERT INTO equip_affix_affixes (id, affix_key, name, slots) VALUES (10006, 'dark_stump', '黑木妖的', '全部');
INSERT INTO equip_affix_bonuses (affix_id, ordinal, stat, min_value, max_value) VALUES (10006, 0, '物理防御力', 4, 10);
INSERT INTO equip_affix_affixes (id, affix_key, name, slots) VALUES (10007, 'spiky_mushroom', '刺蘑菇的', '全部');
INSERT INTO equip_affix_bonuses (affix_id, ordinal, stat, min_value, max_value) VALUES (10007, 0, '物理攻击力', 1, 3);
INSERT INTO equip_affix_affixes (id, affix_key, name, slots) VALUES (10008, 'flower_mushroom', '花蘑菇的', '全部');
INSERT INTO equip_affix_bonuses (affix_id, ordinal, stat, min_value, max_value) VALUES (10008, 0, '最大HP', 80, 150);
INSERT INTO equip_affix_affixes (id, affix_key, name, slots) VALUES (10009, 'blue_water_spirit', '蓝水灵的', '全部');
INSERT INTO equip_affix_bonuses (affix_id, ordinal, stat, min_value, max_value) VALUES (10009, 0, '庇护', 1, 10);
INSERT INTO equip_affix_affixes (id, affix_key, name, slots) VALUES (10010, 'blue_mushroom', '蓝蘑菇的', '全部');
INSERT INTO equip_affix_bonuses (affix_id, ordinal, stat, min_value, max_value) VALUES (10010, 0, '最大MP', 40, 100);
INSERT INTO equip_affix_affixes (id, affix_key, name, slots) VALUES (10011, 'green_snake', '青蛇的', '全部');
INSERT INTO equip_affix_bonuses (affix_id, ordinal, stat, min_value, max_value) VALUES (10011, 0, '敏捷', 1, 4);
INSERT INTO equip_affix_affixes (id, affix_key, name, slots) VALUES (10012, 'fire_cyclops', '火独眼兽的', '全部');
INSERT INTO equip_affix_bonuses (affix_id, ordinal, stat, min_value, max_value) VALUES (10012, 0, '物理攻击力', 2, 5);
INSERT INTO equip_affix_affixes (id, affix_key, name, slots) VALUES (10013, 'bat', '蝙蝠的', '全部、饰品');
INSERT INTO equip_affix_bonuses (affix_id, ordinal, stat, min_value, max_value) VALUES (10013, 0, '命中率', 2, 5);
INSERT INTO equip_affix_affixes (id, affix_key, name, slots) VALUES (10014, 'stone_ball', '石球的', '全部');
INSERT INTO equip_affix_bonuses (affix_id, ordinal, stat, min_value, max_value) VALUES (10014, 0, '物理防御力', 4, 8);
INSERT INTO equip_affix_affixes (id, affix_key, name, slots) VALUES (10015, 'three_eye_octopus', '三眼章鱼的', '全部');
INSERT INTO equip_affix_bonuses (affix_id, ordinal, stat, min_value, max_value) VALUES (10015, 0, '魔法攻击力', 2, 5);
INSERT INTO equip_affix_affixes (id, affix_key, name, slots) VALUES (10016, 'snow_spirit', '雪精灵的', '全部');
INSERT INTO equip_affix_bonuses (affix_id, ordinal, stat, min_value, max_value) VALUES (10016, 0, '魔法防御力', 3, 7);
INSERT INTO equip_affix_affixes (id, affix_key, name, slots) VALUES (10017, 'baby_red_lion', '幼红独角狮的', '全部');
INSERT INTO equip_affix_bonuses (affix_id, ordinal, stat, min_value, max_value) VALUES (10017, 0, '物理攻击力', 2, 6);
INSERT INTO equip_affix_affixes (id, affix_key, name, slots) VALUES (10018, 'crocodile', '鳄鱼的', '全部');
INSERT INTO equip_affix_bonuses (affix_id, ordinal, stat, min_value, max_value) VALUES (10018, 0, '物理防御力', 2, 5);
INSERT INTO equip_affix_affixes (id, affix_key, name, slots) VALUES (10019, 'clownfish', '独角小丑鱼的', '全部');
INSERT INTO equip_affix_bonuses (affix_id, ordinal, stat, min_value, max_value) VALUES (10019, 0, '幸运', 1, 4);
INSERT INTO equip_affix_affixes (id, affix_key, name, slots) VALUES (10020, 'martial_coach', '武术教练的', '全部');
INSERT INTO equip_affix_bonuses (affix_id, ordinal, stat, min_value, max_value) VALUES (10020, 0, '力量', 1, 4);
INSERT INTO equip_affix_affixes (id, affix_key, name, slots) VALUES (10021, 'helena', '赫丽娜的', '全部');
INSERT INTO equip_affix_bonuses (affix_id, ordinal, stat, min_value, max_value) VALUES (10021, 0, '敏捷', 1, 4);
INSERT INTO equip_affix_affixes (id, affix_key, name, slots) VALUES (10022, 'hans', '汉斯的', '全部');
INSERT INTO equip_affix_bonuses (affix_id, ordinal, stat, min_value, max_value) VALUES (10022, 0, '智力', 1, 4);
INSERT INTO equip_affix_affixes (id, affix_key, name, slots) VALUES (10023, 'dakelu', '达克鲁的', '全部');
INSERT INTO equip_affix_bonuses (affix_id, ordinal, stat, min_value, max_value) VALUES (10023, 0, '幸运', 1, 4);
INSERT INTO equip_affix_affixes (id, affix_key, name, slots) VALUES (10024, 'kyrin', '凯琳的', '全部');
INSERT INTO equip_affix_bonuses (affix_id, ordinal, stat, min_value, max_value) VALUES (10024, 0, '敏捷', 1, 2);
INSERT INTO equip_affix_bonuses (affix_id, ordinal, stat, min_value, max_value) VALUES (10024, 1, '力量', 1, 2);
