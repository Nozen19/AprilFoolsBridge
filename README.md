# AprilFoolsBridge

A standalone Spigot/Paper plugin for Minecraft **1.19+**. It adds client protocol
bridges so April Fools clients can join a modern server. It registers protocol
edges in ViaVersion and uses ViaBackwards, ViaAprilFools and (for 15w14a)
ViaRewind for packet translation.

- Source: https://github.com/Nozen19/AprilFoolsBridge
- Modrinth: https://modrinth.com/plugin/aprilfoolsbridge

## Supported April Fools clients

Tested with ViaVersion 5.13.2, ViaBackwards 5.13.2, ViaAprilFools 4.3.0 and
ViaRewind 4.2.1 on Paper 1.21.11 (protocol 774):

| April Fools client | Client protocol | Can join a 1.19+ server? | How |
| --- | --- | --- | --- |
| 26w14a (Herdcraft) | 1073742129 | Yes | AprilFoolsBridge adds 26w14a -> 26.1 using code ported from the ViaAprilFools 26w14a branch; ViaVersion carries 26.1 to the server. |
| 25w14craftmine (Craftmine) | 1073742068 | Yes | ViaAprilFools 4.x |
| 24w14potato (Poisonous Potato) | 1073742007 | Yes | AprilFoolsBridge adds 24w14potato -> 1.20.5 with bundled snapshot mappings, entity types and packet rewrites; ViaBackwards carries 1.20.5 to the server. |
| 23w13a_or_b (The Vote Update) | 1073741953 | Yes | AprilFoolsBridge adds 23w13a_or_b -> 1.20 with bundled snapshot mappings, entity types and packet rewrites; ViaBackwards carries 1.20 to the server. |
| 22w13oneBlockAtATime | 1073741901 | Yes | AprilFoolsBridge adds 22w13oneBlockAtATime -> 1.19 with bundled snapshot mappings, custom entity types and entity data, packet rewrites and chat/command translation; ViaBackwards carries 1.19 to the server. |
| 20w14infinite (Infinity Snapshot) | 709 | Yes | AprilFoolsBridge adds 20w14infinite -> 1.16 using ViaAprilFools mappings; ViaBackwards carries 1.16 to the server. |
| 3D Shareware v1.34 | 1 | Yes | ViaAprilFools 4.x |
| 1.RV-Pre1 (Trendy Update) | 108 | Yes | Same protocol number as 1.9.1, so ViaBackwards accepts it as a 1.9.1 client. |
| 15w14a (Love and Hugs) | 48 | Yes with ViaRewind | AprilFoolsBridge maps 15w14a to 1.8.3 (protocol 47); ViaRewind translates 1.8.x to the server. |
| 2.0 (Blue, Red, Purple) | 90, 91, 92 | Handled separately | Covered by LegacyBridge; not part of the ViaVersion protocol graph. |

`/afb status` shows the live protocol path for every row. Some April Fools
builds change gameplay content only. The bridges translate the protocol, but
custom blocks, items and mechanics from those builds are not added to the server.

### Notes on the new bridges

- **24w14potato**: `Protocol24w14` maps 24w14potato to 1.20.5. It uses structured
  item components, custom recipe rewriting, a configuration-phase transition and
  an optional `waitForGrid` login/respawn flag.
- **23w13a_or_b**: `Protocol23w13` maps 23w13a_or_b to 1.20. It handles the
  snapshot login and respawn differences and advancement telemetry data.
- **22w13oneBlockAtATime**: `Protocol22w13` maps 22w13oneBlockAtATime to 1.19.
  It uses custom entity types, custom entity data types, spawn conversion, chat
  conversion, command argument conversion and the old recipe format.
- **26w14a**: `Protocol26w14a` is ported from the ViaAprilFools `26w14a`
  branch (`Protocol26_1To26w14a`). Its bundled NBT data was converted to the
  ViaVersion 5.13.2 mapping format.
- **20w14infinite**: `Protocol20w14infiniteClientTo1_16` is the inverse of
  ViaAprilFools' server-side `Protocol20w14infiniteTo1_16`. It reuses the
  ViaAprilFools block, item, entity, sound and particle mappings.
- **15w14a**: protocol 48 is a fork of 1.8.3. Its only extra packet is at clientbound
  id `0x4A`, after the last 1.8 packet, so the 1.8 packet table is still valid.
  ViaRewind is required for 1.8.x clients.
- **1.RV-Pre1**: it uses protocol 108, the same number as 1.9.1. No extra edge
  is needed; ViaBackwards accepts it as 1.9.1.

## Requirements

- Spigot or Paper 1.19 or newer (tested on Paper 1.21.11)
- Java 17 or newer (built for Java 17, tested on Java 21)
- ViaVersion 5.x
- ViaBackwards 5.x
- ViaAprilFools 4.x, compatible with your ViaVersion version
- ViaRewind 4.x (required for 15w14a; optional otherwise)

## Install

1. Put these jars in `plugins/`:
   - `ViaVersion-5.13.2.jar`
   - `ViaBackwards-5.13.2.jar`
   - `ViaAprilFools-4.3.0.jar`
   - `ViaRewind-4.2.1.jar` (for 15w14a)
   - `AprilFoolsBridge-1.1.0.jar`
2. Restart the server.
3. Run `/afb status` in the console or in game.

You can also download release jars from
[Modrinth](https://modrinth.com/plugin/aprilfoolsbridge) or the
[GitHub releases page](https://github.com/Nozen19/AprilFoolsBridge/releases).

## Commands

- `/afb status` shows the server protocol, translator versions, and all ten
  April Fools clients with `[supported]` or `[not supported]` and the protocol path.
- `/afb reload` reloads `config.yml`.

Aliases: `/aprilfoolsbridge`, `/aprilfools`. Permission:
`aprilfoolsbridge.command` (default: op).

## Configuration

`plugins/AprilFoolsBridge/config.yml`:

```yaml
welcome:
  enabled: true
  message: "&aYou joined with &f%version% &7(April Fools)&a. The server translated your protocol automatically."

logging:
  log-connections: true
```

## Build

This repository contains the standalone plugin. From the repository root, with
Java 17 or newer:

```bash
./gradlew build
```

The plugin jar is written to `build/libs/AprilFoolsBridge-1.1.0.jar`.

## Publishing

The GitHub Actions workflow `.github/workflows/publish-modrinth.yml` builds the
plugin when you publish a GitHub Release or run the workflow manually. On a
GitHub Release, it attaches the jar to that release and publishes the jar to
Modrinth.

Add the repository secret `MODRINTH_TOKEN`. The secret `MODRINTH_PROJECT_ID` is
optional: if it is missing, the workflow looks up the project by the slug
`aprilfoolsbridge`, or creates it when it does not exist. It then updates the
project page from `.github/modrinth-project.json` and `.github/modrinth-body.md`,
and uploads the jar. The Modrinth changelog comes from the GitHub Release text.

## Tested

- Gradle build: passed.
- Local Paper 1.21.11 server with ViaVersion 5.13.2, ViaBackwards 5.13.2,
  ViaAprilFools 4.3.0 and ViaRewind 4.2.1: the plugin loaded and all three new
  bridges registered.
- Local login probes with protocol numbers 1073742007 (24w14potato),
  1073741953 (23w13a_or_b) and 1073741901 (22w13oneBlockAtATime) reached the
  play state and received packets, including chunk data, with no bridge errors
  in the server log.
- A real April Fools Minecraft client was not available here. The probes do not
  replace a real client test, especially for visual and gameplay behavior.
