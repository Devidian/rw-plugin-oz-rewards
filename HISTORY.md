# History / Changelog / Commitlog

<https://www.conventionalcommits.org/en/v1.0.0/>

## Unreleased

## [0.7.0] - 2026-12-26

- Add a currency selector for all NPC kill rewards and penalties.

## [0.6.3] - 2026-12-18

- The Rewards shortcut is hidden by default. Existing preferences are preserved.
- Requires Rising World 0.9.4.5 and OZ Tools 0.37.0.

## [0.6.2] - 2026-12-04 | Localized tooltips

- Localized tooltips identify the reward editing action.
- Requires OZ Tools 0.31.3 or later.

## [0.6.1] - 2026-12-01 | Rising World 0.9.4

- Update the provided Rising World Plugin API to 0.9.4.


## [0.6.0] - 2026-11-28 | OZ Events integration

- Reward and discovery events are available through OZ Events with per-event controls. Previous Discord event channel settings are ignored.
- Requires OZ Tools 0.31.0 or later. OZ Events is optional.

## [0.5.3] - 2026-11-27 | OZ Rewards payout recovery

- Sector discovery eligibility survives Wallet outages and reloads. Confirmed payouts are recorded once. Uncertain payments stay pending for review to prevent duplicate deposits.
- Review unresolved claims before rollback and retain the corresponding Wallet entries.

## [0.5.1] - 2026-10-15 | Discord event threads

- feat: Route reward Discord announcements into a configurable thread.

## [0.5.0] - 2026-10-13 | World reward catalog

- feat: keep the first sector discoverer immediately and announce the destination region after a configurable delay.
- feat: migrate kill payouts to a world-specific JSON catalog and provide an admin editor for all NPC types, including penalties.
- ui: add a dedicated reward-management icon in modern and classic styles.

## [0.4.2] - 2026-09-30 | Correct sector region

- fix: use the world region rather than the biome name in sector discovery messages.

## [0.4.1] - 2026-09-25 | Reward settings and orbit threshold

- fix: use chunk Y 16 as the orbit default and cap older higher settings at 16.
- change: allow admins to select lightning and sector-discovery message modes and the sector reward mode.

## [0.4.0] - 2026-09-23 | JSON-only settings runtime

- change: use world-scoped JSON settings only; transfer legacy Properties values manually.

## [0.3.15] - 2026-09-19 | German sector cap setting

- change: translate the sector-discovery coordinate-cap editor entry to German.

## [0.3.12] - 2026-09-18 | Release pipeline compatibility

- fix: install PluginAPI 0.9.3.2 in release validation and publishing workflows.

## [0.3.11] - 2026-09-18 | Sector discovery reward cap

- feat: cap each sector coordinate independently for discovery-reward calculation, defaulting to absolute coordinate `100` and configurable by administrators.

## [0.3.10] - 2026-09-05 | PluginAPI compatibility

- build: update the bundled PluginAPI and default settings baseline for the native web release wave.
- feat: add configurable biome-specific reward handling.
- change: migrate Rewards settings and translations to JSON while retaining existing configuration.

## [0.3.9] - 2026-08-05 | CI maintenance

- build: maintain the GitHub Actions release workflow.

## [0.3.8] - 2026-08-03 | Localized reward announcements

- fix: localize lightning and first sector-discovery announcements for every online recipient

## [0.3.7] - 2026-07-24 | Shared runtime bridges

- refactor: use the synchronized optional Discord bridge for configured bot-language messages
- refactor: keep the plugin entry point limited to lifecycle wiring and event delegation
- change: update the shared OZ Tools dependency to version 0.23.8

## [0.3.6] - 2026-07-24 | Ghoul rewards

- change: treat ghouls as rewardable enemy NPCs by default

## [0.3.5] - 2026-07-21 | Shared Tools update

- change: update the shared OZ Tools dependency to version 0.23.1

## [0.3.4] - 2026-07-20 | Advanced button controls

- change: update the shared OZ Tools UI dependency to the stable button controls

## [0.3.3] - 2026-07-20 | Decimal settings

- feat: expose decimal reward values in the in-game admin settings

## [0.3.2] - 2026-07-20 | Update metadata

- change: publish the canonical GitHub release source for OZ Tools update management

## [0.3.1] - 2026-07-14 | Icon set polish

- change: rename the Rewards plugin icon key to its final semantic name

## [0.3.0] - 2026-06-08 | Region-based discovery

- feat: resolve sector discovery regions through Tools `RegionHelper`
- feat: add player setting to hide the Rewards shortcut from `/ozt` and the inventory shortcut panel

## [0.2.0] - 2026-05-26 | Shared plugin status panel

- feat: use the shared Tools info icon for the Rewards radial Info/Status entry
- feat: add shared Tools Info/Status panel content for Rewards and route `/rewards status` to it
- feat: complete grouped admin settings metadata and i18n labels for Rewards settings
- refactor: route Rewards settings logging through the main `OZ.Rewards` logger

## [0.1.0] - 2026-05-19

- fix: reward defensive-aggressive animal kills such as wolves
- fix: restore colored one-line plugin welcome message
- feat: scaffold OZ Rewards from `rw-plugin-maven-template`
- feat: add daily login, bandit kill, aggressive animal kill, and storm lightning workaround rewards
- feat: integrate Wallet and Discord Connect by reflection
- feat: add player notification settings and English/German translations
- feat: add configurable bandit NPC type IDs with defaults for bandit and desert bandit
- feat: rename bandit rewards to enemy NPC rewards and add skeleton definition matching
- feat: add admin-only Enemy NPC debug setting for unrewarded NPC kills
- fix: count lightning environment damage during hurricane weather
- feat: include NPC type names and login streaks in Wallet reward reasons
- fix: close the rewards radial menu before showing status from the menu
- chore: update default reward values for bandit, animal, login streak factor, and lightning
- feat: add configurable one-time orbit and hell visit rewards with global chat announcements
- feat: add configurable sector discovery rewards with first-only and per-player modes
- initial development version
- fix: rename sector discovery metadata from biome to region and recreate the unreleased SQLite discovery table shape
