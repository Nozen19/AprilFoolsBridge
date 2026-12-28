# AprilFoolsBridge

AprilFoolsBridge lets players using April Fools Minecraft clients join your modern Spigot/Paper server.

It adds the missing protocol bridges for ViaVersion, ViaBackwards, ViaAprilFools and ViaRewind. Players can join with their April Fools client without installing anything extra on their side. The plugin translates the network protocol; it does not recreate custom blocks, items or gameplay from the April Fools versions.

## Supported April Fools clients

- **26w14a (Herdcraft)** — added by this plugin
- **25w14craftmine (Craftmine)** — provided by ViaAprilFools
- **24w14potato (Poisonous Potato)** — added by this plugin
- **23w13a_or_b (The Vote Update)** — added by this plugin
- **22w13oneBlockAtATime** — added by this plugin
- **20w14infinite (Infinity Snapshot)** — added by this plugin
- **3D Shareware v1.34** — provided by ViaAprilFools
- **1.RV-Pre1 (Trendy Update)** — handled through ViaBackwards
- **15w14a (Love and Hugs)** — requires ViaRewind

Version 2.0 is not part of this plugin. Use LegacyBridge for 2.0.

## Requirements

- Spigot or Paper 1.19+ (tested on Paper 1.21.11)
- Java 17+
- ViaVersion 5.x
- ViaBackwards 5.x
- ViaAprilFools 4.x (must match your ViaVersion version)
- ViaRewind 4.x (required for 15w14a, optional otherwise)
- Built and tested with ViaVersion 5.13.2, ViaBackwards 5.13.2, ViaAprilFools 4.3.0 and ViaRewind 4.2.1

## Commands

- `/afb status` shows the server version and which April Fools clients can join.
- `/afb reload` reloads `config.yml`.
- Aliases: `/aprilfoolsbridge`, `/aprilfools`.
- Permission: `aprilfoolsbridge.command` (default: op).

## Notes

Custom content from April Fools versions is not added to your server. Protocol login probes were tested on Paper 1.21.11. A real April Fools Minecraft client was not tested. Version summary:

- **24w14potato** maps to 1.20.5.
- **23w13a_or_b** maps to 1.20.
- **22w13oneBlockAtATime** maps to 1.19.
- **26w14a** maps to 26.1.
- **20w14infinite** maps to 1.16.
- **15w14a** maps to 1.8.3.

Source code and issue reports: https://github.com/Nozen19/AprilFoolsBridge
