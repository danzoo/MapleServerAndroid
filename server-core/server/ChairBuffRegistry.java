/*
    This file is part of the OdinMS Maple Story Server
    Copyright (C) 2008 Patrick Huy <patrick.huy@frz.cc>
               Matthias Butz <matze@odinms.de>
               Jan Christian Meyer <vimes@odinms.de>

    This program is free software: you can redistribute it and/or modify
    it under the terms of the GNU Affero General Public License as
    published by the Free Software Foundation version 3 as published by
    the Free Software Foundation.

    This program is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU Affero General Public License for more details.

    You should have received a copy of the GNU Affero General Public License
    along with this program.  If not, see <http://www.gnu.org/licenses/>.
*/
package server;

import client.BuffStat;
import tools.Pair;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Per-chair sit triggers: how long a player must stay seated before a timed stat buff is granted.
 * A chair with no registration here only heals, per its recoveryHP/recoveryMP item data.
 */
public final class ChairBuffRegistry {
    public static final class Trigger {
        public final long sitDelayMs;
        public final List<Pair<BuffStat, Integer>> statups;
        public final int durationMs;

        public Trigger(long sitDelayMs, List<Pair<BuffStat, Integer>> statups, int durationMs) {
            this.sitDelayMs = sitDelayMs;
            this.statups = statups;
            this.durationMs = durationMs;
        }
    }

    private static final Map<Integer, Trigger> TRIGGERS = new HashMap<>();

    static {
        // Example, left commented until a chair is actually designed around it: sit on the Relaxer
        // for 10 seconds and gain +10 weapon attack for 10 minutes.
        // register(3010000, new Trigger(10_000,
        //         java.util.Collections.singletonList(new Pair<>(BuffStat.WATK, 10)), 600_000));
    }

    private ChairBuffRegistry() {
    }

    public static void register(int chairItemId, Trigger trigger) {
        TRIGGERS.put(chairItemId, trigger);
    }

    public static Trigger get(int chairItemId) {
        return TRIGGERS.get(chairItemId);
    }

    // The buff itself, keyed by the chair item so the buff icon and the cancel path agree on one
    // sourceid. Null when the chair carries no trigger.
    public static StatEffect buildEffect(int chairItemId) {
        Trigger trigger = TRIGGERS.get(chairItemId);
        if (trigger == null) {
            return null;
        }
        return StatEffect.createSyntheticBuff(chairItemId, trigger.durationMs, trigger.statups);
    }
}
