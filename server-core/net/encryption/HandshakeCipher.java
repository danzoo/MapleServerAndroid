package net.encryption;

public final class HandshakeCipher {
    private static final long GAMMA = 0x9E3779B97F4A7C15L;
    private static final long MIX1 = 0xBF58476D1CE4E5B9L;
    private static final long MIX2 = 0x94D049BB133111EBL;

    private HandshakeCipher() {
    }

    public static void encrypt(byte[] bytes, int key) {
        for (int i = 0; i < bytes.length; i++) {
            long word = maskWord(key, i >>> 3);
            bytes[i] ^= (byte) (word >>> ((i & 7) * 8));
        }
    }

    public static void decrypt(byte[] bytes, int key) {
        encrypt(bytes, key);
    }

    private static long maskWord(int key, long block) {
        long z = (key & 0xFFFFFFFFL) + GAMMA * block;
        z = (z ^ (z >>> 30)) * MIX1;
        z = (z ^ (z >>> 27)) * MIX2;
        return z ^ (z >>> 31);
    }
}
