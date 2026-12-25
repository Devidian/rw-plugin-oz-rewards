# AGENTS.md

## Repository Purpose

This repository owns reward-specific economy rules for Rising World servers.

## Ownership

Owns:
- daily login reward rules and streak state
- combat reward rules for enemy NPCs and aggressive animals
- storm/lightning workaround reward rules
- reward player notifications and optional Discord reward messages

Does not own:
- wallet balances, currencies, or transaction persistence; those belong to `rw-plugin-oz-wallet`
- reusable storage, i18n, logging, and UI helpers; those belong to `rw-plugin-oz-tools`
- Discord transport internals; those belong to `rw-plugin-oz-discord-connect`

## Dependencies

- Hard runtime dependency: `rw-plugin-oz-tools`
- Required runtime integration: `rw-plugin-oz-wallet`
- Optional runtime integration: `rw-plugin-oz-discord-connect`

Wallet and Discord integrations must remain reflection based unless the dependency policy changes.

## Mandatory Workflow Rules

- Keep reward business logic inside this plugin.
- Do not duplicate reusable helpers from `rw-plugin-oz-tools`.
- Keep Wallet calls limited to the public default-currency API unless the task explicitly requires another currency.
- Treat changes to player settings keys or config keys as migration-sensitive.
- Follow `.codex/agents/*.toml` and `docs/policies/repository-policy.md`.
- Keep `README.md`, `HISTORY.md`, and `PLANS.md` aligned with behavior changes.
- Keep the `plugin.yml` entry class as the sole Rising World `Listener` and sole
  `registerEventListener(...)` target. It may only wire lifecycle, delegate
  events/settings, and expose thin compatibility facades; feature workflows,
  persistence, UI, integrations, and timers belong in thematic classes.

## Validation

- Run `scripts/verify-plugin-api.sh --summary`.
- Verify new Rising World API symbols with `scripts/verify-plugin-api.sh --class` or `--method`.
- Run `mvn -B -DskipTests package`.
- Run `mvn -B test` when tests are present.
- Runtime-smoke login, NPC kill, lightning workaround, missing Wallet, and optional Discord scenarios before release.

## CodeMap

For unfamiliar modules and cross-repository impact, start at [the local CodeMap](.codemap/README.md) and use the [CodeMap skill](.agents/skills/codemap/SKILL.md). Verify relevant source and update and validate affected entries when indexed information changes.

## Temporary resources — definition of done

- Every agent owns its scratch files, processes and delegated work. Pass these
  rules to every delegate. Use a private `mktemp -d` run under an absolute
  `RW_TEMP_ROOT` (default `${XDG_CACHE_HOME:-$HOME/.cache}/risingworld/runs`)
  outside Git or explicitly ignored. Record task, owner and state in RUN,
  assign unique subdirectories and track shared users until the last exits.
- Reuse safe persistent Maven, Yarn and npm caches. Serialize conflicting
  installs or isolate divergent artifacts, SNAPSHOTs and clean verification.
  Never routinely copy whole caches. Remove temporary stores after use.
- At last use, including failure or cancellation, stop owned services and
  remove disposable outputs. Use teardown where safe. Automate deletion only
  inside verified owned scratch areas. Never sweep TMPDIR, shared caches,
  active or foreign runs, or delete by age. Before removing clones or worktrees
  verify delivery, dirty files, local-only history and other users. Preserve
  needed work and branches. Use `git worktree remove`, never recursive deletion
  of registered trees. Review stale registrations before pruning.
- Verify delegates finished, cleanup and Git registrations before closing.
  Report cleanup even if empty. List each required recovery item or blocker
  with absolute path, task, owner, reason, approximate size and cleanup date
  or trigger. Recheck at that point. Unresolved cleanup stays open.
