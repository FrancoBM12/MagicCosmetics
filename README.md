# MagicCosmetics

Cosmetics plugin for Minecraft servers, written in Java. Players can equip and customize hats, backpacks, walking sticks, balloons and sprays from in-game menus.

I designed, built and maintained it on my own, and sold it on BuiltByBit, where it passed 1,000 purchases.

> **This is not an open source project.** The code is public for reference and as part of my portfolio. See [Copyright](#copyright).

## Highlights

- **Many Minecraft versions, one plugin.** Each supported server version has its own module, behind a shared API.
- **Cosmetics synced through packets**, handled separately for each version.
- **Storage** in SQLite or MySQL, with HikariCP connection pooling.
- **Zones, NPCs and tokens** to preview, trigger and hand out cosmetics.
- **Integrations** with ItemsAdder, Oraxen, ModelEngine, LuckPerms, PlaceholderAPI, WorldGuard and Citizens, among others.

## Structure

| Module | Purpose |
| --- | --- |
| `api` | Shared classes and interfaces |
| `plugin` | Main plugin: commands, menus, storage and integrations |
| `v1_16_R3` and other `v1_*` | Code specific to each Minecraft version |
| `meg3_support`, `meg4_support` | ModelEngine 3 and 4 support |
| `bungeecord` | Proxy support |

The most recent code, including Velocity support and Minecraft 1.21 modules, is in the [`develop`](../../tree/develop) branch.

## Copyright

© 2022–2025 FrancoBM. All rights reserved.

The source code is published for reference and portfolio purposes only. You may not sell it, redistribute it or use it in commercial products, in whole or in part, without my prior written permission. This does not limit the rights granted by GitHub's Terms of Service.

Third-party code and libraries remain under their own licenses and belong to their respective authors.

### Español

© 2022–2025 FrancoBM. Todos los derechos reservados.

El código se publica solo como referencia y portafolio. No se permite venderlo, redistribuirlo ni usarlo en productos comerciales, total o parcialmente, sin mi autorización previa por escrito. Esto no limita los derechos que otorgan los Términos de Servicio de GitHub.

El código y las librerías de terceros conservan sus propias licencias y pertenecen a sus respectivos autores.
