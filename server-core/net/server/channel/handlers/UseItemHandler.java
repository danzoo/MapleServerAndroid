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

import android.graphics.Point;
import client.Character;
import client.Client;
import client.Disease;
import client.inventory.InventoryType;
import client.inventory.Item;
import client.inventory.manipulator.InventoryManipulator;
import constants.id.ItemId;
import constants.inventory.ItemConstants;
import net.AbstractPacketHandler;
import net.packet.InPacket;
import server.ItemInformationProvider;
import server.StatEffect;
import tools.PacketCreator;

/**
 * @author Matze
 */
public final class UseItemHandler extends AbstractPacketHandler {
    @Override
    public final void handlePacket(InPacket p, Client c) {
        Character chr = c.getPlayer();

        if (!chr.isAlive()) {
            c.sendPacket(PacketCreator.enableActions());
            return;
        }
        ItemInformationProvider ii = ItemInformationProvider.getInstance();
        p.readInt();
        short slot = p.readShort();
        int itemId = p.readInt();
        Item toUse = chr.getInventory(InventoryType.USE).getItem(slot);
        if (toUse != null && toUse.getQuantity() > 0 && toUse.getItemId() == itemId) {
            if (ItemConstants.isThrowingStar(itemId) || ItemConstants.isArrow(itemId)
                    || ItemConstants.isBullet(itemId)) {
                chr.selectProjectile(slot, itemId);
                c.sendPacket(PacketCreator.enableActions());
                return;
            }
            if (itemId == ItemId.ALL_CURE_POTION) {
                chr.dispelDebuffs();
                remove(c, slot);
                return;
            } else if (itemId == ItemId.EYEDROP) {
                chr.dispelDebuff(Disease.DARKNESS);
                remove(c, slot);
                return;
            } else if (itemId == ItemId.TONIC) {
                chr.dispelDebuff(Disease.WEAKEN);
                chr.dispelDebuff(Disease.SLOW);
                remove(c, slot);
                return;
            } else if (itemId == ItemId.HOLY_WATER) {
                chr.dispelDebuff(Disease.SEAL);
                chr.dispelDebuff(Disease.CURSE);
                remove(c, slot);
                return;
            } else if (ItemConstants.isReturnScroll(itemId)) {
                if (ii.getItemEffect(toUse.getItemId()).applyTo(chr)) {
                    remove(c, slot);
                } else {
                    chr.dropMessage(5, "现在没有可以返回的地图。");
                    c.sendPacket(PacketCreator.enableActions());
                }
                return;
            } else if (ItemConstants.isTownScroll(itemId)) {
                int returnMapId = chr.getMapId();
                Point returnPosition = new Point(chr.getPosition().x, chr.getPosition().y);
                boolean canReturn = !isOnRopeOrInAir(chr);

                if (ii.getItemEffect(toUse.getItemId()).applyTo(chr)) {
                    // Only real town scrolls (2030000-2030099) leave a return point, not the 2031xxx ticket items.
                    if (canReturn && itemId < ItemId.RETURN_SCROLL && chr.getMapId() != returnMapId) {
                        chr.setReturnScrollPoint(returnMapId, returnPosition);
                    }
                    remove(c, slot);
                }
                return;
            }

            remove(c, slot);

            if (toUse.getItemId() != ItemId.HAPPY_BIRTHDAY) {
                ii.getItemEffect(toUse.getItemId()).applyTo(chr);
            } else {
                StatEffect mse = ii.getItemEffect(toUse.getItemId());
                for (Character player : chr.getMap().getCharacters()) {
                    mse.applyTo(player);
                }
            }
        }
    }

    private void remove(Client c, short slot) {
        InventoryManipulator.removeFromSlot(c, InventoryType.USE, slot, (short) 1, false);
        c.sendPacket(PacketCreator.enableActions());
    }

    // Client Char::State values carried in the movement stance byte (+1 when facing left):
    // 6 = FALL (mid-air), 14 = LADDER, 16 = ROPE.
    private static final int STANCE_FALL = 6;
    private static final int STANCE_LADDER = 14;
    private static final int STANCE_ROPE = 16;

    private static boolean isOnRopeOrInAir(Character chr) {
        int state = chr.getStance() & ~1;
        return state == STANCE_FALL || state == STANCE_LADDER || state == STANCE_ROPE;
    }
}
