# CurseForge release prep — Poisonous Potato Update: Hotbar Crash Fix

**Status:** metadata and jar ready. **Nothing published.**
**Date:** 2026-12-24
**Repo:** `Vonix-Network/potatohotbarguard` (local checkout: `~/DEV/reimaginingpotatoes-hotbar-null-fix`)

## Files in this directory

| File | Purpose |
|---|---|
| `DESCRIPTION.md` | Full project description — paste into the CurseForge description editor |
| `SUMMARY.txt` | Project **Summary** field (check length ≤ 150 chars) |
| `RELEASE-PREP.md` | This document — naming, field values, pre-flight |

## Fields to enter

**Project Name**
```
Poisonous Potato Update: Hotbar Crash Fix
```

**Summary** (`SUMMARY.txt`)
```
Client-side fix for a Poisonous Potato Update 0.2.02a crash that closes Minecraft while the hotbar draws on 1.21.1. No server install, no gameplay change.
```

**Description** — paste `DESCRIPTION.md`.

**Category:** `Bug Fixes` (primary). Secondary if offered: `Utility`.

**Game version:** `1.21.1` · **Mod loader:** `NeoForge` only · **Environment:** **Client** only.

**Relations (CurseForge "Relations" tab):**

| Relation | Project | Why |
|---|---|---|
| Required dependency | Poisonous Potato Update (`reimagining-potatoes`, project 1001687) | The jar's TOML requires `reimaginingpotatoes` and shadows its mixin config; without the host mod there is nothing to patch |
| Incompatible | none | Nothing conflicts by design |

Note: CurseForge relations cannot pin versions. The jar's TOML pins `[0.2.02a, 0.2.03)` so an
upstream update stops with a clear error; say so in the description (already included).

**Licence:** LGPL-3.0-or-later (matches `LICENSE` and `gradle.properties`; the upstream mod's
`neoforge.mods.toml` also declares LGPL).

**Links:**
- Source / Issues: `https://github.com/Vonix-Network/potatohotbarguard`
- Upstream mod: `https://www.curseforge.com/minecraft/mc-mods/reimagining-potatoes`

## Artifact

- `potatohotbarguardbqa4-1.21.1-1.0.0.jar`
- sha256 `03e3138ac2a6845fdfdb867606250bf64fa8b7fa820cf42badc20caba6bf3ad2`
- Upload metadata: displayName `Poisonous Potato Update: Hotbar Crash Fix 1.0.0`,
  releaseType `release`, gameVersionNames `["Client","NeoForge","1.21.1"]`.

## Pre-flight before upload

- [ ] Owner approves the project name
- [ ] Create the CurseForge project (`potatohotbarguard` repo → link as source)
- [ ] Paste `SUMMARY.txt` and `DESCRIPTION.md`; set Environment = Client, loader = NeoForge, game version = 1.21.1
- [ ] Add required dependency relation on Poisonous Potato Update
- [ ] Upload `potatohotbarguardbqa4-1.21.1-1.0.0.jar` against the project ID
- [ ] Verify served file sha256 at `https://mediafilez.forgecdn.net/files/<id//1000>/<id%1000 padded>/potatohotbarguardbqa4-1.21.1-1.0.0.jar`

## Not done, deliberately

- Nothing was published to CurseForge; project creation is website-only.
- No pack-owner message or KB/wiki entry written.
