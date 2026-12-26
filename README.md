# Figura: Unlimited

An addon for Figura that allows players to upload and synchronize their avatars directly through the Minecraft server without relying on Figura's official backend or hosting their own.

## Version Support

### SUPPORTED

| Loader | Minecraft Version | Figura Version |
| --- | --- | --- |
| NeoForge | 1.21.1 | 0.1.6 |
| Fabric | 1.21.1 | 0.1.6 |
| Forge/NeoForge | 1.20.1 | 0.1.6 |
| Fabric | 1.20.1 | 0.1.6 |

## Supported Languages

| Language | Translator |
| --- | --- |
| English | Vortianski |

## Features

- Server-side avatar storage and synchronization
- Support for Lua pings
- Automatic avatar synchronization when joining a server
- Client-side avatar caching to prevent unnecessary downloads
- Configurable avatar size limits and upload cooldowns
- Admin-only commands for managing uploaded avatars
- LAN support
- Support for Fabric and NeoForge
- Client profiler access

## Installation

Figura: Unlimited must be installed on both the client and the server to synchronize avatars.

| Mod | Client | Dedicated Server |
| --- | --- | --- |
| Figura | Required | Not required |
| Figura: Unlimited | Required | Required |
| Fabric API (Fabric only) | Required | Required |

Once the mod is installed, join the server, select an avatar in Figura's wardrobe and upload it as usual. No separate backend or additional network setup is required.

## Configuration

Configuration files are generated automatically. Restart the server or client after changing the corresponding settings.

### Avatar Size

The default avatar size limit is 1 MiB (1,048,576 bytes). Server owners can increase it up to 32 MiB (33,554,432 bytes). The limit applies to compressed avatar data, not the size of the original avatar folder.

**Fabric:** `config/figura_unlimited-server.json`

```json
{
  "maxAvatarSize": 1048576
}
```

**NeoForge:** `figura_unlimited-server.toml` (server configuration)

```toml
[assets]
maxAvatarSize = 1048576
```

### Server Limits

Additional settings can be found in `figura_unlimited/limits.properties` inside the server's world directory.

| Setting | Default | Description |
| --- | --- | --- |
| `storageMiB` | 256 | Total avatar storage budget in MiB |
| `pendingUploadMiB` | 64 | Memory budget for pending uploads in MiB |
| `queuedDownloadMiB` | 64 | Memory budget for queued downloads in MiB |
| `queuedTransfers` | 64 | Maximum number of queued downloads |
| `downloadChunksPerTick` | 32 | Shared download packet budget per server tick |
| `pingRate` | 32 | Lua pings per second per player |
| `pingBurst` | 64 | Maximum short burst of Lua pings per player |
| `pingDeliveriesPerSecond` | 4096 | Global ping delivery budget per second |
| `uploadCooldownMs` | 3000 | Upload and deletion cooldown in milliseconds (0 disables it) |

### Client Cache

The client configuration can be found in `figura_unlimited/client.properties` inside the Minecraft game directory.

```properties
cacheMiB=256
```

The default cache limit is 256 MiB. Older cached avatars are removed when the limit is exceeded. Set `cacheMiB` to `0` to disable persistent caching.

## Commands

All commands require permission level 2 or higher.

| Command | Description |
| --- | --- |
| `/figura_unlimited help` | Displays available commands |
| `/figura_unlimited status` | Displays storage usage and active transfers |
| `/figura_unlimited config` | Displays effective server limits |
| `/figura_unlimited list [page]` | Lists online players with stored avatars |
| `/figura_unlimited inspect <player>` | Displays information about an online player's avatar |
| `/figura_unlimited inspect_uuid <uuid>` | Displays avatar information using a player's UUID |
| `/figura_unlimited delete <player>` | Removes an online player's stored avatar |
| `/figura_unlimited delete_uuid <uuid>` | Removes a stored avatar using a player's UUID |

## Q&A
### Why "Unlimited"?
The name refers to freedom from relying on Figura's official backend and its predefined restrictions. Server owners can configure their own limits based on their needs. Despite its name, the mod does not remove all limitations. Configurable limits are still in place to maintain server stability.

### Are my avatars still uploaded to Figura Cloud?
No. When Figura: Unlimited is active, avatars uploaded through the wardrobe are sent to the Minecraft server instead of Figura Cloud.

### Does it work when Figura's official backend is available?
Yes. Figura: Unlimited always takes priority over the official Figura backend when possible. On servers without the addon, Figura continues to work as usual.

### Can players without Figura: Unlimited join the server?
Yes, however, they will not be able to see avatars uploaded through Figura: Unlimited.

### Can server owners remove uploaded avatars?
Yes. The mod provides administration commands for inspecting and removing uploaded avatars, as well as monitoring resource usage.

### Does the mod provide additional avatar protection?
No. Uploaded avatars are stored on the server and downloaded by other clients. The mod does not provide any additional protection against avatar theft.