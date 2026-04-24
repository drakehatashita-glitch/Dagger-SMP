# DaggerSMP

## Overview

A Bukkit/Paper Minecraft server plugin that adds custom dagger items, each with a unique passive trait and two activated abilities. Lives in `dagger-plugin/` (Maven, Java 21, Paper 1.21.11 API).

## Project Layout

- `dagger-plugin/` — Maven module containing the plugin source.
  - `pom.xml` — depends on `paper-api 1.21.11-R0.1-SNAPSHOT`.
  - `src/main/java/com/daggersmp/` — plugin code.
    - `DaggerSMP.java` — `JavaPlugin` entry point. Wires up all managers (Cooldown, Trust, VoidState, CraftLimit, ToggleControls, **PassiveToggle**, Dagger, Ability, ActionBar) and registers the listener and commands.
    - `daggers/DaggerType.java` — enum of every dagger; holds display name/material/recipe.
    - `managers/` — feature managers.
      - `AbilityManager.java` — implements every dagger's passive tick loops and ability1/ability2 effects.
      - `ToggleControlsManager.java` — per-player on/off for the F-key (offhand swap) ability hotkey.
      - **`PassiveToggleManager.java`** — per-player on/off for *all* dagger passive effects. Default: enabled. Stored as a `Set<UUID>` of disabled players.
      - other managers handle cooldowns, trust relationships, void state, craft limits, action bars, and recipes.
    - `listeners/DaggerListener.java` — global event handler (PvP hits, fall damage, death drops, fireball impacts, arachnid web movement, recipe GUI, etc.).
    - `commands/DaggerCommand.java` — `/dagger` subcommands: `give`, `list`, `togglecontrols`, **`togglepassive`**, `recipe`, `cooldown`, `reload`.
    - **`util/DamageHelper.java`** — `dealExact(LivingEntity, double, Entity)` deals exact damage that bypasses armor/enchantments/resistance but is *not* true damage (totems still proc). Uses `DamageSource.builder(DamageType.MAGIC).withDirectEntity/withCausingEntity`.
  - `src/main/resources/`
    - `plugin.yml` — declares the `dagger`, `trust`, `untrust`, `ability1`, `ability2` commands.
    - `config.yml` — every cooldown, duration, multiplier, chance, and **damage value** for every passive/ability.

## Key Behaviors

- **Exact damage from configured abilities.** Every passive/ability whose `config.yml` value is a damage number routes through `DamageHelper.dealExact(...)` so the value lands as-is regardless of the victim's armor/protection. Totems of undying still trigger because the source is a `DamageSource` (not the `damage(amount)` API path that totems ignore via the no-damage-ticks ladder, and not `MAGIC.bypassArmor` true damage).
  - Sites converted: wind shockwave, life heart-steal, darkness beam, gravity black hole, earth boulder, guardian beam, storm ability1 lightning, storm ability2 bolt sweep, gravity fall shockwave, vampire bleed tick, storm passive lightning on hit, mirror full-reflect, crimson fireball impact.
- **Per-player passive toggle.** `/dagger togglepassive` (alias `togglepassives`) flips a flag in `PassiveToggleManager`. While disabled for a player, the plugin skips:
  - All `applyPassives` effects (permanent strength/speed/regen/etc.).
  - The life and vampire max-health bonuses (the modifier is removed when toggled off and re-added when toggled on).
  - The chance-dagger periodic roll.
  - Arachnid cobweb walking and wall-climbing tasks (both the BukkitRunnable scans and the `PlayerMoveEvent` handler).
  - On-hit / on-damage triggers in `DaggerListener`: vampire backstab + bleed, frost slow chance, storm lightning on hit, mirror copy effects, void backstab, void teleport (gated by the **target's** flag), guardian low-HP scaling, wind no-fall, gravity fall reduction + shockwave, ghost dodge, lucky totem save, toxic poison immunity, and midas gold drop on kill.
  - Active abilities (e.g. wind ability fall immunity, vampire heal during ability1, mirror full-reflect during ability1, guardian beam cancel) are **not** gated — only passive behaviors are.

## Build & Run

- Build: `cd dagger-plugin && mvn -B package` → produces `dagger-plugin/target/DaggerSMP-2.2.0.jar`.
- Test server: `dagger-plugin/test-server/` runs the built plugin against Paper 1.21.11 (build 130). The `Paper Test Server` workflow launches it with `java -Xms512M -Xmx1024M -jar paper.jar nogui`. EULA is accepted; world data lives under `dagger-plugin/test-server/world*`.
- Connect from a vanilla 1.21.11 client to `localhost:25565` (offline mode, creative, peaceful flat world).
