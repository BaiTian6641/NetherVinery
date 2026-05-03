# NetherVinery NeoForge 1.21.1 Porting Record

Last updated: 2026-04-22

This document captures the current NeoForge 1.21.1 port state for NetherVinery after the archived source recovery, the Vinery 1.5.3 API migration pass, the first successful packaged NeoForge build, three targeted Vinery compatibility crash fixes, and the warped/crimson lattice particle-resource cleanup.

## 1. Project Snapshot

### Current State
- Source root: `C:\Users\weyst\Documents\Minecraft-Create-Delight-Aero\transplant-workdir\source-ports\nethervinery`
- Upstream mod name: `[Let's Do] NetherVinery`
- Build status: `./gradlew.bat build` passes on JDK 21
- Runtime status: local porting work is finished, startup reaches a world, and the warped/crimson lattice ownership crash plus the lattice break-particle texture regression both have local source fixes; the remaining validation step is whole-modpack integration testing before the port can be treated as runtime-clean
- Output artifact: `forge/build/libs/letsdo-nethervinery-forge-1.2.17.jar`
- Staged artifact copy: `C:\Users\weyst\Documents\Minecraft-Create-Delight-Aero\transplant-workdir\artifacts\nethervinery\letsdo-nethervinery-forge-1.2.17.jar`
- Java baseline: 21
- Minecraft target: 1.21.1
- NeoForge target: 21.1.209
- Architectury target: 13.0.8
- Vinery dependency target: 1.5.3

### Important Paths
| Purpose | Path |
|---|---|
| Source repo | `C:\Users\weyst\Documents\Minecraft-Create-Delight-Aero\transplant-workdir\source-ports\nethervinery` |
| Built NeoForge jar | `C:\Users\weyst\Documents\Minecraft-Create-Delight-Aero\transplant-workdir\source-ports\nethervinery\forge\build\libs\letsdo-nethervinery-forge-1.2.17.jar` |
| Staged artifact | `C:\Users\weyst\Documents\Minecraft-Create-Delight-Aero\transplant-workdir\artifacts\nethervinery\letsdo-nethervinery-forge-1.2.17.jar` |
| CDC integration reference | `C:\Users\weyst\Documents\Minecraft-Create-Delight-Aero\transplant-workdir\source-ports\createdelightcore\src\main\java\io\github\jasonsimpart\createdelightcore\content\contraption\components\actor\VineryHarvesterMovementBehaviorExtensions.java` |

## 2. What Changed

### Build And Dependency Migration
- Migrated the project from the original Forge 1.20.1 floor to Minecraft 1.21.1, NeoForge 21.1.x, Java 21, and Architectury 13.0.8.
- Reworked the old `forge` module into the NeoForge target while keeping the existing Architectury common/fabric split intact.
- Aligned the port with the current Vinery 1.5.3 API surface instead of trying to preserve old 1.20.1 helper signatures.

### Common-Source API Migration
- Replaced the old `ResourceLocation` subclass helper with a namespace/path factory because `ResourceLocation` is final on the target line.
- Updated the Architectury loot injection hook to the current `LootEvent.MODIFY_LOOT_TABLE` signature using `ResourceKey<LootTable>` and builder-based pool injection.
- Ported NetherVinery drink items to the current Vinery consumption model: effect suppliers are now wired separately, tooltip age logic uses the wine-year component, and the item applies effects manually on consume instead of relying on the old food-property path.
- Updated storage blocks and wine bottle blocks to the current `useWithoutItem(...)` interaction contract.
- Updated the Apple Press and custom mob-effect overrides to current 1.21.1 method signatures.

### Pack Compatibility Preservation
- Kept the standalone `nethervinery` namespace and object registry surface intact so Create Delight Core, KubeJS, and data-driven pack content do not need a Vinery-only remap.
- Preserved the direct NetherVinery block, item, worldgen, and effect ids the pack still references.

### Targeted Runtime Compatibility Fix
- Reproduced the NeoForge runtime crash against Vinery 1.5.3 where NetherVinery requested `MobEffectRegistry.IMPROVED_JUMP_BOOST` during mod construction and Vinery had not finished the matching setup stage yet.
- Verified against the latest Vinery source that `IMPROVED_JUMP_BOOST` still maps to `vinery:double_jump`, so the failure was lifecycle timing, not a removed effect id.
- Moved `NetherWineEffectSetup.setupWineEffects()` out of `NetherVinery.init()` and into a later common-setup hook on both NeoForge and Fabric, matching Vinery's own lifecycle pattern.
- Reproduced the follow-up NeoForge `RegisterEvent` crash where `NetherObjectRegistry` still built `MobEffectInstance` and `WineSettings` eagerly during item registration, leaving `this.effect` null under the modern Vinery load path.
- Removed the old eager food-property wiring from NetherVinery drink item registration so wine items now register with empty always-edible properties and receive their effect suppliers later through `NetherWineEffectSetup`, matching current Vinery 1.21.1 behavior.
- Reproduced the in-world `warped_lattice` placement crash after world entry and traced it to NetherVinery still registering raw Vinery `LatticeBlock` instances, which always create Vinery-owned `LatticeBlockEntity` instances bound to `EntityTypeRegistry.LATTICE`.
- Replaced the two NetherVinery lattice registrations with a Nether-owned lattice block and block entity, added a matching renderer/model-layer registration path, and redirected the broken lattice item-model textures to local NetherVinery plank textures so the lattice no longer renders as missing-texture before placement.
- Traced the remaining warped/crimson lattice break-particle missing-texture regression to stale `vinery:block/*lattice*` model references in the packaged blockstate resources and replaced those blockstate tables with unconditional mappings to the local `nethervinery:block/warped_lattice` and `nethervinery:block/crimson_lattice` models so particle lookup resolves against valid local textures again.

