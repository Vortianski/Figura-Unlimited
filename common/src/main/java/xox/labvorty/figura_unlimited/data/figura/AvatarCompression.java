package xox.labvorty.figura_unlimited.data.figura;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

import java.io.*;
import java.util.zip.GZIPInputStream;

public final class AvatarCompression {
    public static byte[] compress(CompoundTag nbt) throws IOException {
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            NbtIo.writeCompressed(nbt, output);

            return output.toByteArray();
        }
    }

    public static CompoundTag decompress(byte[] data) throws IOException {
        return readCompressed(new ByteArrayInputStream(data), FiguraUnlimitedMod.MAX_NBT_SIZE);
    }

    static CompoundTag readCompressed(InputStream input, long maxBytes) throws IOException {
        try (DataInputStream data = new DataInputStream(new BufferedInputStream(new GZIPInputStream(input)))) {
            return NbtIo.read(data, new NbtAccounter(maxBytes));
        }
    }
}
