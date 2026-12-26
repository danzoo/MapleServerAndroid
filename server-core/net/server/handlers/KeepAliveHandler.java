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
package net.server.handlers;

import client.Client;
import net.PacketHandler;
import net.packet.InPacket;
import tools.PacketCreator;

public class KeepAliveHandler implements PacketHandler {
    @Override
    public void handlePacket(InPacket p, Client c) {
        c.pongReceived();

        // A PONG with a body is the client's latency probe: echoing the number back in a PING lets
        // the client time the round trip itself.
        if (p.available() >= Integer.BYTES) {
            c.sendPacket(PacketCreator.getPing(p.readInt()));
        }
    }

    @Override
    public boolean validateState(Client c) {
        return true;
    }
}
