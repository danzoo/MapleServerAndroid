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

import client.Character;
import client.Client;
import config.YamlConfig;
import net.packet.InPacket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import server.life.*;
import server.maps.MapObject;
import server.maps.MapObjectType;
import server.maps.MapleMap;
import tools.PacketCreator;
import tools.exceptions.EmptyMovementException;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

import android.graphics.Point;

/**
 * @author Danny (Leifde)
 * @author ExtremeDevilz
 * @author Ronan (HeavenMS)
 */
public final class MoveLifeHandler extends AbstractMovementPacketHandler {
    private static final Logger log = LoggerFactory.getLogger(MoveLifeHandler.class);

    @Override
    public void handlePacket(InPacket p, Client c) {
        Character player = c.getPlayer();
        MapleMap map = player.getMap();

        if (player.isChangingMaps()) {  // thanks Lame for noticing mob movement shuffle (mob OID on different maps) happening on map transitions
            return;
        }

        int objectid = p.readInt();
        short moveid = p.readShort();
        MapObject mmo = map.getMapObject(objectid);
        if (mmo == null || mmo.getType() != MapObjectType.MONSTER) {
            return;
        }

        Monster monster = (Monster) mmo;
        List<Character> banishPlayers = null;

        byte pNibbles = p.readByte();
        byte rawActivity = p.readByte();
        int skillId = p.readByte() & 0xff;
        int skillLv = p.readByte() & 0xff;
        short pOption = p.readShort();
        p.skip(8);

        Boolean aggro = monster.aggroMoveLifeUpdate(player);
        if (aggro == null) {
            return;
        }

        boolean isAttack = inRangeInclusive(rawActivity, 24, 41);
        boolean isSkill = inRangeInclusive(rawActivity, 42, 59);

        int useSkillId = 0;
        int useSkillLevel = 0;

        if (isSkill) {
            useSkillId = skillId;
            useSkillLevel = skillLv;

            if (aggro && monster.hasSkill(useSkillId, useSkillLevel)) {
                Optional<MobSkillType> mobSkillType = MobSkillType.from(useSkillId);
                Optional<MobSkill> mobSkillOpt = mobSkillType.isPresent()
                        ? MobSkillFactory.getMobSkill(mobSkillType.get(), useSkillLevel)
                        : Optional.empty();

                if (mobSkillOpt.isPresent()) {
                    MobSkill toUse = mobSkillOpt.get();
                    if (meetsSkillHpRequirement(monster, toUse)
                            && monster.canUseSkill(toUse, true)) {
                        int animationTime = MonsterInformationProvider.getInstance()
                                .getMobSkillAnimationTime(toUse);
                        if (animationTime > 0 && toUse.getType() != MobSkillType.BANISH) {
                            toUse.applyDelayedEffect(player, monster, true, animationTime);
                        } else {
                            banishPlayers = new LinkedList<>();
                            toUse.applyEffect(player, monster, true, banishPlayers);
                        }
                    }
                }
            }
        } else if (isAttack) {
            if (!aggro) {
                rawActivity = -1;
                pOption = 0;
            } else {
                int castPos = (rawActivity - 24) / 2;
                int atkStatus = monster.canUseAttack(castPos, false);
                if (atkStatus < 1) {
                    rawActivity = -1;
                    pOption = 0;
                }
            }
        }

        boolean nextMovementCouldBeSkill = !(isSkill || (pNibbles != 0));
        MobSkill nextUse = null;
        int nextSkillId = 0;
        int nextSkillLevel = 0;
        int mobMp = monster.getMp();
        if (aggro && nextMovementCouldBeSkill && monster.hasAnySkill()) {
            MobSkillId skillToUse = monster.getRandomSkill();
            if (skillToUse != null) {
                MobSkill candidate = MobSkillFactory
                        .getMobSkill(skillToUse.type(), skillToUse.level())
                        .orElse(null);
                if (candidate != null
                        && meetsSkillHpRequirement(monster, candidate)
                        && monster.canUseSkill(candidate, false)
                        && mobMp >= candidate.getMpCon()) {
                    nextUse = candidate;
                    nextSkillId = skillToUse.type().getId();
                    nextSkillLevel = skillToUse.level();
                }
            }
        }

        p.readByte();
        p.readInt(); // whatever
        short start_x = p.readShort(); // hmm.. startpos?
        short start_y = p.readShort(); // hmm...
        Point startPos = new Point(start_x, start_y - 2);
        Point serverStartPos = new Point(monster.getPosition());

        if (nextUse != null) {
            c.sendPacket(PacketCreator.moveMonsterResponse(objectid, moveid, mobMp, aggro, nextSkillId, nextSkillLevel));
        } else {
            c.sendPacket(PacketCreator.moveMonsterResponse(objectid, moveid, mobMp, aggro));
        }


        try {
            int movementDataStart = p.getPosition();
            updatePosition(p, monster, -2);  // Thanks Doodle & ZERO傑洛 for noticing sponge-based bosses moving out of stage in case of no-offset applied
            serverStartPos = new Point(monster.getPosition());  // range-check from the updated spot
            long movementDataLength = p.getPosition() - movementDataStart; //how many bytes were read by updatePosition
            p.seek(movementDataStart);

            if (YamlConfig.config.server.USE_DEBUG_SHOW_RCVD_MVLIFE) {
                log.debug("{} rawAct: {}, opt: {}, skillId: {}, skillLv: {}, allowSkill: {}, mobMp: {}",
                        isSkill ? "SKILL" : (isAttack ? "ATTCK" : ""), rawActivity, pOption, useSkillId,
                        useSkillLevel, nextMovementCouldBeSkill, mobMp);
            }

            // Every player in the map must keep tracking the mob, not only those standing near its
            // new position. Otherwise a player who walks back into range sees a stale mob and the
            // first movement packet snaps it across the screen.
            map.broadcastMessage(player, PacketCreator.moveMonster(objectid, nextMovementCouldBeSkill, rawActivity, useSkillId, useSkillLevel, pOption, startPos, p, movementDataLength), false);
            //updatePosition(res, monster, -2); //does this need to be done after the packet is broadcast?
            map.moveMonster(monster, monster.getPosition());
        } catch (EmptyMovementException e) {
        }

        if (banishPlayers != null) {
            for (Character chr : banishPlayers) {
                chr.changeMapBanish(monster.getBanish());
            }
        }
    }

    private static boolean inRangeInclusive(Byte pVal, Integer pMin, Integer pMax) {
        return pVal >= pMin && pVal <= pMax;
    }

    private static boolean meetsSkillHpRequirement(Monster monster, MobSkill skill) {
        if (monster.getMaxHp() <= 0) {
            return true;
        }
        long hpPercent = (long) monster.getHp() * 100L / monster.getMaxHp();
        return hpPercent <= skill.getHP();
    }
}