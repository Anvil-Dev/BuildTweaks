# BuildTweaks

> A zero-Mixin NeoForge 26.4.1 client mod bringing Tweakeroo's block placement & breaking tweaks to the RollingGate & AnvilLib ecosystem.
>
> 一个零 Mixin 的 NeoForge 26.4.1 客户端模组，将 Tweakeroo 的方块放置与破坏微调完整接入 RollingGate 与 AnvilLib 生态。

## Features | 主要特性

- **Block Placement Tweaks | 方块放置微调**:
  - `flexibleBlockPlacement` (5-way face overlay via `RGWorldRenderHelper` for offset/rotation)
  - `accurateBlockPlacement` (Carpet/Servux accurate orientation protocol encoding)
  - `fastBlockPlacement`, `placementRestriction` (`FACE`/`COLUMN`/`LINE`/`PLANE`/`LAYER`/`DIAG`), `placementGrid`, `placementLimit`
  - `angelBlock`, `scaffoldPlace`, `afterClicker`, `fakeSneakPlacement`, `pickBeforePlace`, `yMirror`
- **Block Breaking Tweaks | 方块破坏微调**:
  - `breakingRestriction` (`FACE`/`COLUMN`/`LINE`/`PLANE`/`LAYER`), `breakingGrid`
  - `blockTypeBreakRestriction` (blacklist/whitelist persisted in `config/rolling_gate/build_tweaks/lists.json`)
  - `breakReplace`, `hangableEntityBypass`, `blockReachOverride`, `entityReachOverride`
- **AnvilLib Radial Wheel & RollingGate UI**:
  - `B + W`: Open AnvilLib radial wheel menu (`WheelMenuBuilder`) for instant placement mode switching
  - `B + C`: Open `RGConfigScreen` for `build_tweaks`
  - `B + F` / `B + A` / `B + R` / `B + G` / `B + X`: Quick toggles via `RGKeybindManager`
