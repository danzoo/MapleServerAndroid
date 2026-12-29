/*
	This file is part of the OdinMS Maple Story Server
    Copyright (C) 2008 Patrick Huy <patrick.huy@frz.cc>
		       Matthias Butz <matze@odinms.de>
		       Jan Christian Meyer <vimes@odinms.de>

    This program is free software: you can redistribute it and/or modify
    it under the terms of the GNU Affero General Public License as
    published by the Free Software Foundation version 3 as published by
    the Free Software Foundation. You may not use, modify or distribute
    this program under any other version of the GNU Affero General Public
    License.

    This program is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU Affero General Public License for more details.

    You should have received a copy of the GNU Affero General Public License
    along with this program.  If not, see <http://www.gnu.org/licenses/>.
*/
package net.server.channel.handlers;

import client.BuffStat;
import client.Character;
import client.Client;
import client.Skill;
import client.SkillFactory;
import client.inventory.Item;
import client.inventory.InventoryType;
import config.YamlConfig;
import constants.skills.*;
import net.AbstractPacketHandler;
import net.packet.InPacket;
import net.server.Server;
import server.StatEffect;
import server.life.Monster;
import tools.PacketCreator;

import static java.util.concurrent.TimeUnit.SECONDS;
import android.graphics.Point;

public final class SpecialMoveHandler extends AbstractPacketHandler {

    /**
     * Returns the allowed weapon item categories (itemId/10000 % 100) for a
     * booster skill, or null when the skill is not weapon-restricted. Booster
     * skills have no `weapon` requirement in the WZ data, so the mapping lives
     * here and mirrors the client's SkillData::is_booster_skill table. Both 1H
     * and 2H variants are accepted where they exist.
     */
    private static int[] boosterWeaponCategories(int skillid) {
        switch (skillid) {
            case Fighter.SWORD_BOOSTER:   // 11004
                return new int[] { 30, 40 };   // sword 1H / 2H
            case Fighter.AXE_BOOSTER:     // 1101005
                return new int[] { 31, 41 };   // axe 1H / 2H
            case Page.BW_BOOSTER:         // 1201005
                return new int[] { 32, 42 };   // blunt/mace 1H / 2H
            case Spearman.SPEAR_BOOSTER:  // 1301004
                return new int[] { 43 };       // spear
            case Spearman.POLEARM_BOOSTER:// 1301005
                return new int[] { 44 };       // polearm
            case FPMage.SPELL_BOOSTER:    // 21008
                return new int[] { 37, 38 };   // wand / staff
            case Hunter.BOW_BOOSTER:      // 3101002
                return new int[] { 45 };       // bow
            case Crossbowman.CROSSBOW_BOOSTER: // 3201002
                return new int[] { 46 };       // crossbow
            case Assassin.CLAW_BOOSTER:   // 4101003
                return new int[] { 47 };       // claw
            case Bandit.DAGGER_BOOSTER:   // 4201002
                return new int[] { 33 };       // dagger
            case Brawler.KNUCKLER_BOOSTER:// 5101006
                return new int[] { 48 };       // knuckle
            case Gunslinger.GUN_BOOSTER:  // 5201003
                return new int[] { 49 };       // gun
            default:
                return null;
        }
    }

    /**
     * Server-side guard: reject a skill unless the equipped weapon satisfies
     * its booster family or WZ `weapon`/`weapon2` requirement. Mirrors the
     * client's SkillData::is_weapon_allowed check.
     */
    private static boolean hasRequiredWeapon(Character chr, int skillid) {
        int[] cats = boosterWeaponCategories(skillid);
        Skill skill = SkillFactory.getSkill(skillid);
        boolean dataRequirement = skill != null && skill.hasWeaponRequirement();
        if (cats == null && !dataRequirement) {
            return true;
        }
        Item weapon = chr.getInventory(InventoryType.EQUIPPED).getItem((short) -11);
        if (weapon == null) {
            return false;
        }
        int cat = (weapon.getItemId() / 10000) % 100;
        if (cats != null) {
            for (int allowed : cats) {
                if (cat == allowed) {
                    return true;
                }
            }
        }
        return dataRequirement && skill.isWeaponAllowed(cat);
    }

