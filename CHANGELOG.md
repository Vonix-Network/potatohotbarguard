# Changelog

All notable changes to Poisonous Potato Update: Hotbar Crash Fix.

## [Unreleased]

## [1.21.1-1.0.0] — 2026-12-24

### Added

- Client-side fix for the `Gui.renderItemHotbar` crash caused by Poisonous Potato Update 0.2.02a's
  `client.GuiMixin` (`NullPointerException: Cannot invoke "Player.getInventory()" because "player"
  is null`). The mod shadows `reimaginingpotatoes.mixins.json` with `client.GuiMixin` removed and
  reimplements the same hotbar `HOVERED` component refresh with a null check on the camera player.
- Runtime startup log line showing which jar the shadowed config resolved from, so a log proves the
  fix is in effect.
- Verification harness (`harness/`) that reproduces the crash without the jar and confirms a clean
  return with it, in a real NeoForge 21.1 client.

### Notes

- Mod id is `potatohotbarguardbqa4`; the hash-tuned suffix is required for FML root-resource
  precedence and must not be renamed without re-running the boot and client verification.
- Dependency on `reimaginingpotatoes` is pinned to `[0.2.02a, 0.2.03)`; remove this jar before
  updating Poisonous Potato Update.
