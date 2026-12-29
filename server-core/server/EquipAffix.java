package server;

import client.inventory.Equip;
import constants.inventory.ItemConstants;
import tools.Randomizer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public final class EquipAffix {
    public enum Source {
        MONSTER, NPC
    }

    public enum Slot {
        WEAPON, ARMOR, ACCESSORY
    }

    public static final class Bonus {
        private final Equip.StatUpgrade stat;
        private final int min;
        private final int max;

        private Bonus(Equip.StatUpgrade stat, int min, int max) {
            this.stat = stat;
            this.min = min;
            this.max = max;
        }

        public Equip.StatUpgrade getStat() {
            return stat;
        }

        public int getMin() {
            return min;
        }

        public int getMax() {
            return max;
        }
    }

    private static final EnumSet<Slot> ALL_SLOTS = EnumSet.allOf(Slot.class);
    private static final EnumSet<Slot> WEAPON_ONLY = EnumSet.of(Slot.WEAPON);
    private static final EnumSet<Slot> ARMOR_ONLY = EnumSet.of(Slot.ARMOR);
    private static final EnumSet<Slot> ARMOR_OR_ACCESSORY = EnumSet.of(Slot.ARMOR, Slot.ACCESSORY);
    private static final EnumSet<Slot> WEAPON_OR_ACCESSORY = EnumSet.of(Slot.WEAPON, Slot.ACCESSORY);

    private static final List<EquipAffix> AFFIXES = List.of(
            monster(1, "green_slime", "绿水灵的", 210100, WEAPON_ONLY, bonus(Equip.StatUpgrade.incJump, 1, 5)),
            monster(2, "red_snail", "红蜗牛的", 130101, ARMOR_OR_ACCESSORY, bonus(Equip.StatUpgrade.incMHP, 50, 100)),
            monster(3, "blue_snail", "蓝蜗牛的", 100101, ARMOR_OR_ACCESSORY, bonus(Equip.StatUpgrade.incMMP, 20, 60)),
            monster(4, "mushroom_boy", "蘑菇仔的", 120100, ARMOR_ONLY, bonus(Equip.StatUpgrade.incPDD, 2, 5)),
            monster(5, "stump", "木妖的", 130100, ARMOR_ONLY, bonus(Equip.StatUpgrade.incPDD, 3, 8)),
            monster(6, "dark_stump", "黑木妖的", 1110101, ARMOR_ONLY, bonus(Equip.StatUpgrade.incPDD, 4, 10)),
            monster(7, "spiky_mushroom", "刺蘑菇的", 2110200, WEAPON_ONLY, bonus(Equip.StatUpgrade.incPAD, 1, 3)),
            monster(8, "flower_mushroom", "花蘑菇的", 1210102, ARMOR_ONLY, bonus(Equip.StatUpgrade.incMHP, 80, 150)),
            monster(9, "blue_water_spirit", "蓝水灵的", 1210103, ARMOR_ONLY, bonus(Equip.StatUpgrade.incMDD, 3, 8)),
            monster(10, "blue_mushroom", "蓝蘑菇的", 2220100, ARMOR_OR_ACCESSORY, bonus(Equip.StatUpgrade.incMMP, 40, 100)),
            monster(11, "green_snake", "青蛇的", 2130103, ALL_SLOTS, bonus(Equip.StatUpgrade.incDEX, 1, 4)),
            monster(12, "fire_cyclops", "火独眼兽的", 2230100, WEAPON_ONLY, bonus(Equip.StatUpgrade.incPAD, 2, 5)),
            monster(13, "bat", "蝙蝠的", 2300100, WEAPON_OR_ACCESSORY, bonus(Equip.StatUpgrade.incACC, 2, 5)),
            monster(14, "stone_ball", "石球的", 3000000, ARMOR_ONLY, bonus(Equip.StatUpgrade.incPDD, 4, 8)),
            monster(15, "three_eye_octopus", "三眼章鱼的", 1120100, WEAPON_ONLY, bonus(Equip.StatUpgrade.incMAD, 2, 5)),
            monster(16, "snow_spirit", "雪精灵的", 100130, ARMOR_ONLY, bonus(Equip.StatUpgrade.incMDD, 3, 7)),
            monster(17, "baby_red_lion", "幼红独角狮的", 3210200, WEAPON_ONLY, bonus(Equip.StatUpgrade.incPAD, 2, 6)),
            monster(18, "crocodile", "鳄鱼的", 3110100, ARMOR_ONLY, bonus(Equip.StatUpgrade.incPDD, 2, 5)),
            monster(19, "clownfish", "独角小丑鱼的", 2230107, ALL_SLOTS, bonus(Equip.StatUpgrade.incLUK, 1, 4)),
            npc(20, "martial_coach", "武术教练的", 10202, ALL_SLOTS, bonus(Equip.StatUpgrade.incSTR, 1, 4)),
            npc(21, "helena", "赫丽娜的", 10200, ALL_SLOTS, bonus(Equip.StatUpgrade.incDEX, 1, 4)),
            npc(22, "hans", "汉斯的", 10201, ALL_SLOTS, bonus(Equip.StatUpgrade.incINT, 1, 4)),
            npc(23, "dakelu", "达克鲁的", 10203, ALL_SLOTS, bonus(Equip.StatUpgrade.incLUK, 1, 4)),
            npc(24, "chabuduo_doctor", "差不多医生的", 1012001, ARMOR_OR_ACCESSORY,
                    bonus(Equip.StatUpgrade.incMHP, 50, 120),
                    bonus(Equip.StatUpgrade.incMMP, 20, 50))
    );

    private final int id;
    private final String key;
    private final String name;
    private final Source source;
    private final int sourceId;
    private final EnumSet<Slot> slots;
    private final List<Bonus> bonuses;

    private EquipAffix(int id, String key, String name, Source source, int sourceId, Set<Slot> slots, Bonus... bonuses) {
        this.id = id;
        this.key = key;
        this.name = name;
        this.source = source;
        this.sourceId = sourceId;
        this.slots = EnumSet.copyOf(slots);
        this.bonuses = List.of(bonuses);
    }

    private static Bonus bonus(Equip.StatUpgrade stat, int min, int max) {
        return new Bonus(stat, min, max);
    }

    private static EquipAffix monster(int id, String key, String name, int sourceId, Set<Slot> slots, Bonus... bonuses) {
        return new EquipAffix(id, key, name, Source.MONSTER, sourceId, slots, bonuses);
    }

    private static EquipAffix npc(int id, String key, String name, int sourceId, Set<Slot> slots, Bonus... bonuses) {
        return new EquipAffix(id, key, name, Source.NPC, sourceId, slots, bonuses);
    }

    public static List<EquipAffix> all() {
        return AFFIXES;
    }

    public static EquipAffix byId(int id) {
        for (EquipAffix affix : AFFIXES) {
            if (affix.id == id) {
                return affix;
            }
        }
        return null;
    }

    public static EnumSet<Slot> slotsOf(int itemId) {
        if (ItemConstants.isWeapon(itemId)) {
            return EnumSet.of(Slot.WEAPON);
        }

        int type = itemId / 10000;
        if (type == 190 || type == 191) {
            return EnumSet.noneOf(Slot.class);
        }

        if (type == 101 || type == 102 || type == 103 || (type >= 111 && type <= 115)) {
            return EnumSet.of(Slot.ACCESSORY);
        }

        return EnumSet.of(Slot.ARMOR);
    }

    public static List<EquipAffix> candidatesFor(int itemId) {
        return candidatesFor(itemId, Collections.emptySet());
    }

    public static List<EquipAffix> candidatesFor(int itemId, Collection<Integer> excludedIds) {
        EnumSet<Slot> slots = slotsOf(itemId);
        if (slots.isEmpty()) {
            return Collections.emptyList();
        }

        List<EquipAffix> candidates = new ArrayList<>();
        for (EquipAffix affix : AFFIXES) {
            if (!excludedIds.contains(affix.id) && !Collections.disjoint(affix.slots, slots)) {
                candidates.add(affix);
            }
        }
        return candidates;
    }

    public static EquipAffix applyRandom(Equip equip) {
        List<EquipAffix> candidates = candidatesFor(equip.getItemId(), equip.getAffixIds());
        if (candidates.isEmpty()) {
            return null;
        }

        EquipAffix affix = candidates.get(Randomizer.nextInt(candidates.size()));
        affix.applyTo(equip);
        return affix;
    }

    public void applyTo(Equip equip) {
        StringBuilder rolledValues = new StringBuilder();
        for (Bonus bonus : bonuses) {
            int value = Randomizer.rand(bonus.min, bonus.max);
            addStat(equip, bonus.stat, value);
            if (rolledValues.length() > 0) {
                rolledValues.append(',');
            }
            rolledValues.append(value);
        }
        equip.addAffix(id, rolledValues.toString());
    }

    private static void addStat(Equip equip, Equip.StatUpgrade stat, int amount) {
        switch (stat) {
            case incSTR -> equip.setStr(plus(equip.getStr(), amount));
            case incDEX -> equip.setDex(plus(equip.getDex(), amount));
            case incINT -> equip.setInt(plus(equip.getInt(), amount));
            case incLUK -> equip.setLuk(plus(equip.getLuk(), amount));
            case incMHP -> equip.setHp(plus(equip.getHp(), amount));
            case incMMP -> equip.setMp(plus(equip.getMp(), amount));
            case incPAD -> equip.setWatk(plus(equip.getWatk(), amount));
            case incMAD -> equip.setMatk(plus(equip.getMatk(), amount));
            case incPDD -> equip.setWdef(plus(equip.getWdef(), amount));
            case incMDD -> equip.setMdef(plus(equip.getMdef(), amount));
            case incACC -> equip.setAcc(plus(equip.getAcc(), amount));
            case incEVA -> equip.setAvoid(plus(equip.getAvoid(), amount));
            case incSpeed -> equip.setSpeed(plus(equip.getSpeed(), amount));
            case incJump -> equip.setJump(plus(equip.getJump(), amount));
            case incCriticalRate -> equip.setCriticalRate(plus(equip.getCriticalRate(), amount));
            case incCriticalDamage -> equip.setCriticalDamage(plus(equip.getCriticalDamage(), amount));
            case incFinalDamage -> equip.setFinalDamage(plus(equip.getFinalDamage(), amount));
            case incBossDamage -> equip.setBossDamage(plus(equip.getBossDamage(), amount));
            case incIgnoreDefense -> equip.setIgnoreDefense(plus(equip.getIgnoreDefense(), amount));
            case incDamageResistance -> equip.setDamageResistance(plus(equip.getDamageResistance(), amount));
            case incKnockbackResistance -> equip.setKnockbackResistance(plus(equip.getKnockbackResistance(), amount));
            case incStatusResistance -> equip.setStatusResistance(plus(equip.getStatusResistance(), amount));
            case incWeaponMastery -> equip.setWeaponMastery(plus(equip.getWeaponMastery(), amount));
            case incShelter -> equip.setShelter(plus(equip.getShelter(), amount));
            default -> throw new IllegalArgumentException("Unsupported affix stat: " + stat);
        }
    }

    private static short plus(short base, int amount) {
        return (short) Math.min(Short.MAX_VALUE, base + amount);
    }

    public int getId() {
        return id;
    }

    public String getKey() {
        return key;
    }

    public String getName() {
        return name;
    }

    public Source getSource() {
        return source;
    }

    public int getSourceId() {
        return sourceId;
    }

    public Set<Slot> getSlots() {
        return Collections.unmodifiableSet(slots);
    }

    public List<Bonus> getBonuses() {
        return bonuses;
    }

    public String describe() {
        StringBuilder sb = new StringBuilder();
        for (Bonus bonus : bonuses) {
            if (sb.length() > 0) {
                sb.append('、');
            }
            sb.append(statLabel(bonus.stat)).append(" +").append(bonus.min).append(" ～ +").append(bonus.max);
        }
        return sb.toString();
    }

    public static String statLabel(Equip.StatUpgrade stat) {
        return switch (stat) {
            case incSTR -> "STR";
            case incDEX -> "DEX";
            case incINT -> "INT";
            case incLUK -> "LUK";
            case incMHP -> "最大HP";
            case incMMP -> "最大MP";
            case incPAD -> "物理攻击力";
            case incMAD -> "魔法攻击力";
            case incPDD -> "物理防御力";
            case incMDD -> "魔法防御力";
            case incACC -> "命中率";
            case incEVA -> "闪避率";
            case incSpeed -> "移动速度";
            case incJump -> "跳跃力";
            case incCriticalRate -> "暴击率";
            case incCriticalDamage -> "暴击伤害";
            case incFinalDamage -> "最终伤害";
            case incBossDamage -> "首领伤害";
            case incIgnoreDefense -> "无视防御力";
            case incDamageResistance -> "伤害抗性";
            case incKnockbackResistance -> "击退抗性";
            case incStatusResistance -> "状态抗性";
            case incWeaponMastery -> "武器熟练度";
            case incShelter -> "庇护";
            default -> stat.name();
        };
    }
}
