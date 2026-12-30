package server;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import client.inventory.Equip;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EquipAffixTest {

    private static final int GREEN_SLIME = 10001;
    private static final int RED_SNAIL = 10002;
    private static final int STUMP = 10005;
    private static final int SPIKY_MUSHROOM = 10007;
    private static final int BLUE_WATER_SPIRIT = 10009;
    private static final int FIRE_CYCLOPS = 10012;
    private static final int BAT = 10013;
    private static final int MARTIAL_COACH = 10020;
    private static final int CHABUDUO_DOCTOR = 10024;

    @BeforeEach
    void installFixtureDefinitions() {
        List<EquipAffix> affixes = List.of(
                affix(GREEN_SLIME, "green_slime", "绿水灵的",
                        EnumSet.of(EquipAffix.Slot.WEAPON), bonus(Equip.StatUpgrade.incJump, 1, 5)),
                affix(RED_SNAIL, "red_snail", "红蜗牛的",
                        EnumSet.of(EquipAffix.Slot.ARMOR, EquipAffix.Slot.ACCESSORY),
                        bonus(Equip.StatUpgrade.incMHP, 50, 100)),
                affix(STUMP, "stump", "木妖的",
                        EnumSet.of(EquipAffix.Slot.ARMOR), bonus(Equip.StatUpgrade.incPDD, 3, 8)),
                affix(SPIKY_MUSHROOM, "spiky_mushroom", "刺蘑菇的",
                        EnumSet.of(EquipAffix.Slot.WEAPON), bonus(Equip.StatUpgrade.incPAD, 1, 3)),
                affix(BLUE_WATER_SPIRIT, "blue_water_spirit", "蓝水灵的",
                        EnumSet.of(EquipAffix.Slot.ARMOR), bonus(Equip.StatUpgrade.incShelter, 1, 10)),
                affix(FIRE_CYCLOPS, "fire_cyclops", "火独眼兽的",
                        EnumSet.of(EquipAffix.Slot.WEAPON), bonus(Equip.StatUpgrade.incPAD, 2, 5)),
                affix(BAT, "bat", "蝙蝠的",
                        EnumSet.of(EquipAffix.Slot.WEAPON, EquipAffix.Slot.ACCESSORY),
                        bonus(Equip.StatUpgrade.incACC, 2, 5)),
                affix(MARTIAL_COACH, "martial_coach", "武术教练的",
                        EnumSet.allOf(EquipAffix.Slot.class), bonus(Equip.StatUpgrade.incSTR, 1, 4)),
                affix(CHABUDUO_DOCTOR, "chabuduo_doctor", "差不多医生的",
                        EnumSet.of(EquipAffix.Slot.ARMOR, EquipAffix.Slot.ACCESSORY),
                        bonus(Equip.StatUpgrade.incMHP, 50, 120),
                        bonus(Equip.StatUpgrade.incMMP, 20, 50))
        );
        Map<Integer, int[]> mobWeights = Map.of(2220000, new int[]{0, 50, 25, 25});
        Map<Integer, Map<Integer, Integer>> mobAffixWeights = Map.of(
                999999, Map.of(FIRE_CYCLOPS, 1)
        );
        EquipAffix.useDefinitionsForTest(new EquipAffix.Definitions(
                affixes, new int[]{15, 50, 25, 10}, mobWeights, mobAffixWeights));
    }

    @Test
    void loadsDefinitionsFromDatabase() {
        SQLiteDatabase db = mock(SQLiteDatabase.class);
        when(db.rawQuery(anyString(), any())).thenAnswer(invocation -> {
            String sql = invocation.getArgument(0);
            if (sql.contains("FROM equip_affix_affixes")) {
                return cursor(
                        new Object[]{10001, "green_slime", "绿水灵的", "武器"},
                        new Object[]{10002, "red_snail", "红蜗牛的", "防具、饰品"},
                        new Object[]{10024, "chabuduo_doctor", "差不多医生的", "防具、饰品"});
            }
            if (sql.contains("FROM equip_affix_bonuses")) {
                return cursor(
                        new Object[]{10001, 0, "跳跃力", 1, 5},
                        new Object[]{10002, 0, "最大HP", 50, 100},
                        new Object[]{10024, 0, "最大HP", 50, 120},
                        new Object[]{10024, 1, "最大MP", 20, 50});
            }
            if (sql.contains("FROM equip_affix_count_weights")) {
                return cursor(
                        new Object[]{0, 15},
                        new Object[]{1, 50},
                        new Object[]{2, 25},
                        new Object[]{3, 10});
            }
            if (sql.contains("FROM equip_affix_mob_count_weights")) {
                return cursor(
                        new Object[]{2220000, 0, 0},
                        new Object[]{2220000, 1, 50},
                        new Object[]{2220000, 2, 25},
                        new Object[]{2220000, 3, 25});
            }
            if (sql.contains("FROM equip_affix_mob_affix_weights")) {
                return cursor(new Object[]{210100, 10002, 80});
            }
            throw new AssertionError("unexpected SQL: " + sql);
        });

        EquipAffix.loadFromDatabase(db);

        assertEquals(3, EquipAffix.all().size());
        assertEquals("最大HP +50 ～ +120、最大MP +20 ～ +50", EquipAffix.byId(10024).describe());
        org.junit.jupiter.api.Assertions.assertArrayEquals(
                new int[]{0, 50, 25, 25}, EquipAffix.weightsForMob(2220000));

        Equip armor = mock(Equip.class);
        when(armor.getAffixIds()).thenReturn(List.of());
        when(armor.getItemId()).thenReturn(1002000);
        EquipAffix applied = EquipAffix.applyRandom(armor, 210100);
        assertNotNull(applied);
        assertEquals(RED_SNAIL, applied.getId());
    }

    @Test
    void registryCoversFixtureDefinitions() {
        List<EquipAffix> affixes = EquipAffix.all();

        assertEquals(9, affixes.size());

        Set<Integer> ids = new HashSet<>();
        Set<String> keys = new HashSet<>();
        for (EquipAffix affix : affixes) {
            assertTrue(ids.add(affix.getId()), "duplicate id " + affix.getId());
            assertTrue(affix.getId() >= 10000 && affix.getId() <= 99999, "affix id must be five digits: " + affix.getId());
            assertTrue(keys.add(affix.getKey()), "duplicate key " + affix.getKey());
            assertFalse(affix.getSlots().isEmpty());
            assertFalse(affix.getBonuses().isEmpty());
            for (EquipAffix.Bonus bonus : affix.getBonuses()) {
                assertTrue(bonus.getMin() > 0);
                assertTrue(bonus.getMin() <= bonus.getMax());
            }
        }
    }

    @Test
    void slotsOfClassifiesWeaponsArmorAndAccessories() {
        assertEquals(Set.of(EquipAffix.Slot.WEAPON, EquipAffix.Slot.ONE_HANDED_SWORD), EquipAffix.slotsOf(1302000));
        assertEquals(Set.of(EquipAffix.Slot.WEAPON, EquipAffix.Slot.WAND), EquipAffix.slotsOf(1372000));
        assertEquals(Set.of(EquipAffix.Slot.WEAPON, EquipAffix.Slot.STAFF), EquipAffix.slotsOf(1382000));
        assertEquals(Set.of(EquipAffix.Slot.ARMOR, EquipAffix.Slot.HAT), EquipAffix.slotsOf(1002000));
        assertEquals(Set.of(EquipAffix.Slot.ARMOR, EquipAffix.Slot.SHIELD), EquipAffix.slotsOf(1092000));
        assertEquals(Set.of(EquipAffix.Slot.ACCESSORY, EquipAffix.Slot.FACE_ACCESSORY), EquipAffix.slotsOf(1012000));
        assertEquals(Set.of(EquipAffix.Slot.ACCESSORY, EquipAffix.Slot.PENDANT), EquipAffix.slotsOf(1122000));
        assertTrue(EquipAffix.slotsOf(1902000).isEmpty());
    }

    @Test
    void parseSlotsAcceptsBroadAndSpecificEquipmentTypes() {
        assertEquals(EnumSet.of(EquipAffix.Slot.HAT), EquipAffix.parseSlots("帽子", "test"));
        assertEquals(EnumSet.of(EquipAffix.Slot.STAFF, EquipAffix.Slot.WAND), EquipAffix.parseSlots("长杖、短杖", "test"));
        assertEquals(EnumSet.of(EquipAffix.Slot.ONE_HANDED_SWORD), EquipAffix.parseSlots("单手剑", "test"));
        assertEquals(EnumSet.of(EquipAffix.Slot.WEAPON, EquipAffix.Slot.ARMOR), EquipAffix.parseSlots("武器、防具", "test"));
        assertEquals(EnumSet.allOf(EquipAffix.Slot.class), EquipAffix.parseSlots("全部", "test"));
        assertThrows(IllegalArgumentException.class, () -> EquipAffix.parseSlots("手镯", "test"));
    }

    @Test
    void candidatesRespectEquipSlot() {
        List<String> weaponKeys = keys(EquipAffix.candidatesFor(1302000));
        assertEquals(5, weaponKeys.size());
        assertTrue(weaponKeys.contains("green_slime"));
        assertTrue(weaponKeys.contains("fire_cyclops"));
        assertTrue(weaponKeys.contains("martial_coach"));
        assertFalse(weaponKeys.contains("stump"));
        assertFalse(weaponKeys.contains("chabuduo_doctor"));
        assertEquals(weaponKeys, keys(EquipAffix.candidatesFor(1382000)));

        List<String> armorKeys = keys(EquipAffix.candidatesFor(1002000));
        assertEquals(5, armorKeys.size());
        assertTrue(armorKeys.contains("stump"));
        assertTrue(armorKeys.contains("chabuduo_doctor"));
        assertFalse(armorKeys.contains("green_slime"));
        assertEquals(armorKeys, keys(EquipAffix.candidatesFor(1092000)));

        List<String> accessoryKeys = keys(EquipAffix.candidatesFor(1122000));
        assertEquals(4, accessoryKeys.size());
        assertTrue(accessoryKeys.contains("bat"));
        assertTrue(accessoryKeys.contains("red_snail"));
        assertFalse(accessoryKeys.contains("green_slime"));
        assertEquals(accessoryKeys, keys(EquipAffix.candidatesFor(1012000)));

        assertTrue(EquipAffix.candidatesFor(1902000).isEmpty());
    }

    @Test
    void blueWaterSpiritAffixGrantsShelterPercent() {
        EquipAffix affix = byKey("blue_water_spirit");
        assertEquals(BLUE_WATER_SPIRIT, affix.getId());
        assertEquals(1, affix.getBonuses().size());
        EquipAffix.Bonus bonus = affix.getBonuses().get(0);
        assertEquals(Equip.StatUpgrade.incShelter, bonus.getStat());
        assertEquals(1, bonus.getMin());
        assertEquals(10, bonus.getMax());
    }

    @Test
    void describeMatchesDesignText() {
        EquipAffix greenSlime = byKey("green_slime");
        assertEquals("跳跃力 +1 ～ +5", greenSlime.describe());

        EquipAffix doctor = byKey("chabuduo_doctor");
        assertEquals("最大HP +50 ～ +120、最大MP +20 ～ +50", doctor.describe());
    }

    @Test
    void statLabelsUseChineseForPrimaryStats() {
        assertEquals("力量", EquipAffix.statLabel(Equip.StatUpgrade.incSTR));
        assertEquals("敏捷", EquipAffix.statLabel(Equip.StatUpgrade.incDEX));
        assertEquals("智力", EquipAffix.statLabel(Equip.StatUpgrade.incINT));
        assertEquals("幸运", EquipAffix.statLabel(Equip.StatUpgrade.incLUK));
    }

    @Test
    void normalizeIdMigratesLegacyShortIds() {
        assertEquals(GREEN_SLIME, EquipAffix.normalizeId(1));
        assertEquals(CHABUDUO_DOCTOR, EquipAffix.normalizeId(24));
        assertEquals(GREEN_SLIME, EquipAffix.normalizeId(10001));
        assertEquals(99999, EquipAffix.normalizeId(99999));
        assertEquals(25, EquipAffix.normalizeId(25));
    }

    @Test
    void rollCountPicksCountByWeight() {
        assertEquals(0, EquipAffix.rollCount(new int[]{100, 0, 0, 0}));
        assertEquals(1, EquipAffix.rollCount(new int[]{0, 100, 0, 0}));
        assertEquals(2, EquipAffix.rollCount(new int[]{0, 0, 100, 0}));
        assertEquals(3, EquipAffix.rollCount(new int[]{0, 0, 0, 100}));
        assertEquals(0, EquipAffix.rollCount(new int[]{0, 0, 0, 0}));
        assertEquals(0, EquipAffix.rollCount(new int[0]));

        int[] weights = {15, 50, 25, 10};
        for (int i = 0; i < 1000; i++) {
            int count = EquipAffix.rollCount(weights);
            assertTrue(count >= 0 && count <= 3);
        }
    }

    @Test
    void weightsForMobUsesOverrideOrFallsBackToDefault() {
        int[] defaults = EquipAffix.defaultWeights();
        int[] mano = EquipAffix.weightsForMob(2220000);

        org.junit.jupiter.api.Assertions.assertArrayEquals(new int[]{15, 50, 25, 10}, defaults);
        org.junit.jupiter.api.Assertions.assertArrayEquals(new int[]{0, 50, 25, 25}, mano);
        assertTrue(EquipAffix.weightsForMob(100100) == defaults);
        assertTrue(EquipAffix.weightsForMob(0) == defaults);
        assertTrue(EquipAffix.weightsForMob(-1) == defaults);

        for (int i = 0; i < 1000; i++) {
            int count = EquipAffix.rollCount(EquipAffix.weightsForMob(2220000));
            assertTrue(count >= 1 && count <= 3);
        }
    }

    @Test
    void applyToAddsRolledStatsAndRecordsAffix() {
        Equip equip = mock(Equip.class);
        when(equip.getJump()).thenReturn((short) 20);

        byKey("green_slime").applyTo(equip);

        ArgumentCaptor<Short> jump = ArgumentCaptor.forClass(Short.class);
        verify(equip).setJump(jump.capture());
        assertTrue(jump.getValue() >= 21 && jump.getValue() <= 25);
        verify(equip).addAffix(eq(GREEN_SLIME), org.mockito.ArgumentMatchers.matches("\\d+"));
    }

    @Test
    void applyToHandlesMultipleBonuses() {
        Equip equip = mock(Equip.class);
        when(equip.getHp()).thenReturn((short) 100);
        when(equip.getMp()).thenReturn((short) 50);

        byKey("chabuduo_doctor").applyTo(equip);

        ArgumentCaptor<Short> hp = ArgumentCaptor.forClass(Short.class);
        ArgumentCaptor<Short> mp = ArgumentCaptor.forClass(Short.class);
        verify(equip).setHp(hp.capture());
        verify(equip).setMp(mp.capture());
        assertTrue(hp.getValue() >= 150 && hp.getValue() <= 220);
        assertTrue(mp.getValue() >= 70 && mp.getValue() <= 100);
        verify(equip).addAffix(eq(CHABUDUO_DOCTOR), org.mockito.ArgumentMatchers.matches("\\d+,\\d+"));
    }

    @Test
    void candidatesForExcludesAffixesAlreadyOnEquip() {
        List<String> keys = keys(EquipAffix.candidatesFor(1302000, List.of(GREEN_SLIME, FIRE_CYCLOPS)));
        assertEquals(3, keys.size());
        assertFalse(keys.contains("green_slime"));
        assertFalse(keys.contains("fire_cyclops"));
        assertTrue(keys.contains("spiky_mushroom"));
        assertFalse(keys.contains("stump"));
    }

    @Test
    void applyRandomNeverRepeatsAffixes() {
        List<Integer> ids = new ArrayList<>();
        Equip equip = mock(Equip.class);
        when(equip.getAffixIds()).thenAnswer(invocation -> List.copyOf(ids));
        when(equip.getItemId()).thenReturn(1302000);
        org.mockito.Mockito.doAnswer(invocation -> {
            ids.add(invocation.getArgument(0));
            return null;
        }).when(equip).addAffix(anyInt(), anyString());

        int candidateCount = EquipAffix.candidatesFor(1302000).size();
        for (int i = 0; i < candidateCount; i++) {
            assertNotNull(EquipAffix.applyRandom(equip));
        }
        assertNull(EquipAffix.applyRandom(equip));

        assertEquals(candidateCount, ids.size());
        assertEquals(candidateCount, new HashSet<>(ids).size());
    }

    @Test
    void applyRandomDoesNotApplyDuplicateAffix() {
        Equip equip = mock(Equip.class);
        when(equip.getAffixIds()).thenReturn(List.of(GREEN_SLIME));
        when(equip.getItemId()).thenReturn(1302000);

        EquipAffix applied = EquipAffix.applyRandom(equip);

        assertNotNull(applied);
        assertTrue(applied.getId() != GREEN_SLIME);
        verify(equip).addAffix(eq(applied.getId()), anyString());
    }

    @Test
    void applyRandomWithMobWeightsUsesConfiguredPoolAndWeights() {
        List<Integer> picked = new ArrayList<>();
        Equip equip = mock(Equip.class);
        when(equip.getAffixIds()).thenReturn(List.of());
        when(equip.getItemId()).thenReturn(1302000);
        org.mockito.Mockito.doAnswer(invocation -> {
            picked.add(invocation.getArgument(0));
            return null;
        }).when(equip).addAffix(anyInt(), anyString());

        for (int i = 0; i < 200; i++) {
            assertNotNull(EquipAffix.applyRandomWithWeights(equip,
                    Map.of(GREEN_SLIME, 1000000, FIRE_CYCLOPS, 1)));
        }
        long greenSlimeHits = picked.stream().filter(id -> id == GREEN_SLIME).count();
        long fireCyclopsHits = picked.stream().filter(id -> id == FIRE_CYCLOPS).count();
        assertEquals(200, picked.size());
        assertTrue(greenSlimeHits >= 199);
        assertTrue(fireCyclopsHits <= 1);
    }

    @Test
    void applyRandomWithMobIdUsesDatabaseWeights() {
        Equip equip = mock(Equip.class);
        when(equip.getAffixIds()).thenReturn(List.of());
        when(equip.getItemId()).thenReturn(1302000);

        EquipAffix applied = EquipAffix.applyRandom(equip, 999999);
        assertNotNull(applied);
        assertEquals(FIRE_CYCLOPS, applied.getId());
    }

    @Test
    void applyRandomWithMobWeightsOnlyUsesListedAffixesAndRespectsSlot() {
        Equip weapon = mock(Equip.class);
        when(weapon.getAffixIds()).thenReturn(List.of());
        when(weapon.getItemId()).thenReturn(1302000);

        EquipAffix applied = EquipAffix.applyRandomWithWeights(weapon, Map.of(GREEN_SLIME, 10, FIRE_CYCLOPS, 1));
        assertNotNull(applied);
        assertTrue(applied.getId() == GREEN_SLIME || applied.getId() == FIRE_CYCLOPS);

        Equip taming = mock(Equip.class);
        when(taming.getAffixIds()).thenReturn(List.of());
        when(taming.getItemId()).thenReturn(1902000);
        assertNull(EquipAffix.applyRandomWithWeights(taming, Map.of(GREEN_SLIME, 10)));
        verify(taming, never()).addAffix(anyInt(), anyString());
    }

    @Test
    void applyRandomWithMobWeightsSkipsAlreadyOwnedAffixes() {
        Equip equip = mock(Equip.class);
        when(equip.getAffixIds()).thenReturn(List.of(GREEN_SLIME));
        when(equip.getItemId()).thenReturn(1302000);

        EquipAffix applied = EquipAffix.applyRandomWithWeights(equip, Map.of(GREEN_SLIME, 10, FIRE_CYCLOPS, 1));
        assertNotNull(applied);
        assertEquals(FIRE_CYCLOPS, applied.getId());
    }

    @Test
    void applyRandomWithMobWeightsRejectsArmorAffixOnWeapon() {
        Equip equip = mock(Equip.class);
        when(equip.getAffixIds()).thenReturn(List.of());
        when(equip.getItemId()).thenReturn(1302000);

        assertNull(EquipAffix.applyRandomWithWeights(equip, Map.of(STUMP, 10)));
        verify(equip, never()).addAffix(anyInt(), anyString());
    }

    @Test
    void applyRandomRespectsEquipSlot() {
        Equip staff = mock(Equip.class);
        when(staff.getAffixIds()).thenReturn(List.of());
        when(staff.getItemId()).thenReturn(1382000);

        EquipAffix applied = EquipAffix.applyRandom(staff);

        assertNotNull(applied);
        verify(staff).addAffix(eq(applied.getId()), anyString());

        Equip taming = mock(Equip.class);
        when(taming.getAffixIds()).thenReturn(List.of());
        when(taming.getItemId()).thenReturn(1902000);

        assertNull(EquipAffix.applyRandom(taming));
        verify(taming, never()).addAffix(anyInt(), anyString());
    }

    private static EquipAffix affix(int id, String key, String name,
                                    Set<EquipAffix.Slot> slots, EquipAffix.Bonus... bonuses) {
        return new EquipAffix(id, key, name, slots, bonuses);
    }

    private static Cursor cursor(Object[]... rows) {
        Cursor cursor = mock(Cursor.class);
        AtomicInteger position = new AtomicInteger(-1);
        when(cursor.moveToNext()).thenAnswer(invocation -> position.incrementAndGet() < rows.length);
        when(cursor.getInt(anyInt())).thenAnswer(invocation ->
                ((Number) rows[position.get()][invocation.getArgument(0)]).intValue());
        when(cursor.getString(anyInt())).thenAnswer(invocation ->
                (String) rows[position.get()][invocation.getArgument(0)]);
        return cursor;
    }

    private static EquipAffix.Bonus bonus(Equip.StatUpgrade stat, int min, int max) {
        return new EquipAffix.Bonus(stat, min, max);
    }

    private static EquipAffix byKey(String key) {
        return EquipAffix.all().stream()
                .filter(a -> a.getKey().equals(key))
                .findFirst()
                .orElseThrow();
    }

    private static List<String> keys(List<EquipAffix> affixes) {
        return affixes.stream().map(EquipAffix::getKey).toList();
    }
}