    /**
     * 急速射 (5221007) and 重量炮击 (5221008) only exist while riding the battleship.
     */
    private static boolean requiresBattleship(int skillid) {
        return skillid == Corsair.BATTLESHIP_CANNON || skillid == Corsair.BATTLESHIP_TORPEDO;
    }

    /**
     * Skills usable while riding the battleship, matching the 武装 (5221006) description:
     * 武装, 投弹攻击, 速射, 烈焰喷射, 寒冰喷射, 海鸥空袭, 章鱼炮台, 冒险岛勇士, 勇士的意志,
     * plus 急速射/重量炮击 whose own descriptions require the battleship state.
     */
    private static boolean isAllowedWhileRidingBattleship(int skillid) {
        switch (skillid) {
            case Corsair.BATTLE_SHIP:        // 5221006 武装
            case Gunslinger.GRENADE:         // 5201002 投弹攻击
            case Gunslinger.GUN_BOOSTER:     // 5201003 速射
            case Corsair.BATTLESHIP_CANNON:  // 5221007 急速射
            case Corsair.BATTLESHIP_TORPEDO: // 5221008 重量炮击
            case Outlaw.FLAME_THROWER:       // 5211004 烈焰喷射
            case Outlaw.ICE_SPLITTER:        // 5211005 寒冰喷射
            case Outlaw.GAVIOTA:             // 5211002 海鸥空袭
            case Outlaw.OCTOPUS:             // 5211001 章鱼炮台
            case Corsair.MAPLE_WARRIOR:      // 66601 冒险岛勇士
            case 66602:                      // 勇士的意志
                return true;
            default:
                return false;
        }
    }

