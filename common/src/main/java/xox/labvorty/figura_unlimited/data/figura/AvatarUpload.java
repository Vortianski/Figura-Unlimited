package xox.labvorty.figura_unlimited.data.figura;

import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

import java.util.UUID;

public final class AvatarUpload {
    private final UUID transferId;
    private final byte[] data;
    private final long createdAt;
    private int receivedBytes;
    private int nextChunk;

    public AvatarUpload(UUID transferId, int totalSize) {
        this.transferId = transferId;
        this.data = new byte[totalSize];
        this.createdAt = System.nanoTime();
    }

    public boolean append(int index, byte[] chunk) {
        if (index != nextChunk) return false;
        if (chunk.length == 0) return false;

        int remaining = data.length - receivedBytes;
        int expectedSize = Math.min(
                remaining,
                FiguraUnlimitedMod.MAX_CHUNK_SIZE
        );

        if (chunk.length != expectedSize) return false;

        System.arraycopy(
                chunk,
                0,
                data,
                receivedBytes,
                chunk.length
        );

        receivedBytes += chunk.length;
        nextChunk++;

        return true;
    }

    public boolean isComplete() {
        return receivedBytes == data.length;
    }

    public boolean hasExpired() {
        return System.nanoTime() - createdAt
                >= FiguraUnlimitedMod.UPLOAD_TIMEOUT
                * 1_000_000L;
    }

    public UUID getTransferId() {
        return transferId;
    }

    public int getTotalSize() {
        return data.length;
    }

    public int getReceivedBytes() {
        return receivedBytes;
    }

    public int getReceivedChunks() {
        return nextChunk;
    }

    public byte[] getData() {
        if (!isComplete()) {
            throw new IllegalStateException(
                    "Avatar upload is incomplete"
            );
        }

        return data;
    }
}