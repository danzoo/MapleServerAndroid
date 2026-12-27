package net.server.channel.handlers;

import android.graphics.Point;
import client.Client;
import net.AbstractPacketHandler;
import net.packet.InPacket;
import server.quest.RyanPetQuest;

public final class WildPetTouchHandler extends AbstractPacketHandler {
    @Override
    public final void handlePacket(InPacket p, Client c) {
        int oid = p.readInt();
        int x = p.readInt();
        int y = p.readInt();
        RyanPetQuest.onWildPetTouch(c.getPlayer(), oid, new Point(x, y));
    }
}
