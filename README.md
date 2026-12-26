# OZ Rewards

Requires Rising World 0.9.4.5 and OZ Tools 0.45.0. The Rewards shortcut is hidden by default. Existing preferences are preserved.

**Build baseline:** JDK 25 (`--release 25`) and the bundled Rising World PluginAPI 0.9.4.5 JAR.

Sector discovery messages use the world region name at the player position, including Arctic, instead of the local biome name.

OZ Rewards adds wallet rewards for recurring and event-based player activity in Rising World.

The coordinated player-erasure API removes the player's sector reward rows and unresolved claims, and clears their ID from retained global first-discovery records. Login and milestone settings are removed by OZ Tools after plugin erasure.

## Features

- Daily login reward once per GMT date
- Login streak multiplier with configurable cap
- Enemy NPC and animal kill rewards from `killrewards.[worldname].json`; 0 disables a payout and a negative value applies an affordable Wallet penalty.
- Administrators can edit every NPC type through the radial menu's management overlay. A new world catalog is seeded once from effective legacy settings.
- Storm/lightning workaround reward for environment damage during thunder, storm, or hurricane weather
- First orbit visit reward when a player reaches a configurable vertical chunk
- The orbit threshold defaults to chunk Y 16; configured values above 16 are treated as 16.
- Admins can select lightning and sector-discovery announcement modes and the sector reward mode.
- The first sector discoverer is claimed immediately; the destination region is announced after the configured delay (10 seconds by default).
- First hell visit reward when a player reaches a configurable vertical chunk
- Configurable sector discovery rewards for first global or per-player discoveries
- Player notification toggles through the shared plugin settings overlay
- Admin-only debug toggle for discovering unrewarded NPC type IDs and definition names
- Optional Discord reward messages through OZ Discord Connect

## Dependencies

- Required: `rw-plugin-oz-tools`
- Required for useful reward deposits: `rw-plugin-oz-wallet`
- Optional: `rw-plugin-oz-discord-connect`

Wallet and Discord Connect are called by reflection. Missing Wallet disables deposits gracefully and logs a warning; missing Discord only disables Discord delivery.

## Commands

| Command | Description |
| ------- | ----------- |
| `/rewards open` | Open the plugin menu |
| `/rewards status` | Open the shared Tools Info/Status panel |
| `/rewards help` | Show command help |

The Rewards radial menu uses the shared Tools Info/Status icon for the same status panel.

## Settings

Settings are copied from `settings.default.json` to `settings.<world>.json` on first run.

| Key | Default | Description |
| --- | ------- | ----------- |
| `dailyLogin.enabled` | `true` | Enable daily login rewards |
| `dailyLogin.baseBonus` | `10` | Base login reward |
| `dailyLogin.factor` | `1.10` | Streak multiplier factor |
| `dailyLogin.streakLimit` | `7` | Maximum streak exponent |
| `enemyNpcKill.enabled` | `true` | Enable enemy NPC rewards |
| `enemyNpcKill.reward` | `10` | Default enemy NPC reward |
| `enemyNpcKill.typeIds` | `210,215` | Comma-separated NPC type IDs treated as rewardable enemy NPCs |
| `enemyNpcKill.definitionNames` | `bandit,skeleton` | Comma-separated case-insensitive definition-name fragments |
| `enemyNpcKill.rewardOverrides` | empty | Comma-separated `definition=amount` overrides |
| `aggressiveAnimalKill.enabled` | `true` | Enable aggressive and defensive-aggressive animal rewards |
| `aggressiveAnimalKill.reward` | `5` | Default aggressive animal reward |
| `aggressiveAnimalKill.rewardOverrides` | empty | Comma-separated `definition=amount` overrides |
| `lightning.enabled` | `true` | Enable storm environment-damage reward |
| `lightning.reward` | `250` | Lightning workaround reward |
| `lightning.messageType` | `yell` | `yell` or `chat` global announcement, localized for each recipient |
| `orbit.enabled` | `true` | Enable first orbit visit reward |
| `orbit.chunkY` | `64` | Vertical chunk threshold; rewards when player reaches this chunk or higher |
| `orbit.reward` | `5000` | First orbit visit reward |
| `hell.enabled` | `true` | Enable first hell visit reward |
| `hell.chunkY` | `-10` | Vertical chunk threshold; rewards when player reaches this chunk or lower |
| `hell.reward` | `500` | First hell visit reward |
| `sectorDiscovery.enabled` | `true` | Enable sector discovery rewards; sector `(0, 0)` is ignored |
| `sectorDiscovery.mode` | `firstOnly` | `firstOnly` rewards only the first player per sector; `perPlayer` rewards each player once per sector |
| `sectorDiscovery.baseReward` | `50` | Base multiplier for sector distance reward |
| `sectorDiscovery.firstDiscovererMultiplier` | `2.0` | Multiplier for the global first discoverer |
| `sectorDiscovery.messageType` | `yell` | `yell` or `chat` announcement for true first discoveries, localized for each recipient |
| `sendPluginWelcome` | `false` | Send welcome/help hint on spawn |
| `logLevel` | `ALL` | Plugin log level |

