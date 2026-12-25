package xox.labvorty.figura_unlimited.neoforge.client;

import org.figuramc.figura.avatar.Avatar;
import org.spongepowered.asm.mixin.Unique;
import xox.labvorty.figura_unlimited.neoforge.mixin_helpers.AvatarAccessor;

import java.util.Arrays;

public class AvatarProfiler {
    private static final Avatar[] figura_unlimited$timed = new Avatar[64];
    private static final long[] figura_unlimited$timedStart = new long[64];
    private static int figura_unlimited$timedDepth;
    private static int figura_unlimited$timingDepth = -1;

    public static void figura_unlimited$timed(Avatar avatar) {
        if (figura_unlimited$timedDepth < figura_unlimited$timed.length) {
            figura_unlimited$timed[figura_unlimited$timedDepth] = avatar;

            if (avatar != null && figura_unlimited$timingDepth < 0) {
                figura_unlimited$timingDepth = figura_unlimited$timedDepth;
                figura_unlimited$timedStart[figura_unlimited$timedDepth] = System.nanoTime();
            }
        }

        figura_unlimited$timedDepth++;
    }

    public static void figura_unlimited$untimed() {
        if (figura_unlimited$timedDepth == 0) {
            return;
        }

        figura_unlimited$timedDepth--;

        if (figura_unlimited$timedDepth == figura_unlimited$timingDepth) {
            long elapsed = System.nanoTime() - figura_unlimited$timedStart[figura_unlimited$timedDepth];
            ((AvatarAccessor)figura_unlimited$timed[figura_unlimited$timedDepth]).figura_unlimited$pushNanos(elapsed);

            figura_unlimited$timingDepth = -1;
        }

        if (figura_unlimited$timedDepth < figura_unlimited$timed.length) {
            figura_unlimited$timed[figura_unlimited$timedDepth] = null;
        }
    }

    public static void figura_unlimited$closeTimers() {
        if (figura_unlimited$timedDepth != 0) {
            Arrays.fill(figura_unlimited$timed, null);

            figura_unlimited$timedDepth = 0;
            figura_unlimited$timingDepth = -1;
        }
    }
}
