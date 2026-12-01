# Create Stuff 'N Additions: context handoff (2026-11-30)

Paste this into a new chat to continue the work.

## Projects and locations
- **Mod**: Create Stuff 'N Additions, mod id `create_sa`, Java package `net.furtitwo.createstuffadditions`, version `2.1.5.a`. Addon for Create 6.0.6, Minecraft 1.21.1, Java 21, Mojang mappings.
- **NeoForge project (reference)**: `C:\Users\furti\RiderProjects\UnusualSquad\create-stuff-n-additions`, GitHub `furti-two/create-stuff-n-additions`, branch `1.21.1`. Was exported from MCreator, now maintained by hand (MCreator no longer used). At handoff it had 2 uncommitted changes: `build.gradle`, `item/NetheriteExoskeletonItem.java`.
- **Fabric port**: `C:\Users\furti\RiderProjects\UnusualSquad\fabric\create-stuff-n-additions`, clone of the above, branch `fabric/1.21.1` (remotes: `origin` = GitHub, `local` = NeoForge folder). Local commits, nothing pushed: `65aff4e` scaffold Loom, `35d4fb3` conversion, `04f8080` port fabric (`PORTING.md`).
- Old MCreator workspace `C:\Users\furti\MCreatorWorkspaces\create_stuff_1.21` is obsolete.

## Build rules
- `export JAVA_HOME="$HOME/.jdks/ms-21.0.9"` (system `java` is Java 8), default Gradle home `~/.gradle` only. Never `GRADLE_USER_HOME=~/.mcreator/gradle` (mixing homes crashed IntelliJ runs with "Module fml_earlydisplay reads another module named fml_earlydisplay"; fix: `./gradlew prepareClientRun prepareServerRun`).
- A running game client locks `build/moddev/artifacts/*.jar` (NeoForge).
- NeoForge: NeoForge `21.1.267` (bumped from 21.1.65: Create needs >= 21.1.152), ModDevGradle 1.0.21. `./gradlew runClient -PwithSable` adds the real Sable 2.0.6 + Veil 4.3.2 to the dev run only.
- Fabric: Loader 0.20.1, Fabric API 0.116.18+1.21.1, Loom with `officialMojangMappings()`. Create has **no official Fabric release for 1.21.1**: the port compiles against the WIP snapshot `com.simibubi.create:create-fucked-up-1.21.1:6.0.6+e4815c1` (mvn.devos.one/snapshots) + Porting-Lib 3.1.0-beta.72; Create is compileOnly unless `-PcreateRuntime`. Output `build/libs/create_sa-2.1.5.a.jar`.
- User develops in IntelliJ IDEA 2025.2.3 / Rider; org rules: answer without the "—" character.

## Architecture (NeoForge code after the refactor)
- `fuel/`: `FuelType` (HEAT = lava, HYDRAULIC = water, STEAM = lava tank 0 + water tank 1), `FuelStorage` (single API over the fluid capability; amounts in mB, display unit = mB/10; legacy `tagFuel`/`tagWater` migrated), `FuelableItem`, `FuelRefuel` (right-click a bucket/potion/sponge/burnable onto an item).
- `equipment/`: `FuelableChestplateItem` (was PoweredChestplateItem) base, `JetpackItem` (one flight model, per-tier `Stats` record), `ExoskeletonItem`, `CSAArmorMaterials` (all armour materials), `AnimatedArmorTextures`, `ChestplateTooltip`, `GrapplinHook` (1.20.1 physics: right-click hooks a block up to 75 blocks, 0.2 pull per tick, release with Impact).
- `client/equipment/`: one render layer for all powered chestplates (`FuelableChestplateLayer`), Flywheel partial models (`CreateSAPartialModels`, JSONs in `models/partial/`), `ChestplateVisuals` (per-item propeller layouts), `ArmorModelCache` (models baked once per reload), `SteamBarDecorator` (fuel + water bars), `client/GrapplinChainRenderer`, `client/DisabledEnchantmentTooltip` (red "[Disabled]" for config-disabled enchantments).
- `item/`: generic `tool/CSATools` + `CSAToolTier` + `ToolBehaviour` (blazing, experience), `armor/CSAArmorItem`, `tank/FluidTankItem`, `ShiftTooltip`. `init/CreateSaModItems` rewritten (same ids/field names).
- `logic/` (replaces the old MCreator `procedures/` package, the word "procedure" is no longer used): `tool/` (BlazingTools, ExperienceTools, PortableDrill), `drone/` (DroneModule base + Drill/Fan/Magnet/Vault modules, BrassDroneBehaviour, BrassCubeBehaviour, DroneControllerBehaviour, DroneCommon), `gadget/` (BlockPicker, Flamethrower, FlameProjectile FLAME/SOUL, CopperMagnet, HeapOfExperience), `tank/` (TankFilling, TossRefuelling), `armor/` (SlimeArmor, ExoskeletonPunch, NetheriteFireImmunity), `control/KeyActions`, `event/` (ConfigSync, DevPlayerDrops, DebugPosition). `util/TooltipLines` wraps tooltip text.
- `compat/sable/SubLevels`: optional Sable (moving structures) compat through the bundled Sable Companion 1.6.0 (jar-in-jar; without Sable it returns vanilla values). Used by the jetpack height check, Grapplin anchor + chain, Block Picker and LiftedBlockEntity.

## Decisions and fixes already made
- Kept all item ids and NBT/CustomData formats so worlds stay compatible.
- Fixed: inventory right-click refuel (wrote dead keys), exoskeleton crit knockback, netherite lava gliding, per-tick ItemStack writes, per-frame model baking, module menus closing at once (`BrassDroneGUIMenu` read order), vault break-off drops all 9 slots, enchantability (chestplates in vanilla armor tags without durability, slime armour in head/foot tags, rose quartz/blazing/experience tools in tool tags, gadgets enchantment value 10, custom enchantment cost windows widened, Digging weight 10 vs Chunk Eater 2), tank scooping a source now gives 1000 mB (100 units, like a bucket).
- Deliberately NOT fixed (known old bugs): Blazing auto-smelt and drill Digging never fire (hooks run after the block is removed), infinite water from waterlogged blocks, tank drains 10 mB even when the target accepts less, any potion counts as water when tossed, drone owner recognised by display name.
- Removed the fake `propeller_render_prop` block (user).

## Open work
- Fabric port, flagged by the conversion (see `PORTING.md`, 12 `PORT-TODO`): `CreativeFillingTankItem` calls `Screen.hasShiftDown()` unguarded (dedicated server crash), `FuelRefuel.giveToPlayer` lost its sound and can re-enter `PlayerTossMixin`, `PlayerRendererArmMixin` ignores its player argument, `DevPlayerDrops` now fires after death, `CreateSaMod.addNetworkMessage` dead code, repair tag `forge:ingots/brass` (probably `c:ingots/brass`), `blazing_*` models lost their emissive layer, stale PORT-TODO at `FuelableChestplateItem.java:131`.
- Nothing tested in game on Fabric. Suggested improvement not done: spawn jetpack back particles client side (server `yBodyRot` is not synced).
- Reusable workflow: `~/.claude/workflows/neoforge-to-fabric.js` (args `{ target, inPlace: true, baseBranch }` for in-place conversion of a git clone).
