# Settings and player UI
<!-- codemap-id: rw-plugin-oz-rewards/settings -->

## Responsibility

Configure rules and manage player-facing notifications.

## Source and tests

- [`PluginSettings`](../../src/de/omegazirkel/risingworld/rewards/PluginSettings.java) — reward settings.
- [`RewardManagementOverlay`](../../src/de/omegazirkel/risingworld/rewards/RewardManagementOverlay.java) — management UI.
- [`RewardsRuntime`](../../src/de/omegazirkel/risingworld/RewardsRuntime.java) — publishes structured reward events.
- [Tests](../../src-test/de/omegazirkel/risingworld/rewards/) cover repository behavior. Verify relevant scenarios before implementing changes.
- [Repository index](../README.md) and [settings defaults](../../src/settings.default.json).
