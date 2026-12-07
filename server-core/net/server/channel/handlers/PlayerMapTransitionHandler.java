/*
    This file is part of the HeavenMS MapleStory Server
    Copyleft (L) 2016 - 2019 RonanLana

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
import net.AbstractPacketHandler;
import net.packet.InPacket;
import server.life.Monster;
import server.maps.MapleMap;
import server.maps.MapObject;
import tools.PacketCreator;
import tools.Pair;

import java.util.Collections;
import java.util.List;

/**
 * @author Ronan
 */
public final class PlayerMapTransitionHandler extends AbstractPacketHandler {

    @Override
    public final void handlePacket(InPacket p, Client c) {
        Character chr = c.getPlayer();
        if (chr == null || chr.getClient() != c) {
            return;
        }
        // New clients report the field whose first fully bright frame was presented. Reject
        // stale/malformed acknowledgements; legacy empty packets can finish ordinary map changes
        // but cannot start a pending login buff clock.
        if (p.available() != 0 && p.available() != Integer.BYTES) {
            return;
        }
        boolean visibleReady = p.available() == Integer.BYTES;
        int visibleMapId = visibleReady ? p.readInt() : chr.getMapId();
        if (visibleMapId != chr.getMapId()) {
            return;
        }
        chr.setMapTransitionComplete();
        if (visibleReady && chr.restoreBuffsAfterVisible(c, visibleMapId)) {
            chr.buffExpireTask();
            chr.updateCouponRates();
            chr.sendActiveBuffs();
            chr.spawnRestoredBuffSummons();

            // The map-entry broadcast ran before the paused buffs were active.
            Integer magnet = chr.getBuffedValue(BuffStat.MESO_MAGNET);
            if (!chr.isHidden() && magnet != null) {
                chr.getMap().broadcastMessage(chr, PacketCreator.giveForeignBuff(chr.getId(),
                        Collections.singletonList(new Pair<>(BuffStat.MESO_MAGNET, magnet))), false);
            }
        }

        int beaconid = chr.getBuffSource(BuffStat.HOMING_BEACON);
        if (beaconid != -1) {
            chr.cancelBuffStats(BuffStat.HOMING_BEACON);

            final List<Pair<BuffStat, Integer>> stat = Collections.singletonList(new Pair<>(BuffStat.HOMING_BEACON, 0));
            chr.sendPacket(PacketCreator.giveBuff(1, beaconid, stat));
        }

        if (!chr.isHidden()) {  // thanks Lame (Conrad) for noticing hidden characters controlling mobs
            MapleMap map = chr.getMap();
            // The entry broadcast (sendObjectPlacement) already spawned every mob in view range
            // from the controller-reported server position. Destroying and respawning them all
            // here made the whole map visibly snap back to those coordinates and re-roll its
            // wander the moment the field became visible. Only mobs this client has not been
            // shown yet need spawn data; existing ones keep their on-screen state and statuses.
            for (MapObject mo : map.getMonsters()) {
                Monster m = (Monster) mo;
                if (!chr.isMapObjectVisible(m)
                        && (m.getSpawnEffect() == 0 || m.getHp() < m.getMaxHp())) {     // avoid effect-spawning mobs
                    m.sendSpawnData(c);
                    chr.addVisibleMapObject(m);
                }
            }

            // Share the mobs between everyone on the map instead of accumulating them on one client.
            map.rebalanceMonsterControllers();
        }
    }
}