## 3. Failure Patterns That Mattered

| Symptom | Root cause | Fix used | Reusable lesson |
|---|---|---|---|
| Loot hook migration stalled even after the build floor was modernized | Architectury 13.0.8 no longer exposes the older four-parameter loot callback shape | Checked the local cached Architectury source jar and rewired the hook to `ResourceKey<LootTable>` plus `LootPool.Builder` | For Architectury event drift, inspect the exact cached source jar in `.gradle\caches` before guessing from older snippets |
| Drink items still compiled badly after the first registry pass | Current Vinery no longer expects the old tooltip/aging flow and applies drink effects through a separate supplier path | Mirrored the current Vinery `DrinkBlockItem` contract, then added a local `NetherWineEffectSetup` bridge for NetherVinery's own wine items | When a dependency mod has clearly moved an abstraction, copy the new pattern and add a thin compatibility layer instead of patching the old file piecemeal |
| Storage interaction overrides kept failing after the parent block was ported | The controlling interaction path moved from `use(...)` to `useWithoutItem(...)` in the current block API | Moved the NetherVinery storage blocks and bottle storage block to `useWithoutItem(...)` and matched the parent block behavior | After a superclass API rename, fix the overrides in subclasses immediately or the remaining compile errors will keep pointing at stale entry points |
| NetherVinery crashed on launch with `MobEffect with id vinery:double_jump does not exist` when paired with Vinery 1.5.3 | NetherVinery resolved Vinery custom-effect holders during mod construction, which is too early under NeoForge's parallel load path | Deferred `NetherWineEffectSetup.setupWineEffects()` to common setup in the platform entrypoints | When a dependent mod resolves another mod's registry holders, match the dependency's lifecycle stage instead of assuming constructor-time availability |
| NetherVinery still crashed during `RegisterEvent` after the first lifecycle fix with `Cannot invoke \"net.minecraft.core.Holder.value()\" because \"this.effect\" is null` | `NetherObjectRegistry` still used the discarded old Let's Do food-property path, eagerly constructing `MobEffectInstance` and `WineSettings` during item registration | Replaced eager wine item registration with empty always-edible item properties and let `NetherWineEffectSetup` attach suppliers later | When a dependency mod discards an old item-effect API, remove every eager registration path instead of only moving the obvious setup call |
| Placing `warped_lattice` or `crimson_lattice` crashed after world entry | NetherVinery reused Vinery's raw `LatticeBlock`, which always creates a Vinery-owned `LatticeBlockEntity` whose block entity type only accepts Vinery's own lattice blocks | Added a Nether-owned lattice block/block-entity/renderer path and registered its model layer separately, then replaced the broken warped/crimson lattice item textures with local assets | When an upstream block internally constructs its own block entity, addon ports must own both sides of that contract or extend the upstream block-entity type's valid block set |
| Breaking `warped_lattice` or `crimson_lattice` still produced missing-texture particles after the ownership fix | The lattice blockstates still resolved `vinery:block/*lattice*` model ids that no longer exist for NetherVinery's warped/crimson variants, so model-particle lookup fell through to missing assets | Replaced the warped/crimson lattice blockstate tables in both `assets/nethervinery` and `assets/vinery` with unconditional mappings to the valid local NetherVinery lattice models | When an invisible custom-rendered block still depends on block-model particles, fix the blockstate-model lookup path instead of only the renderer |

## 4. Known Risks

- This port is build-complete, reaches world entry, and now has local fixes for the lattice placement crash and lattice break-particle texture regression. Porting work is finished; the refreshed jar still needs direct modpack integration testing for warped/crimson lattice placement, break particles, harvesting, and CDC-adjacent interactions before it should be promoted beyond finished-port-awaiting-modpack-integration-test.
- `NetherEffects` still uses deprecated `Platform.isForge()` registration logic; it is only a warning right now, not a build blocker.
- The NeoForge client entrypoint still emits deprecation warnings around `EventBusSubscriber.Bus.MOD`, plus a non-fatal missing `EnvType.CLIENT` enum warning during the NeoForge compile.
- The tooltip age path uses the same client-level lookup pattern as current Vinery; if the upstream Vinery tooltip approach changes again, recheck this file first.

## 5. Commands Used

### Focused Compile
```powershell
.\gradlew.bat :forge:compileJava --console=plain --stacktrace
```

### Full NeoForge Build
```powershell
.\gradlew.bat :forge:build --console=plain --stacktrace
```

## 6. Resume Checklist
1. Copy the staged jar into the target pack runtime and validate grape worldgen, fermentation results, wine aging/effect scaling, wine rack interactions, and both `warped_lattice` / `crimson_lattice` placement, break-particle, and harvest paths.
2. Recheck CDC integration paths that depend on `NetherObjectRegistry`, especially the harvester behavior extension and any scripted namespace assumptions.
3. If modpack integration testing is clean, promote NetherVinery from `finished-port-awaiting-modpack-integration-test` to `completed-port` in the queue docs.