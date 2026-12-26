package xox.labvorty.figura_unlimited.data.figura;

import java.util.UUID;

public record AvatarData(
        UUID owner,
        String hash,
        byte[] data
) {
    public int size() {
        return data.length;
    }
}