package xox.labvorty.figura_unlimited.data.figura;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public final class AvatarCompression {
    public static byte[] compress(CompoundTag nbt) throws IOException {
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            NbtIo.writeCompressed(nbt, output);

            return output.toByteArray();
        }
    }

    public static CompoundTag decompress(byte[] data) throws IOException {
        try (ByteArrayInputStream input = new ByteArrayInputStream(data)) {

            return NbtIo.readCompressed(
                    input,
                    NbtAccounter.create(
                            FiguraUnlimitedMod.MAX_NBT_SIZE
                    )
            );
        }
    }
}