package server;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import client.inventory.Equip;
import constants.inventory.ItemConstants;
import tools.DatabaseConnection;
import tools.Randomizer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class EquipAffix {
    public enum Slot {
        WEAPON("武器"),
        ARMOR("防具"),
        ACCESSORY("饰品"),
        HAT("帽子"),
        TOP("上衣"),
        OVERALL("套服"),
        BOTTOM("裤裙"),
        SHOES("鞋子"),
        GLOVES("手套"),
        SHIELD("盾牌"),
        CAPE("披风"),
        FACE_ACCESSORY("脸饰"),
        EYE_ACCESSORY("眼饰"),
        EARRINGS("耳环"),
        RING("戒指"),
        PENDANT("吊坠"),
        BELT("腰带"),
        MEDAL("勋章"),
        ONE_HANDED_SWORD("单手剑"),
        ONE_HANDED_AXE("单手斧"),
        ONE_HANDED_BLUNT("单手钝器"),
        DAGGER("匕首"),
        WAND("短杖"),
        STAFF("长杖"),
        TWO_HANDED_SWORD("双手剑"),
        TWO_HANDED_AXE("双手斧"),
        TWO_HANDED_BLUNT("双手钝器"),
        SPEAR("长枪"),
        POLEARM("长矛"),
        BOW("弓"),
        CROSSBOW("弩"),
        CLAW("拳套"),
        KNUCKLE("指虎"),
        GUN("火枪");

        private final String label;

        Slot(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    public static final class Bonus {
        private final Equip.StatUpgrade stat;
        private final int min;
        private final int max;

        Bonus(Equip.StatUpgrade stat, int min, int max) {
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

    record Definitions(List<EquipAffix> affixes, int[] defaultWeights, Map<Integer, int[]> mobWeights,
                       Map<Integer, Map<Integer, Integer>> mobAffixWeights) {
    }

    private static final Map<String, Equip.StatUpgrade> STAT_BY_LABEL = buildStatByLabel();
    private static final Map<String, Slot> SLOT_BY_LABEL = buildSlotByLabel();
    private static volatile Definitions definitions;

    private final int id;
    private final String key;
    private final String name;
    private final EnumSet<Slot> slots;
    private final List<Bonus> bonuses;

    EquipAffix(int id, String key, String name, Set<Slot> slots, Bonus... bonuses) {
        this.id = id;
        this.key = key;
        this.name = name;
        this.slots = EnumSet.copyOf(slots);
        this.bonuses = List.of(bonuses);
    }

    public static void loadFromDatabase(SQLiteDatabase db) {
        definitions = readDefinitions(db);
    }

    static void useDefinitionsForTest(Definitions testDefinitions) {
        definitions = testDefinitions;
    }

    private static Definitions definitions() {
        Definitions current = definitions;
        if (current == null) {
            synchronized (EquipAffix.class) {
                current = definitions;
                if (current == null) {
                    current = readDefinitions(DatabaseConnection.getConnection());
                    definitions = current;
                }
            }
        }
        return current;
    }

    private static Definitions readDefinitions(SQLiteDatabase db) {
        Map<Integer, AffixBuilder> builders = new LinkedHashMap<>();
        Set<String> keys = new HashSet<>();
        try (Cursor cursor = db.rawQuery("SELECT id, affix_key, name, slots "
                + "FROM equip_affix_affixes ORDER BY id", null)) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(0);
                if (id < 10000 || id > 99999) {
                    throw new IllegalArgumentException("equip_affix_affixes id must be five digits: " + id);
                }
                String key = cursor.getString(1);
                String name = cursor.getString(2);
                if (key == null || key.isEmpty() || name == null || name.isEmpty()) {
                    throw new IllegalArgumentException("equip_affix_affixes " + id + ": name and affix_key are required");
                }
                if (!keys.add(key)) {
                    throw new IllegalArgumentException("equip_affix_affixes duplicate affix_key: " + key);
                }
                EnumSet<Slot> slots = parseSlots(cursor.getString(3), "equip_affix_affixes " + id);
                builders.put(id, new AffixBuilder(id, key, name, slots));
            }
        }
        if (builders.isEmpty()) {
            throw new IllegalArgumentException("equip_affix_affixes contains no rows");
        }

        try (Cursor cursor = db.rawQuery("SELECT affix_id, ordinal, stat, min_value, max_value "
                + "FROM equip_affix_bonuses ORDER BY affix_id, ordinal", null)) {
            while (cursor.moveToNext()) {
                int affixId = cursor.getInt(0);
                AffixBuilder builder = builders.get(affixId);
                if (builder == null) {
                    throw new IllegalArgumentException("equip_affix_bonuses references unknown affix " + affixId);
                }
                int ordinal = cursor.getInt(1);
                if (ordinal != builder.bonuses.size()) {
                    throw new IllegalArgumentException("equip_affix_bonuses " + affixId + ": expected ordinal "
                            + builder.bonuses.size() + " but got " + ordinal);
                }
                String statLabel = cursor.getString(2);
                Equip.StatUpgrade stat = statLabel == null ? null : STAT_BY_LABEL.get(statLabel.trim());
                if (stat == null) {
                    throw new IllegalArgumentException("equip_affix_bonuses " + affixId + ": unknown stat " + statLabel);
                }
                int min = cursor.getInt(3);
                int max = cursor.getInt(4);
                if (min <= 0 || min > max) {
                    throw new IllegalArgumentException("equip_affix_bonuses " + affixId + ": invalid range "
                            + min + ".." + max);
                }
                builder.bonuses.add(new Bonus(stat, min, max));
            }
        }
        List<EquipAffix> affixes = new ArrayList<>(builders.size());
        for (AffixBuilder builder : builders.values()) {
            if (builder.bonuses.isEmpty()) {
                throw new IllegalArgumentException("equip_affix_affixes " + builder.id + ": no bonuses defined");
            }
            affixes.add(new EquipAffix(builder.id, builder.key, builder.name,
                    builder.slots, builder.bonuses.toArray(new Bonus[0])));
        }

        Map<Integer, Integer> countWeights = new HashMap<>();
        try (Cursor cursor = db.rawQuery("SELECT affix_count, weight FROM equip_affix_count_weights "
                + "ORDER BY affix_count", null)) {
            while (cursor.moveToNext()) {
                int count = cursor.getInt(0);
                int weight = cursor.getInt(1);
                if (count < 0 || weight < 0) {
                    throw new IllegalArgumentException("equip_affix_count_weights: negative count or weight");
                }
                countWeights.put(count, weight);
            }
        }
        if (countWeights.isEmpty()) {
            throw new IllegalArgumentException("equip_affix_count_weights contains no rows");
        }
        int maxCount = Collections.max(countWeights.keySet());
        int[] defaultWeights = new int[maxCount + 1];
        int totalWeight = 0;
        for (int i = 0; i <= maxCount; i++) {
            Integer weight = countWeights.get(i);
            if (weight == null) {
                throw new IllegalArgumentException("equip_affix_count_weights is missing affix_count " + i);
            }
            defaultWeights[i] = weight;
            totalWeight += weight;
        }
        if (totalWeight <= 0) {
            throw new IllegalArgumentException("equip_affix_count_weights has no positive weight");
        }

        Map<Integer, Map<Integer, Integer>> mobCountRows = new LinkedHashMap<>();
        try (Cursor cursor = db.rawQuery("SELECT mob_id, affix_count, weight "
                + "FROM equip_affix_mob_count_weights ORDER BY mob_id, affix_count", null)) {
            while (cursor.moveToNext()) {
                int mobId = cursor.getInt(0);
                int count = cursor.getInt(1);
                int weight = cursor.getInt(2);
                if (mobId <= 0 || count < 0 || count >= defaultWeights.length || weight < 0) {
                    throw new IllegalArgumentException("equip_affix_mob_count_weights: invalid row for mob " + mobId);
                }
                Map<Integer, Integer> weights = mobCountRows.computeIfAbsent(mobId, k -> new HashMap<>());
                if (weights.put(count, weight) != null) {
                    throw new IllegalArgumentException("equip_affix_mob_count_weights: duplicate " + mobId + "/" + count);
                }
            }
        }
        Map<Integer, int[]> mobWeights = new LinkedHashMap<>();
        for (Map.Entry<Integer, Map<Integer, Integer>> entry : mobCountRows.entrySet()) {
            int mobId = entry.getKey();
            Map<Integer, Integer> rows = entry.getValue();
            int[] weights = new int[defaultWeights.length];
            int mobTotal = 0;
            for (int i = 0; i < weights.length; i++) {
                Integer weight = rows.get(i);
                if (weight == null) {
                    throw new IllegalArgumentException("equip_affix_mob_count_weights: mob " + mobId
                            + " is missing affix_count " + i);
                }
                weights[i] = weight;
                mobTotal += weight;
            }
            if (mobTotal <= 0) {
                throw new IllegalArgumentException("equip_affix_mob_count_weights: mob " + mobId
                        + " has no positive weight");
            }
            mobWeights.put(mobId, weights);
        }

        Map<Integer, Map<Integer, Integer>> mobAffixWeights = new LinkedHashMap<>();
        try (Cursor cursor = db.rawQuery("SELECT mob_id, affix_id, weight "
                + "FROM equip_affix_mob_affix_weights ORDER BY mob_id, affix_id", null)) {
            while (cursor.moveToNext()) {
                int mobId = cursor.getInt(0);
                int affixId = cursor.getInt(1);
                int weight = cursor.getInt(2);
                if (mobId <= 0 || weight <= 0) {
                    throw new IllegalArgumentException("equip_affix_mob_affix_weights: invalid row for mob " + mobId);
                }
                if (!builders.containsKey(affixId)) {
                    throw new IllegalArgumentException("equip_affix_mob_affix_weights: unknown affix " + affixId);
                }
                Map<Integer, Integer> weights = mobAffixWeights.computeIfAbsent(mobId, k -> new LinkedHashMap<>());
                if (weights.put(affixId, weight) != null) {
                    throw new IllegalArgumentException("equip_affix_mob_affix_weights: duplicate " + mobId + "/" + affixId);
                }
            }
        }
        Map<Integer, Map<Integer, Integer>> immutableMobAffixWeights = new LinkedHashMap<>();
        for (Map.Entry<Integer, Map<Integer, Integer>> entry : mobAffixWeights.entrySet()) {
            immutableMobAffixWeights.put(entry.getKey(), Collections.unmodifiableMap(entry.getValue()));
        }

        return new Definitions(List.copyOf(affixes), defaultWeights,
                Collections.unmodifiableMap(mobWeights), Collections.unmodifiableMap(immutableMobAffixWeights));
    }

    private static class AffixBuilder {
        final int id;
        final String key;
        final String name;
        final EnumSet<Slot> slots;
        final List<Bonus> bonuses = new ArrayList<>();

        AffixBuilder(int id, String key, String name, EnumSet<Slot> slots) {
            this.id = id;
            this.key = key;
            this.name = name;
                this.slots = slots;
        }
    }

    private static Map<String, Equip.StatUpgrade> buildStatByLabel() {
        Map<String, Equip.StatUpgrade> map = new HashMap<>();
        for (Equip.StatUpgrade stat : Equip.StatUpgrade.values()) {
            map.put(statLabel(stat), stat);
        }
        return Collections.unmodifiableMap(map);
    }

    private static Map<String, Slot> buildSlotByLabel() {
        Map<String, Slot> map = new HashMap<>();
        for (Slot slot : Slot.values()) {
            map.put(slot.label, slot);
        }
        return Collections.unmodifiableMap(map);
    }

    static EnumSet<Slot> parseSlots(String text, String context) {
        if (text == null) {
            throw new IllegalArgumentException(context + ": no slots specified");
        }
        EnumSet<Slot> slots = EnumSet.noneOf(Slot.class);
        for (String part : text.split("\\s*[、,，]\\s*")) {
            String label = part.trim();
            if (label.isEmpty()) {
                continue;
            }
            if (label.equals("全部")) {
                slots.addAll(EnumSet.allOf(Slot.class));
                continue;
            }
            Slot slot = SLOT_BY_LABEL.get(label);
            if (slot == null) {
                throw new IllegalArgumentException(context + ": unknown slot " + label);
            }
            slots.add(slot);
        }
        if (slots.isEmpty()) {
            throw new IllegalArgumentException(context + ": no slots specified");
        }
        return slots;
    }

    public static List<EquipAffix> all() {
        return definitions().affixes();
    }

    public static EquipAffix byId(int id) {
        for (EquipAffix affix : definitions().affixes()) {
            if (affix.id == id) {
                return affix;
            }
        }
        return null;
    }

    public static int normalizeId(int id) {
        if (id > 0 && id < 10000) {
            int migratedId = 10000 + id;
            if (byId(migratedId) != null) {
                return migratedId;
            }
        }
        return id;
    }

    public static EnumSet<Slot> slotsOf(int itemId) {
        if (ItemConstants.isWeapon(itemId)) {
            EnumSet<Slot> slots = EnumSet.of(Slot.WEAPON);
            Slot weaponType = switch (itemId / 10000) {
                case 130 -> Slot.ONE_HANDED_SWORD;
                case 131 -> Slot.ONE_HANDED_AXE;
                case 132 -> Slot.ONE_HANDED_BLUNT;
                case 133 -> Slot.DAGGER;
                case 137 -> Slot.WAND;
                case 138 -> Slot.STAFF;
                case 140 -> Slot.TWO_HANDED_SWORD;
                case 141 -> Slot.TWO_HANDED_AXE;
                case 142 -> Slot.TWO_HANDED_BLUNT;
                case 143 -> Slot.SPEAR;
                case 144 -> Slot.POLEARM;
                case 145 -> Slot.BOW;
                case 146 -> Slot.CROSSBOW;
                case 147 -> Slot.CLAW;
                case 148 -> Slot.KNUCKLE;
                case 149 -> Slot.GUN;
                default -> null;
            };
            if (weaponType != null) {
                slots.add(weaponType);
            }
            return slots;
        }

        int type = itemId / 10000;
        if (type == 190 || type == 191) {
            return EnumSet.noneOf(Slot.class);
        }

        return switch (type) {
            case 100 -> EnumSet.of(Slot.ARMOR, Slot.HAT);
            case 101 -> EnumSet.of(Slot.ACCESSORY, Slot.FACE_ACCESSORY);
            case 102 -> EnumSet.of(Slot.ACCESSORY, Slot.EYE_ACCESSORY);
            case 103 -> EnumSet.of(Slot.ACCESSORY, Slot.EARRINGS);
            case 104 -> EnumSet.of(Slot.ARMOR, Slot.TOP);
            case 105 -> EnumSet.of(Slot.ARMOR, Slot.OVERALL);
            case 106 -> EnumSet.of(Slot.ARMOR, Slot.BOTTOM);
            case 107 -> EnumSet.of(Slot.ARMOR, Slot.SHOES);
            case 108 -> EnumSet.of(Slot.ARMOR, Slot.GLOVES);
            case 109 -> EnumSet.of(Slot.ARMOR, Slot.SHIELD);
            case 110 -> EnumSet.of(Slot.ARMOR, Slot.CAPE);
            case 111 -> EnumSet.of(Slot.ACCESSORY, Slot.RING);
            case 112 -> EnumSet.of(Slot.ACCESSORY, Slot.PENDANT);
            case 113 -> EnumSet.of(Slot.ACCESSORY, Slot.BELT);
            case 114 -> EnumSet.of(Slot.ACCESSORY, Slot.MEDAL);
            case 115 -> EnumSet.of(Slot.ACCESSORY);
            default -> EnumSet.of(Slot.ARMOR);
        };
    }

    public static List<EquipAffix> candidatesFor(int itemId) {
        return candidatesFor(itemId, Collections.emptySet());
    }

    public static int[] defaultWeights() {
        return definitions().defaultWeights();
    }

    public static int[] weightsForMob(int mobId) {
        int[] custom = mobId > 0 ? definitions().mobWeights().get(mobId) : null;
        return custom != null ? custom : definitions().defaultWeights();
    }

    public static int rollCount(int[] weights) {
        if (weights == null || weights.length == 0) {
            return 0;
        }
        int total = 0;
        for (int weight : weights) {
            if (weight > 0) {
                total += weight;
            }
        }
        if (total <= 0) {
            return 0;
        }
        int roll = Randomizer.nextInt(total);
        int cumulative = 0;
        for (int i = 0; i < weights.length; i++) {
            if (weights[i] <= 0) {
                continue;
            }
            cumulative += weights[i];
            if (roll < cumulative) {
                return i;
            }
        }
        return 0;
    }

    public static List<EquipAffix> candidatesFor(int itemId, Collection<Integer> excludedIds) {
        EnumSet<Slot> itemSlots = slotsOf(itemId);
        if (itemSlots.isEmpty()) {
            return Collections.emptyList();
        }
        List<EquipAffix> candidates = new ArrayList<>();
        for (EquipAffix affix : definitions().affixes()) {
            if (!excludedIds.contains(affix.id) && !Collections.disjoint(affix.slots, itemSlots)) {
                candidates.add(affix);
            }
        }
        return candidates;
    }

    public static EquipAffix applyRandom(Equip equip) {
        return applyRandomWithWeights(equip, null);
    }

    public static EquipAffix applyRandom(Equip equip, int mobId) {
        Map<Integer, Integer> mobWeights = mobId > 0 ? definitions().mobAffixWeights().get(mobId) : null;
        return applyRandomWithWeights(equip, mobWeights);
    }

    static EquipAffix applyRandomWithWeights(Equip equip, Map<Integer, Integer> mobWeights) {
        List<EquipAffix> candidates;
        List<Integer> weights = null;
        if (mobWeights == null || mobWeights.isEmpty()) {
            candidates = candidatesFor(equip.getItemId(), equip.getAffixIds());
        } else {
            candidates = new ArrayList<>();
            weights = new ArrayList<>();
            EnumSet<Slot> itemSlots = slotsOf(equip.getItemId());
            Collection<Integer> excludedIds = equip.getAffixIds();
            int total = 0;
            for (Map.Entry<Integer, Integer> entry : mobWeights.entrySet()) {
                EquipAffix affix = byId(entry.getKey());
                int weight = entry.getValue();
                if (affix == null || weight <= 0 || excludedIds.contains(affix.id)
                        || itemSlots.isEmpty() || Collections.disjoint(affix.slots, itemSlots)) {
                    continue;
                }
                candidates.add(affix);
                weights.add(weight);
                total += weight;
            }
            if (total <= 0) {
                return null;
            }
        }
        if (candidates.isEmpty()) {
            return null;
        }

        EquipAffix affix;
        if (weights == null) {
            affix = candidates.get(Randomizer.nextInt(candidates.size()));
        } else {
            int total = 0;
            for (int weight : weights) {
                total += weight;
            }
            int roll = Randomizer.nextInt(total);
            int cumulative = 0;
            affix = candidates.get(candidates.size() - 1);
            for (int i = 0; i < candidates.size(); i++) {
                cumulative += weights.get(i);
                if (roll < cumulative) {
                    affix = candidates.get(i);
                    break;
                }
            }
        }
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
            case incSTR -> "力量";
            case incDEX -> "敏捷";
            case incINT -> "智力";
            case incLUK -> "幸运";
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