Daily reward formula:

```text
floor(baseBonus * factor ^ min(streakCount, streakLimit))
```

Computed positive values below `1` are deposited as `1`.

Sector discovery formula:

```text
(abs(sectorX) + abs(sectorY)) * baseReward
```

In `firstOnly` mode, only the global first discoverer receives the formula result multiplied by `firstDiscovererMultiplier`. In `perPlayer` mode, the global first discoverer receives the multiplied amount, and later players receive the base amount once for that sector.

Sector discovery saves the eligible player and amount before requesting a Wallet deposit. Pending claims are retried on spawn and when the player enters a sector or biome. Payouts use Wallet's default currency at the time of payment. Turning off sector rewards pauses payouts and prevents new claims. Existing discoveries are not backfilled.

If a deposit may already have succeeded, the claim remains in `REVIEW_REQUIRED`. Administrators can inspect `sector_reward_claims` on a copy of the Rewards database and match its `claim_id` against the reason in the Wallet ledger. Verify the ledger before deciding how to settle a claim. An absent local reward receipt alone is insufficient evidence for a second deposit.

## Player Settings

The shared player settings overlay exposes these per-player toggles, defaulting to enabled:

- `oz.rewards.notify.login`
- `oz.rewards.notify.enemyNpcKill`
- `oz.rewards.notify.animalKill`

Admins additionally see this toggle, defaulting to disabled:

- `oz.rewards.debug.enemyNpcKill`

The first orbit and first hell visit timestamps are stored as hidden player settings:

- `oz.rewards.milestone.orbit.reachedAt`
- `oz.rewards.milestone.hell.reachedAt`

## Runtime Notes

Enemy NPC detection defaults to NPC type IDs `210` and `215` plus NPC definition names containing `bandit` or `skeleton`. Verify the actual server NPC definitions and adjust `enemyNpcKill.typeIds`, `enemyNpcKill.definitionNames`, or `enemyNpcKill.rewardOverrides` if needed. Admins can enable Enemy NPC debug mode in the shared player settings overlay to show the type ID and definition name for killed NPCs that do not currently grant a reward.

The old `banditKill.*` settings and `oz.rewards.notify.banditKill` player setting key were renamed and are no longer read. Existing servers must migrate their `settings.<world>.json` values to `enemyNpcKill.*`.

The lightning reward intentionally uses `PlayerDamageEvent.Cause.Environment` plus thunder/storm/hurricane weather checks until Rising World exposes a dedicated lightning hook.

Orbit and hell rewards are checked when a player enters a new chunk and again on spawn. The configured thresholds use Rising World's vertical chunk coordinate (`Vector3i.y`), not raw altitude.

Sector discovery rewards are checked on `PlayerEnterSectorEvent`. The plugin stores global first discoveries and per-player sector reward entries in its SQLite database. Region names are resolved through Tools `RegionHelper`; if the helper cannot resolve a stable region, `Unknown` is stored. Unreleased development databases with the old `biome` sector discovery column are recreated with the new `region` column on startup.

Players can hide the Rewards shortcut from `/ozt` and the inventory shortcut panel in Rewards player settings.

## JSON-only distribution

Settings defaults (`settings.default.json`) and translations (`i18n/*.json`)
are shipped only as JSON. Legacy default and translation `.properties` files
are no longer included. Runtime settings remain world-scoped as
`settings.<world>.json`; migration of an existing `settings.properties` and
its backup remains supported. Updating the package does not delete old files
already present on the server. Use `mvn clean package` for a fresh local
package; ZIP assembly also excludes stale legacy settings and translations.

## OZ Events integration

Event reports use the optional OZ Events provider. Install OZ Tools 0.45.0 or later before installing this plugin.
Gameplay continues when OZ Events is absent. Existing Discord event channel and thread
settings no longer route these reports. Configure the event language, retention and
optional Discord forwarding in OZ Events. Forwarding is disabled by default and
legacy settings do not enable it. Discord Connect 0.25.2 or later provides the optional threaded transport.
Per-event switches in this plugin's admin settings are enabled by default. Disabling a switch stops that event report while preserving gameplay.

## Currency selection

Administrators can select a currency per NPC type in the kill reward table, including bandits and other non-animal NPCs. The optional `currency` string in `killrewards.[worldname].json` applies to positive payouts and negative penalties. An omitted or empty value follows the current Wallet default. An unknown code blocks the transaction. Install updated OZ Tools and Wallet first.
