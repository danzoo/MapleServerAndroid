package constants.skills;

import java.util.HashMap;
import java.util.Map;

/**
 * Generated from mapping.txt by the shared-skill migration.
 * Each migrated short ID maps to the exact original job IDs that owned it.
 */
public final class SharedSkillIds {
    private static final Map<Integer, int[]> ENTRIES = new HashMap<>();

    static {
        ENTRIES.put(10000, new int[] { 110, 120 });  // 精准剑
        ENTRIES.put(10001, new int[] { 111, 121 });  // 魔力恢复
        ENTRIES.put(10002, new int[] { 111, 121 });  // 盾防精通
        ENTRIES.put(10003, new int[] { 110, 120 });  // 终极武装
        ENTRIES.put(10004, new int[] { 112, 122, 132 });  // 阿基里斯, 4th job
        ENTRIES.put(10005, new int[] { 112, 122 });  // 寒冰掌, 4th job
        ENTRIES.put(11001, new int[] { 112, 122, 132 });  // 磁石, 4th job
        ENTRIES.put(11002, new int[] { 112, 122, 132 });  // 稳如泰山, 4th job
        ENTRIES.put(11004, new int[] { 110, 120 });  // 快速剑
        ENTRIES.put(11006, new int[] { 112, 122, 132 });  // 突进, 4th job
        ENTRIES.put(11007, new int[] { 110, 120 });  // 伤害反击
        ENTRIES.put(11008, new int[] { 111, 121, 131 });  // 防御崩坏
        ENTRIES.put(20000, new int[] { 210, 220, 230 });  // 魔力吸收
        ENTRIES.put(20001, new int[] { 211, 221 });  // 魔力激化
        ENTRIES.put(21001, new int[] { 212, 222, 232 });  // 创世之破, 4th job
        ENTRIES.put(21002, new int[] { 210, 220 });  // 精神力
        ENTRIES.put(21003, new int[] { 210, 220, 230 });  // 快速移动
        ENTRIES.put(21004, new int[] { 212, 222, 232 });  // 魔法反击, 4th job
        ENTRIES.put(21005, new int[] { 210, 220 });  // 缓速术
        ENTRIES.put(21006, new int[] { 211, 221 });  // 封印术
        ENTRIES.put(21007, new int[] { 212, 222, 232 });  // 终极无限, 4th job
        ENTRIES.put(21008, new int[] { 211, 221 });  // 魔法狂暴
        ENTRIES.put(30000, new int[] { 311, 321 });  // 疾风步
        ENTRIES.put(30001, new int[] { 311, 321 });  // 贯穿箭
        ENTRIES.put(31002, new int[] { 311, 321 });  // 替身术
        ENTRIES.put(31003, new int[] { 312, 322 });  // 火眼晶晶, 4th job
        ENTRIES.put(31004, new int[] { 312, 322 });  // 飞龙冲击波, 4th job
        ENTRIES.put(31005, new int[] { 310, 320 });  // 无形箭
        ENTRIES.put(31006, new int[] { 320, 322 });  // 穿透箭, 4th job
        ENTRIES.put(31007, new int[] { 311, 321 });  // 箭扫射
        ENTRIES.put(40002, new int[] { 412, 422 });  // 假动作, 4th job
        ENTRIES.put(40003, new int[] { 410, 420 });  // 恢复术
        ENTRIES.put(40005, new int[] { 412, 422 });  // 武器用毒液, 4th job
        ENTRIES.put(41003, new int[] { 412, 422 });  // 挑衅, 4th job
        ENTRIES.put(41004, new int[] { 412, 422 });  // 忍者伏击, 4th job
        ENTRIES.put(41005, new int[] { 410, 420 });  // 轻功
        ENTRIES.put(66601, new int[] { 112, 122, 132, 212, 222, 232, 312, 322, 412, 422, 512, 522 });  // 冒险岛勇士, 4th job
        ENTRIES.put(66602, new int[] { 112, 122, 132, 212, 222, 232, 312, 322, 412, 422, 512, 522 });  // 勇士的意志, 4th job
    }

    private SharedSkillIds() {
    }

    public static boolean isShared(int id) {
        return (id >= 10000 && id <= 59999) || (id >= 66600 && id <= 66699);
    }

    public static int[] jobsFor(int id) {
        return ENTRIES.get(id);
    }

    public static boolean isForJob(int id, int job) {
        int[] jobs = ENTRIES.get(id);
        if (jobs == null) {
            return false;
        }
        for (int candidate : jobs) {
            if (candidate == job) {
                return true;
            }
        }
        return false;
    }

    public static boolean isFourthJob(int id) {
        int[] jobs = ENTRIES.get(id);
        if (jobs == null) {
            return false;
        }
        for (int job : jobs) {
            if (job % 10 == 2) {
                return true;
            }
        }
        return false;
    }

    public static int representativeJob(int id) {
        int[] jobs = ENTRIES.get(id);
        return jobs == null ? id / 10000 : jobs[0];
    }

    /** Job-tree check that also understands the migrated 5-digit shared IDs. */
    public static boolean canUse(int id, int job) {
        return isShared(id) ? isForJob(id, job) : id / 10000 == job;
    }
}
