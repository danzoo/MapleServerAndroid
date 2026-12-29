package server;

import client.inventory.Equip;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EquipAffixTest {

    @Test
    void registryCoversInitialMonsterAndNpcAffixes() {
        List<EquipAffix> affixes = EquipAffix.all();

        assertEquals(24, affixes.size());
        assertEquals(19, affixes.stream().filter(a -> a.getSource() == EquipAffix.Source.MONSTER).count());
        assertEquals(5, affixes.stream().filter(a -> a.getSource() == EquipAffix.Source.NPC).count());

        Set<Integer> ids = new HashSet<>();
        Set<String> keys = new HashSet<>();
        for (EquipAffix affix : affixes) {
            assertTrue(ids.add(affix.getId()), "duplicate id " + affix.getId());
            assertTrue(keys.add(affix.getKey()), "duplicate key " + affix.getKey());
            assertTrue(affix.getSourceId() > 0);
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
        assertEquals(EquipAffix.Slot.WEAPON, EquipAffix.slotsOf(1302000).iterator().next());
        assertEquals(EquipAffix.Slot.ARMOR, EquipAffix.slotsOf(1002000).iterator().next());
        assertEquals(EquipAffix.Slot.ARMOR, EquipAffix.slotsOf(1092000).iterator().next());
        assertEquals(EquipAffix.Slot.ACCESSORY, EquipAffix.slotsOf(1012000).iterator().next());
        assertEquals(EquipAffix.Slot.ACCESSORY, EquipAffix.slotsOf(1122000).iterator().next());
        assertTrue(EquipAffix.slotsOf(1902000).isEmpty());
    }

    @Test
    void candidatesRespectEquipSlot() {
        List<String> weaponKeys = keys(EquipAffix.candidatesFor(1302000));
        assertTrue(weaponKeys.contains("green_slime"));
        assertTrue(weaponKeys.contains("fire_cyclops"));
        assertFalse(weaponKeys.contains("stump"));
        assertFalse(weaponKeys.contains("chabuduo_doctor"));

        List<String> armorKeys = keys(EquipAffix.candidatesFor(1002000));
        assertTrue(armorKeys.contains("stump"));
        assertTrue(armorKeys.contains("chabuduo_doctor"));
        assertFalse(armorKeys.contains("green_slime"));
        assertFalse(armorKeys.contains("fire_cyclops"));

        List<String> accessoryKeys = keys(EquipAffix.candidatesFor(1122000));
        assertTrue(accessoryKeys.contains("bat"));
        assertTrue(accessoryKeys.contains("chabuduo_doctor"));
        assertFalse(accessoryKeys.contains("green_slime"));

        assertTrue(EquipAffix.candidatesFor(1902000).isEmpty());
    }

    @Test
    void describeMatchesDesignText() {
        EquipAffix greenSlime = byKey("green_slime");
        assertEquals("跳跃力 +1 ～ +5", greenSlime.describe());

        EquipAffix doctor = byKey("chabuduo_doctor");
        assertEquals("最大HP +50 ～ +120、最大MP +20 ～ +50", doctor.describe());
    }

    @Test
    void applyToAddsRolledStatsAndRecordsAffix() {
        Equip equip = mock(Equip.class);
        when(equip.getJump()).thenReturn((short) 20);

        byKey("green_slime").applyTo(equip);

        ArgumentCaptor<Short> jump = ArgumentCaptor.forClass(Short.class);
        verify(equip).setJump(jump.capture());
        assertTrue(jump.getValue() >= 21 && jump.getValue() <= 25);
        verify(equip).addAffix(eq(1), org.mockito.ArgumentMatchers.matches("\\d+"));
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
        verify(equip).addAffix(eq(24), org.mockito.ArgumentMatchers.matches("\\d+,\\d+"));
    }

    @Test
    void candidatesForExcludesAffixesAlreadyOnEquip() {
        List<String> keys = keys(EquipAffix.candidatesFor(1302000, List.of(1, 12)));
        assertFalse(keys.contains("green_slime"));
        assertFalse(keys.contains("fire_cyclops"));
        assertTrue(keys.contains("spiky_mushroom"));
    }

    @Test
    void applyRandomDoesNotApplyDuplicateOrIneligibleAffix() {
        Equip equip = mock(Equip.class);
        when(equip.getAffixIds()).thenReturn(List.of(1));
        when(equip.getItemId()).thenReturn(1302000);

        EquipAffix applied = EquipAffix.applyRandom(equip);

        assertNotNull(applied);
        assertTrue(applied.getId() != 1);
        verify(equip).addAffix(eq(applied.getId()), anyString());
    }

    @Test
    void applyRandomAppliesToEligibleItem() {
        Equip equip = mock(Equip.class);
        when(equip.getAffixIds()).thenReturn(List.of());
        when(equip.getItemId()).thenReturn(1302000);

        EquipAffix applied = EquipAffix.applyRandom(equip);

        assertNotNull(applied);
        assertTrue(applied.getSlots().contains(EquipAffix.Slot.WEAPON));
        verify(equip).addAffix(eq(applied.getId()), anyString());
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
