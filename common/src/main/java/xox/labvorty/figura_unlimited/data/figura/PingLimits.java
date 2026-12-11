package xox.labvorty.figura_unlimited.data.figura;

import java.nio.ByteBuffer;
import java.nio.BufferUnderflowException;

public final class PingLimits {
    public static final int MAX_BYTES = 1024;
    public static final int MAX_DEPTH = 16;
    public static final int PINGS_PER_SECOND = 32;
    public static final int BURST = 64;
    public static final int GLOBAL_DELIVERIES_PER_SECOND = 4096;

    public static boolean valid(byte[] data) {
        if (data == null || data.length > MAX_BYTES) return false;
        ByteBuffer buf = ByteBuffer.wrap(data);

        try {
            while (buf.hasRemaining()) readValue(buf, 0);
            return true;
        } catch (IllegalArgumentException | BufferUnderflowException e) {
            return false;
        }
    }

    private static void skip(ByteBuffer buf, int count) {
        if (count < 0 || count > buf.remaining()) throw new IllegalArgumentException("Truncated ping");
        buf.position(buf.position() + count);
    }

    private static int readInt(ByteBuffer buf, int type) {
        return switch (type) {
            case 12 -> buf.get();
            case 13 -> buf.getShort();
            case 14 -> (buf.getShort() << 8) | (buf.get() & 255);
            case 15 -> buf.getInt();
            default -> throw new IllegalArgumentException("Invalid integer type");
        };
    }

    private static void readValue(ByteBuffer buf, int depth) {
        if (depth > MAX_DEPTH) throw new IllegalArgumentException("Ping table nesting limit");
        int type = buf.get() & 255;
        switch (type) {
            case 0, 1, 2 -> {}
            case 3 -> skip(buf, 8);
            case 4 -> skip(buf, Short.toUnsignedInt(buf.getShort()));
            case 5 -> {
                int count = readInt(buf, buf.get() & 255);
                if (count < 0 || count > buf.remaining() / 2) throw new IllegalArgumentException("Invalid table size");
                for (int i = 0; i < count; i++) {
                    readValue(buf, depth + 1);
                    readValue(buf, depth + 1);
                }
            }
            case 6, 7, 8 -> skip(buf, (type - 4) * 8);
            case 9, 10, 11 -> { int size = type - 7; skip(buf, size * size * 8); }
            case 12, 13, 14, 15 -> readInt(buf, type);
            default -> throw new IllegalArgumentException("Unknown ping type");
        }
    }
}
