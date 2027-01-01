package database;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import net.server.Server;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import server.EquipAffix;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class MapleDBHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "cosmic";
    private static String DATABASE_PATH = "";
    private static final int DATABASE_VERSION = 1;
    private static MapleDBHelper sInstance;
    private static final Logger log = LoggerFactory.getLogger(MapleDBHelper.class);
    private MapleDBHelper() {
        super(Server.getInstance().getContext(), DATABASE_NAME, null, DATABASE_VERSION);
        DATABASE_PATH = Server.getInstance().getContext().getDatabasePath(DATABASE_NAME).getPath();
    }

    public void createDataBase() throws IOException {
        //If the database does not exist, copy it from the assets.
        boolean mDataBaseExist = checkDataBase();
        if(!mDataBaseExist)
        {
            try {
                //Copy the database from assests
                copyDataBase();
                mDataBaseExist = true;
            } catch (IOException mIOException) {
                log.error("createDataBase IOException", mIOException);
                throw new Error("ErrorCopyingDataBase");
            }
        }
        migrateInventoryTypes();
        migrateOfflineState();
        migrateCharacterEar();
        migrateEquipScrollDeltas();
        migrateEquipAffix();
        migrateEquipCriticalStats();
        migrateEquipDetailStats();
        migrateEquipAffixTables();
        migrateEquipAffixStatLabels();
        migratePetAcquireInfo();
        migrateMonsterBookKills();
        EquipAffix.loadFromDatabase(getWritableDatabase());
    }

    private void migrateMonsterBookKills() {
        SQLiteDatabase db = getWritableDatabase();
        db.execSQL("CREATE TABLE IF NOT EXISTS monsterbook_kills ("
            + "charid INTEGER NOT NULL, mobid INTEGER NOT NULL, kills INTEGER NOT NULL DEFAULT 0, "
            + "PRIMARY KEY (charid, mobid))");
    }

    private void migratePetAcquireInfo() {
        SQLiteDatabase db = getWritableDatabase();
        java.util.Set<String> existing = new java.util.HashSet<>();
        try (android.database.Cursor cursor = db.rawQuery("PRAGMA table_info(pets)", null)) {
            while (cursor.moveToNext()) {
                existing.add(cursor.getString(cursor.getColumnIndexOrThrow("name")));
            }
        }
        if (!existing.contains("acquired_at")) {
            db.execSQL("ALTER TABLE pets ADD COLUMN acquired_at INTEGER NOT NULL DEFAULT 0");
        }
        if (!existing.contains("acquired_source")) {
            db.execSQL("ALTER TABLE pets ADD COLUMN acquired_source INTEGER NOT NULL DEFAULT 0");
        }
    }

    private void migrateEquipAffixStatLabels() {
        SQLiteDatabase db = getWritableDatabase();
        if (!tableExists(db, "equip_affix_bonuses")) {
            return;
        }
        db.execSQL("UPDATE equip_affix_bonuses SET stat = '力量' WHERE stat = 'STR'");
        db.execSQL("UPDATE equip_affix_bonuses SET stat = '敏捷' WHERE stat = 'DEX'");
        db.execSQL("UPDATE equip_affix_bonuses SET stat = '智力' WHERE stat = 'INT'");
        db.execSQL("UPDATE equip_affix_bonuses SET stat = '幸运' WHERE stat = 'LUK'");
    }

    private void migrateEquipAffixTables() {
        SQLiteDatabase db = getWritableDatabase();
        if (tableExists(db, "equip_affix_affixes")) {
            return;
        }
        db.beginTransaction();
        try {
            runSqlAsset(db, "sql/equip_affix_init.sql");
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private boolean tableExists(SQLiteDatabase db, String tableName) {
        try (Cursor cursor = db.rawQuery(
                "SELECT name FROM sqlite_master WHERE type = 'table' AND name = ?", new String[]{tableName})) {
            return cursor.moveToFirst();
        }
    }

    private void runSqlAsset(SQLiteDatabase db, String assetPath) {
        try (InputStream in = Server.getInstance().getContext().getAssets().open(assetPath);
             BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            StringBuilder statement = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("--")) {
                    continue;
                }
                statement.append(line).append('\n');
                if (trimmed.endsWith(";")) {
                    int end = statement.length() - 2;
                    while (end >= 0 && Character.isWhitespace(statement.charAt(end))) {
                        end--;
                    }
                    db.execSQL(statement.substring(0, end).toString());
                    statement.setLength(0);
                }
            }
            if (!statement.toString().trim().isEmpty()) {
                db.execSQL(statement.toString().trim());
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read SQL asset: " + assetPath, e);
        }
    }

    private void migrateEquipDetailStats() {
        SQLiteDatabase db = getWritableDatabase();
        String[] columns = {
                "finaldamage", "bossdamage", "ignoredefense", "damageresistance",
                "knockbackresistance", "statusresistance", "weaponmastery", "shelter"
        };
        java.util.Set<String> existing = new java.util.HashSet<>();
        try (android.database.Cursor cursor = db.rawQuery("PRAGMA table_info(inventoryequipment)", null)) {
            while (cursor.moveToNext()) {
                existing.add(cursor.getString(cursor.getColumnIndexOrThrow("name")));
            }
        }
        for (String column : columns) {
            if (!existing.contains(column)) {
                db.execSQL("ALTER TABLE inventoryequipment ADD COLUMN " + column + " INTEGER NOT NULL DEFAULT 0");
            }
        }
    }

    private void migrateEquipCriticalStats() {
        SQLiteDatabase db = getWritableDatabase();
        boolean hasCriticalRate = false;
        boolean hasCriticalDamage = false;
        try (android.database.Cursor columns = db.rawQuery("PRAGMA table_info(inventoryequipment)", null)) {
            while (columns.moveToNext()) {
                String name = columns.getString(columns.getColumnIndexOrThrow("name"));
                if ("criticalrate".equals(name)) {
                    hasCriticalRate = true;
                } else if ("criticaldamage".equals(name)) {
                    hasCriticalDamage = true;
                }
            }
        }
        if (!hasCriticalRate) {
            db.execSQL("ALTER TABLE inventoryequipment ADD COLUMN criticalrate INTEGER NOT NULL DEFAULT 0");
        }
        if (!hasCriticalDamage) {
            db.execSQL("ALTER TABLE inventoryequipment ADD COLUMN criticaldamage INTEGER NOT NULL DEFAULT 0");
        }
    }

    private void migrateEquipAffix() {
        SQLiteDatabase db = getWritableDatabase();
        boolean hasAffix = false;
        boolean hasAffixValues = false;
        try (android.database.Cursor columns = db.rawQuery("PRAGMA table_info(inventoryequipment)", null)) {
            while (columns.moveToNext()) {
                String name = columns.getString(columns.getColumnIndexOrThrow("name"));
                if ("affix".equals(name)) {
                    hasAffix = true;
                } else if ("affixvalues".equals(name)) {
                    hasAffixValues = true;
                }
            }
        }
        if (!hasAffix) {
            db.execSQL("ALTER TABLE inventoryequipment ADD COLUMN affix TEXT NOT NULL DEFAULT ''");
        }
        if (!hasAffixValues) {
            db.execSQL("ALTER TABLE inventoryequipment ADD COLUMN affixvalues TEXT NOT NULL DEFAULT ''");
        }
    }

    private void migrateEquipScrollDeltas() {
        SQLiteDatabase db = getWritableDatabase();
        boolean hasColumn = false;
        try (android.database.Cursor columns = db.rawQuery("PRAGMA table_info(inventoryequipment)", null)) {
            while (columns.moveToNext()) {
                if ("scrolldeltas".equals(columns.getString(columns.getColumnIndexOrThrow("name")))) {
                    hasColumn = true;
                    break;
                }
            }
        }
        if (!hasColumn) {
            db.execSQL("ALTER TABLE inventoryequipment ADD COLUMN scrolldeltas TEXT NOT NULL DEFAULT ''");
        }
    }

    private void migrateCharacterEar() {
        SQLiteDatabase db = getWritableDatabase();
        boolean hasEar = false;
        try (android.database.Cursor columns = db.rawQuery("PRAGMA table_info(characters)", null)) {
            while (columns.moveToNext()) {
                if ("ear".equals(columns.getString(columns.getColumnIndexOrThrow("name")))) {
                    hasEar = true;
                    break;
                }
            }
        }
        if (!hasEar) {
            db.execSQL("ALTER TABLE characters ADD COLUMN ear INTEGER NOT NULL DEFAULT 0");
        }
    }

    private void migrateOfflineState() {
        SQLiteDatabase db = getWritableDatabase();
        db.execSQL("CREATE TABLE IF NOT EXISTS playerbuffs ("
            + "charid INTEGER NOT NULL, ordinal INTEGER NOT NULL, "
            + "sourceid INTEGER NOT NULL, sourcelevel INTEGER NOT NULL DEFAULT 0, "
            + "starttime INTEGER NOT NULL, expiretime INTEGER NOT NULL, "
            + "remainingtime INTEGER NOT NULL DEFAULT -1, "
            + "statvalues TEXT NOT NULL DEFAULT '{}', PRIMARY KEY (charid, sourceid))");
        boolean hasRemainingTime = false;
        try (android.database.Cursor columns = db.rawQuery("PRAGMA table_info(playerbuffs)", null)) {
            while (columns.moveToNext()) {
                if ("remainingtime".equals(columns.getString(columns.getColumnIndexOrThrow("name")))) {
                    hasRemainingTime = true;
                    break;
                }
            }
        }
        if (!hasRemainingTime) {
            db.execSQL("ALTER TABLE playerbuffs ADD COLUMN remainingtime INTEGER NOT NULL DEFAULT -1");
        }
    }

    // Idempotent migration for the dedicated scroll/ore inventories: move pre-existing scrolls
    // (USE, type 2) and ores (ETC, type 4) into SCROLL(7)/ORE(8). Runs on every start but matches
    // nothing once applied, so it is safe to repeat. The desktop SQLiteOpenHelper shim never calls
    // onUpgrade, so the migration must be driven from here instead of a version bump.
    private void migrateInventoryTypes() {
        SQLiteDatabase db = getWritableDatabase();
        db.execSQL("UPDATE inventoryitems SET inventorytype = 7 WHERE inventorytype = 2 "
            + "AND (itemid / 10000 = 204 OR itemid / 10000 = 234)");
        db.execSQL("UPDATE inventoryitems SET inventorytype = 8 WHERE inventorytype = 4 AND ("
            + "(itemid BETWEEN 4004000 AND 4004004) OR "
            + "(itemid BETWEEN 4010000 AND 4010007) OR "
            + "(itemid BETWEEN 4011000 AND 4011008) OR "
            + "(itemid BETWEEN 4020000 AND 4020008) OR "
            + "(itemid BETWEEN 4021000 AND 4021008) OR "
            + "itemid IN (4001018, 4001154, 4001197))");
    }

    private boolean checkDataBase() {
        File dbFile = Server.getInstance().getContext().getDatabasePath(DATABASE_NAME);
        return dbFile.exists();
    }

    private void copyDataBase() throws IOException {
        InputStream mInput = Server.getInstance().getContext().getAssets().open("sql/cosmic");
        String outFileName = DATABASE_PATH;
        OutputStream mOutput = new FileOutputStream(outFileName);
        byte[] mBuffer = new byte[1024];
        int mLength;
        while ((mLength = mInput.read(mBuffer))>0)
        {
            mOutput.write(mBuffer, 0, mLength);
        }
        mOutput.flush();
        mOutput.close();
        mInput.close();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    }

    public static synchronized MapleDBHelper getInstance() {
        // Use the application context, which will ensure that you
        // don't accidentally leak an Activity's context.
        // See this article for more information: http://bit.ly/6LRzfx
        if (sInstance == null) {
            try {
                sInstance = new MapleDBHelper();
                sInstance.createDataBase();
            } catch (IOException mIOException) {
                log.error("MapleDBHelper getInstance error", mIOException);
            }
        }
        return sInstance;
    }

    public static String convertInputStreamToString(InputStream inputStream) throws IOException {
        StringBuilder stringBuilder = new StringBuilder();
        String line;

        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream))) {
            while ((line = bufferedReader.readLine()) != null) {
                stringBuilder.append(line);
            }
        }

        return stringBuilder.toString();
    }
}