    @Override
    public final void handlePacket(InPacket p, Client c) {
        Character chr = c.getPlayer();
        p.readInt();
        chr.getAutobanManager().setTimestamp(4, Server.getInstance().getCurrentTimestamp(), 28);
        int skillid = p.readInt();
        
        /*
        if ((!GameConstants.isPqSkillMap(chr.getMapId()) && GameConstants.isPqSkill(skillid)) || (!chr.isGM() && GameConstants.isGMSkills(skillid)) || (!GameConstants.isInJobTree(skillid, chr.getJob().getId()) && !chr.isGM())) {
        	AutobanFactory.PACKET_EDIT.alert(chr, chr.getName() + " tried to packet edit skills.");
        	FilePrinter.printError(FilePrinter.EXPLOITS + chr.getName() + ".txt", chr.getName() + " tried to use skill " + skillid + " without it being in their job.");
    		c.disconnect(true, false);
            return;
        }
        */

        Point pos = null;
        int __skillLevel = p.readByte();
        Skill skill = SkillFactory.getSkill(skillid);
        int skillLevel = chr.getSkillLevel(skill);
        if (skillid % 10000000 == 1010 || skillid % 10000000 == 1011) {
            if (chr.getDojoEnergy() < 10000) { // PE hacking or maybe just lagging
                return;
            }
            skillLevel = 1;
            chr.setDojoEnergy(0);
            c.sendPacket(PacketCreator.getEnergy("energy", chr.getDojoEnergy()));
            c.sendPacket(PacketCreator.serverNotice(5, "As you used the secret skill, your energy bar has been reset."));
        }
        if (skillLevel == 0 || skillLevel != __skillLevel) {
            return;
        }

        if (chr.getBuffedValue(BuffStat.DARKSIGHT) != null) {
            c.sendPacket(PacketCreator.enableActions());
            return;
        }

        boolean ridingBattleship = chr.isRidingBattleship();
        if (requiresBattleship(skillid) && !ridingBattleship) {
            c.sendPacket(PacketCreator.enableActions());
            return;
        }
        if (ridingBattleship && !isAllowedWhileRidingBattleship(skillid)) {
            c.sendPacket(PacketCreator.enableActions());
            return;
        }
        if (skillid == Marauder.SHOCKWAVE && !chr.isSkillMorphed()) {
            c.sendPacket(PacketCreator.enableActions());
            return;
        }
        if (chr.isSkillBlockedByTransformation(skillid)) {
            c.sendPacket(PacketCreator.enableActions());
            return;
        }

        if (!hasRequiredWeapon(chr, skillid)) {
            c.sendPacket(PacketCreator.enableActions());
            return;
        }

        StatEffect effect = skill.getEffect(skillLevel);
        if (effect.getCooldown() > 0) {
            if (chr.skillIsCooling(skillid)) {
                return;
            } else if (skillid != Corsair.BATTLE_SHIP) {
                int cooldownTime = effect.getCooldown();
                if (StatEffect.isHerosWill(skillid) && YamlConfig.config.server.USE_FAST_REUSE_HERO_WILL) {
                    cooldownTime /= 60;
                }

                c.sendPacket(PacketCreator.skillCooldown(skillid, cooldownTime));
                chr.addCooldown(skillid, System.currentTimeMillis(), SECONDS.toMillis(cooldownTime));
            }
        }
        if (skillid == Hero.MONSTER_MAGNET || skillid == Paladin.MONSTER_MAGNET || skillid == DarkKnight.MONSTER_MAGNET) { // Monster Magnet
            int num = p.readInt();
            for (int i = 0; i < num; i++) {
                int mobOid = p.readInt();
                byte success = p.readByte();
                chr.getMap().broadcastMessage(chr, PacketCreator.catchMonster(mobOid, success), false);
                Monster monster = chr.getMap().getMonsterByOid(mobOid);
                if (monster != null) {
                    if (!monster.isBoss()) {
                        monster.aggroClearDamages();
                        monster.aggroMonsterDamage(chr, 1);

                        // thanks onechord for pointing out Magnet crashing the caster (issue would actually happen upon failing to catch mob)
                        // thanks Conrad for noticing Magnet crashing when trying to pull bosses and fixed mobs
                        monster.aggroSwitchController(chr, true);
                    }
                }
            }
            byte direction = p.readByte();   // thanks MedicOP for pointing some 3rd-party related issues with Magnet
            chr.getMap().broadcastMessage(chr, PacketCreator.showBuffEffect(chr.getId(), skillid, chr.getSkillLevel(skillid), 1, direction), false);
            c.sendPacket(PacketCreator.enableActions());
            return;
        } else if (skillid == Brawler.MP_RECOVERY) {// MP Recovery
            Skill s = SkillFactory.getSkill(skillid);
            StatEffect ef = s.getEffect(chr.getSkillLevel(s));

            int lose = chr.safeAddHP(-1 * (chr.getCurrentMaxHp() / ef.getX()));
            int gain = -lose * (ef.getY() / 100);
            chr.addMP(gain);
        } else if (skillid == SuperGM.HEAL_PLUS_DISPEL) {
            p.skip(11);
            chr.getMap().broadcastMessage(chr, PacketCreator.showBuffEffect(chr.getId(), skillid, chr.getSkillLevel(skillid)), false);
        } else if (skillid % 10000000 == 1004) {
            p.readShort();
        }

        if (p.available() == 5) {
            pos = new Point(p.readShort(), p.readShort());
        }
        if (chr.isAlive()) {
            if (skill.getId() != Priest.MYSTIC_DOOR) {
                if (skill.getId() % 10000000 != 1005) {
                    if (skill.getEffect(skillLevel).applyTo(chr, pos) && skillid == Hermit.FLASH_JUMP) {
                        // 二段跳's Flying ring is drawn by the caster's own client; echo the cast so
                        // other players in the map show the same effect.
                        chr.getMap().broadcastMessage(chr, PacketCreator.showBuffEffect(chr.getId(), skillid, chr.getSkillLevel(skillid), 1, (byte) 3), false);
                    }
                } else {
                    skill.getEffect(skillLevel).applyEchoOfHero(chr);
                }
            } else {
                if (c.tryacquireClient()) {
                    try {
                        if (chr.canDoor()) {
                            chr.cancelMagicDoor();
                            skill.getEffect(skillLevel).applyTo(chr, pos);
                        } else {
                            chr.message("Please wait 5 seconds before casting Mystic Door again.");
                        }
                    } finally {
                        c.releaseClient();
                    }
                }

                c.sendPacket(PacketCreator.enableActions());
            }
        } else {
            c.sendPacket(PacketCreator.enableActions());
        }
    }
}