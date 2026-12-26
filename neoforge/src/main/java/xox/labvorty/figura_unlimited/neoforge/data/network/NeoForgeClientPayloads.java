package xox.labvorty.figura_unlimited.neoforge.data.network;

import xox.labvorty.figura_unlimited.data.figura.ClientAvatarDeletion;
import xox.labvorty.figura_unlimited.data.figura.ClientAvatarDownload;
import xox.labvorty.figura_unlimited.data.figura.ClientAvatarSync;
import xox.labvorty.figura_unlimited.data.figura.ClientConnection;
import xox.labvorty.figura_unlimited.data.network.*;
import xox.labvorty.figura_unlimited.neoforge.client.ClientPingSync;
import xox.labvorty.figura_unlimited.neoforge.client.ServerAvatarClient;

public final class NeoForgeClientPayloads {
    public static void onServerHello(ServerHelloPayload payload) {
        ClientConnection.onHello(payload);
    }

    public static void onAvatarUploadResult(AvatarUploadResultPayload payload) {
        ClientAvatarSync.onUploadResult(payload);
    }

    public static void onAvatarDownloadStart(AvatarDownloadStartPayload payload) {
        ClientAvatarDownload.onStart(payload);
    }

    public static void onAvatarDownloadChunk(AvatarDownloadChunkPayload payload) {
        ClientAvatarDownload.onChunk(payload);
    }

    public static void onAvatarDownloadEnd(AvatarDownloadEndPayload payload) {
        ClientAvatarDownload.onEnd(payload);
    }

    public static void onAvatarUpdate(AvatarUpdatePayload payload) {
        ServerAvatarClient.onUpdate(payload);
    }

    public static void onAvatarDeleteResult(AvatarDeleteResultPayload payload) {
        ClientAvatarDeletion.onResult(payload);
    }

    public static void onAvatarPing(AvatarPingPayload payload) {
        ClientPingSync.receive(payload);
    }
}
