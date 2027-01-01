package server.quest;

import android.graphics.Point;
import client.Character;
import client.Client;
import client.QuestStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import server.TimerManager;
import server.life.SpawnPoint;
import server.maps.MapleMap;
import tools.PacketCreator;
import tools.Randomizer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Quest 2188 "瑞恩的宠物": stay in the dangerous forest (50000) for 30 seconds, catch the wild pet
 * that shows up, then hand it in at Ryan (12101) in Amherst (1000000) to receive that same pet.
 */
public final class RyanPetQuest {
    private static final Logger log = LoggerFactory.getLogger(RyanPetQuest.class);

    public static final int QUEST_ID = 2188;
    public static final int FOREST_MAP_ID = 50000;
    public static final long WAIT_MILLIS = 30_000L;

    // Quest progress ids stored in questprogress for quest 2188.
    public static final int PROGRESS_FOUND = 0;
    public static final int PROGRESS_PET = 1;

    // Dog, brown/black cats, pink/white/black rabbits, husky, turkey, mystic rooster:
    // the client/sprite ids from Item.wz/Pet and String.wz/Pet.img.
    private static final int[] PET_ITEM_IDS = {5000001, 5000000, 5000004, 5000002, 5000005, 5000034, 5000006, 5000022, 5000653};
    // Panda (5000008) is rare: 1% chance, otherwise uniform among PET_ITEM_IDS.
    private static final int RARE_PET_ITEM_ID = 5000008;
    private static final int RARE_PET_CHANCE_PERCENT = 1;

    private static final AtomicInteger NEXT_PET_OID = new AtomicInteger(1_000_000);
    private static final Map<Integer, Session> SESSIONS = new ConcurrentHashMap<>();

    private RyanPetQuest() {
    }

    private static final class Session {
        final Character chr;
        ScheduledFuture<?> timer;
        boolean spawned;
        boolean caught;
        int petOid;
        int petItemId;

        Session(Character chr) {
            this.chr = chr;
        }

        void cancelTimer() {
            if (timer != null) {
                timer.cancel(false);
                timer = null;
            }
        }
    }

    public static boolean isSearching(Character chr) {
        QuestStatus qs = chr.getQuest(QUEST_ID);
        return qs.getStatus() == QuestStatus.Status.STARTED && !"1".equals(qs.getProgress(PROGRESS_FOUND));
    }

    /**
     * The species chosen the first time the pet appeared for this quest attempt, or 0 when it has
     * not appeared yet. Stored in quest progress so leaving the map, relogging or changing channel
     * cannot reroll it.
     */
    private static int storedPetId(Character chr) {
        QuestStatus qs = chr.getQuest(QUEST_ID);
        try {
            int petId = Integer.parseInt(qs.getProgress(PROGRESS_PET));
            if (petId == RARE_PET_ITEM_ID) {
                return petId;
            }
            for (int allowed : PET_ITEM_IDS) {
                if (allowed == petId) {
                    return petId;
                }
            }
        } catch (NumberFormatException ignored) {
        }
        return 0;
    }

    public static void onMapEnter(Character chr) {
        if (chr == null || chr.getMapId() != FOREST_MAP_ID || !isSearching(chr)) {
            return;
        }

        Session previous = SESSIONS.remove(chr.getId());
        if (previous != null) {
            synchronized (previous) {
                previous.cancelTimer();
            }
        }

        Session session = new Session(chr);
        SESSIONS.put(chr.getId(), session);
        synchronized (session) {
            session.timer = TimerManager.getInstance().schedule(() -> spawnPet(chr.getId()), WAIT_MILLIS);
        }
    }

    public static void onMapLeave(Character chr) {
        if (chr == null) {
            return;
        }

        Session session = SESSIONS.remove(chr.getId());
        if (session == null) {
            return;
        }

        synchronized (session) {
            session.cancelTimer();
            if (session.spawned && !session.caught) {
                Client client = chr.getClient();
                if (client != null) {
                    client.sendPacket(PacketCreator.wildPetRemove(session.petOid));
                }
                session.spawned = false;
            }
        }
    }

    private static void spawnPet(int chrId) {
        Session session = SESSIONS.get(chrId);
        if (session == null) {
            return;
        }

        try {
            synchronized (session) {
                session.timer = null;
                if (session.spawned || session.caught) {
                    return;
                }

                Character chr = session.chr;
                if (chr == null || chr.getClient() == null || chr.getMapId() != FOREST_MAP_ID || !isSearching(chr)) {
                    SESSIONS.remove(chrId, session);
                    return;
                }

                MapleMap map = chr.getMap();
                SpawnPoint spawnPoint = map == null ? null : map.getRandomMonsterSpawnPoint();
                if (spawnPoint == null) {
                    return;
                }

                int petItemId = storedPetId(chr);
                if (petItemId == 0) {
                    petItemId = Randomizer.nextInt(100) < RARE_PET_CHANCE_PERCENT
                                        ? RARE_PET_ITEM_ID
                                        : PET_ITEM_IDS[Randomizer.nextInt(PET_ITEM_IDS.length)];
                    chr.setQuestProgress(QUEST_ID, PROGRESS_PET, String.valueOf(petItemId));
                }
                int oid = NEXT_PET_OID.getAndIncrement();
                Point pos = new Point(spawnPoint.getPosition());
                int fh = spawnPoint.getFh();

                session.spawned = true;
                session.petOid = oid;
                session.petItemId = petItemId;
                chr.sendPacket(PacketCreator.wildPetSpawn(oid, petItemId, pos, fh));
                chr.dropMessage(9, "好像有一只小动物跑出来了……");
            }
        } catch (Exception e) {
            log.error("Failed to spawn Ryan's pet for character {}", chrId, e);
        }
    }

    public static void onWildPetTouch(Character chr, int oid, Point reportedPos) {
        if (chr == null || chr.getMapId() != FOREST_MAP_ID) {
            return;
        }

        Session session = SESSIONS.get(chr.getId());
        if (session == null) {
            return;
        }

        synchronized (session) {
            if (!session.spawned || session.caught || session.petOid != oid) {
                return;
            }

            if (!isSearching(chr)) {
                session.spawned = false;
                chr.sendPacket(PacketCreator.wildPetRemove(oid));
                return;
            }

            if (reportedPos != null) {
                Point playerPos = chr.getPosition();
                if (Math.abs(playerPos.x - reportedPos.x) > 400 || Math.abs(playerPos.y - reportedPos.y) > 400) {
                    return;
                }
            }

            session.caught = true;
            session.spawned = false;
            session.cancelTimer();

            int petItemId = session.petItemId;
            chr.sendPacket(PacketCreator.wildPetRemove(oid));
            chr.setQuestProgress(QUEST_ID, PROGRESS_FOUND, "1");
            chr.setQuestProgress(QUEST_ID, PROGRESS_PET, String.valueOf(petItemId));
            chr.dropMessage(5, "找到了瑞恩的宠物！回去把它交给彩虹村的瑞恩吧。");
        }
    }
}
