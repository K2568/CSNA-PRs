<p align="center">
  <img src="docs/create_stuff_title.png" alt="Create Stuff 'N Additions" width="720">
</p>

<p align="center">
  <b>Dominate your environment with Create technology.</b><br>
  Jetpacks, exoskeletons, steam-powered tools and gadgets for the <a href="https://github.com/Creators-of-Create/Create">Create</a> mod.
</p>

<p align="center">
  <a href="https://www.curseforge.com/minecraft/mc-mods/create-stuff-additions"><img src="https://img.shields.io/badge/CurseForge-36M%2B%20downloads-f16436?logo=curseforge&logoColor=white" alt="CurseForge"></a>
  <a href="https://modrinth.com/mod/create-stuff-additions"><img src="https://img.shields.io/modrinth/dt/create-stuff-additions?logo=modrinth&label=Modrinth&color=00af5c" alt="Modrinth"></a>
  <a href="https://discord.gg/k3fGJwJqzu"><img src="https://img.shields.io/badge/Discord-join-5865F2?logo=discord&logoColor=white" alt="Discord"></a>
  <a href="https://ko-fi.com/furtitwo"><img src="https://img.shields.io/badge/Ko--fi-support-ff5e5b?logo=kofi&logoColor=white" alt="Ko-fi"></a>
</p>

---

## Introduction

**Create Stuff 'N Additions** takes the brass, andesite and copper of Create and turns them into gear you wear and use. Strap on a
jetpack and fly over your factory, put on an exoskeleton for extra strength and mining speed, or grab a portable drill that digs
a 3x3 tunnel in seconds (or a chunk in minutes)

Every piece of equipment runs on fuel, and the tier decides what it consumes:

| Tier | Power | Fuel                                                       |
|---|---|------------------------------------------------------------|
| **Andesite** | Heat | Fuel (Lava, or any furnace fuel coal, wood, blaze rods...) |
| **Copper** | Hydraulic | Water                                                      |
| **Brass / Netherite** | Steam | Fuel x Water                                               |

Fill your gear with a Create spout, with the mod's tanks, by right-clicking fuel onto it in your inventory (hold **CTRL** to pour the
whole stack), or by holding it in your off hand and tossing fuel with **Q**.

## Features

- **Jetpacks**: Andesite, Copper, Brass and Netherite jetpacks. Hover, sprint through the air, boost your elytra glide, and dive
  underwater. A **Back Jetpack** frees your chest slot for real armour (Curios on NeoForge/Forge, Accessories or Trinkets on Fabric).
- **Exoskeletons**: Andesite, Copper, Brass and Netherite exoskeletons that give Strength, Haste and more while fuelled.
- **Gadgets**: Portable Drill, Flamethrower, Grapplin Whisk, Block Picker, Copper Magnet, Drone Controller.
- **Tanks**: Small, Medium and Large Fueling (lava) and Filling (water) tanks to refuel on the go, plus a Creative Filling Tank.
- **Tools and weapons**: Copper, Zinc and Brass tools, Blazing tools that smelt what they mine, Rose Quartz tools faster than
  diamond, and Experience tools.
- **Armour**: Copper, Zinc and Brass armour, Slime Helmet and Slime Boots.
- **Gadget enchantments**:

  | Enchantment | Goes on | Effect                             |
  |---|---|------------------------------------|
  | Above The Clouds | Jetpacks | No height limit                    |
  | Digging | Portable Drill | Mines 3x3                          |
  | Chunk Eater | Portable Drill | Veinmine like but on ALL BLOCKS    |
  | Gravity Gun | Block Picker | Picks up and throws mobs           |
  | Hellfire | Flamethrower | Place fire, Item cooking           |
  | Impact | Grapplin Whisk | Hits what you pull scaled on speed |

- New Create recipes for vanilla items: chainmail armour, coral, netherrack, crying obsidian, magma cream and more, through
  haunting, filling and the mechanical crafter.
- Full set of translations (English, French, German, Spanish, Norwegian, Russian, Ukrainian, Chinese)
thanks to :
  - Robocraft999
  - VladisCrafter
  - ZipeStudio
  - OMEGAU371
  - maingvaldsen
  - Hardziplay
  - MagickSchmagick
  - hamster768

- Configurable: flight speeds, max heights, tank capacities, and every enchantment can be turned off.

## Downloads

| Minecraft | Loader | Branch |
|---|---|---|
| 1.21.1 | NeoForge | [`neoforge/1.21.1`](../../tree/neoforge/1.21.1) |
| 1.20.1 | Forge | [`forge/1.20.1`](../../tree/forge/1.20.1) |
| 1.20.1 | Fabric (Create Fabric) | [`fabric/1.20.1`](../../tree/fabric/1.20.1) |

Get the jars from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/create-stuff-additions/files) or
[Modrinth](https://modrinth.com/mod/create-stuff-additions/versions). Older versions exist for 1.19.2, 1.18.2 and 1.17.1.
You are free to use the mod in modpacks.

## Isn't that mod Mcreator ???

Create Stuff 'N Additions started as a small set of gadgets for **Mechanical Life**, a French Minecraft server, made by
**Furti_Two** with [MCreator](https://mcreator.net). MCreator made it possible to ship the first jetpacks and exoskeletons quickly,
and the mod grew from there to tens of millions of downloads. Growing on MCreator came with a small cost, every jetpack had its own copy of a 220-line flight procedure, fuel was stored in two places
at once, and models were rebuilt every frame 🌞

But mainly, the main concern was ✨*the trust*✨ of Modpack Creators about this mod. Being Mcreator and closed source is THE WORST possible way
to make people trust a developper. Fixing bugs are not enough, making the mod open source is..

The MCreator heritage is still visible in a few class names, and the details of the rewrite are in
[`docs/REFACTOR_PLAN.md`](docs/REFACTOR_PLAN.md).

## Usage of AI

AI coding assistants help with porting between loaders, refactoring the old MCreator code and debugging.
All designs, models, textures and gameplay are totally hand-made or modified version of Create's Assets, and every change is reviewed and tested in game before release, the skeleton of the project is totally made by Furti_Two. And the future of the projet is in his/your hands, not AI.

## Make your own addon

The fuel, jetpack and exoskeleton systems are open classes, so an addon can add its own jetpack or exoskeleton without copying
any flight or fuel code. The examples below target **NeoForge 1.21.1**.

### 1. Add the dependency

`build.gradle`:

```groovy
repositories {
    maven { url = "https://maven.createmod.net" } // Create, Ponder, Flywheel
    exclusiveContent {
        forRepository { maven { url = "https://api.modrinth.com/maven" } }
        filter { includeGroup("maven.modrinth") }
    }
}

dependencies {
    implementation("com.simibubi.create:create-1.21.1:6.0.6-98:slim") { transitive = false }
    implementation("net.createmod.ponder:Ponder-NeoForge-1.21.1:1.0.56")
    compileOnly("dev.engine-room.flywheel:flywheel-neoforge-api-1.21.1:1.0.4")
    runtimeOnly("dev.engine-room.flywheel:flywheel-neoforge-1.21.1:1.0.4")
    // Create Stuff 'N Additions 2.1.5.a for NeoForge 1.21.1 (Modrinth version id)
    implementation("maven.modrinth:create-stuff-additions:jsZVY2a0")
}
```

`neoforge.mods.toml`:

```toml
[[dependencies.my_addon]]
modId = "create_sa"
type = "required"
versionRange = "[2.1.5.a,)"
ordering = "AFTER"
side = "BOTH"
```

### 2. Create a jetpack

Extend `JetpackItem` and give it its `Stats`. Flight (hover, sprint, elytra boost, swimming), fuel drain, the fuel bar, the tooltip,
refuelling and the Above The Clouds enchantment all come from the base class.

```java
import net.furtitwo.createstuffadditions.fuel.FuelType;
import net.furtitwo.createstuffadditions.item.armor.JetpackItem;

public class IronJetpackItem extends JetpackItem {
    public static final Stats STATS = new Stats(
            vars -> 0.25,     // flight speed (a constant, or a Create Stuff 'N Additions config value read from vars)
            vars -> 24,       // max height above the ground while hovering, in blocks
            40, 10, 20,       // ticks between two fuel drains: swimming, gliding with an elytra, hovering
            2, 3, 0.1,        // glide speed caps (horizontal, vertical), climb factor when looking up
            0.3, 0.15, 0.1,   // hover: max upward speed, lift per tick, fall brake
            ResourceLocation.parse("create_sa:steam_noise"), 0.1f, 2f); // work sound, volume, pitch

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("my_addon", "textures/models/armor/iron_jetpack.png");

    public IronJetpackItem() {
        // armour material, properties, fuel, tooltip key, makes piglins neutral, stats
        super(MyArmorMaterials.IRON_JETPACK, new Item.Properties(), FuelType.STEAM, "iron_jetpack", false, STATS);
    }

    @Override
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
        return TEXTURE;
    }
}
```

Register it like any item (`DeferredRegister.Items`), with your own `ArmorMaterial` holder. Need something special? Override the
hooks: `onFueledTick`, `hover`, `glide`, `swim`, `sprint`, `trailParticle`, or the particle methods.

### 3. Or an exoskeleton

```java
public class IronExoskeletonItem extends ExoskeletonItem {
    public IronExoskeletonItem() {
        super(MyArmorMaterials.IRON_EXOSKELETON, new Item.Properties(), FuelType.HEAT, "iron_exoskeleton", false,
                List.of(new Effect(MobEffects.MOVEMENT_SPEED, 18, 1)), // effect, duration (ticks), amplifier
                60,                                                    // ticks between two fuel drains
                ResourceLocation.parse("create_sa:steam_noise"), 0.1f, 2f);
    }

    // + getArmorTexture, like the jetpack
}
```

### 4. Tags and translations

The fluid tank is added to your item automatically (any `FuelableItem` gets tanks matching its `FuelType`). What you still need are
the tags, in your addon's `data/create_sa/tags/item/` folder:

| Tag | Add your item when... |
|---|---|
| `create_sa:jetpack` | It is a jetpack. **Required**: the flight key and Above The Clouds only work on this tag. |
| `create_sa:fuelable` | It uses lava (Heat or Steam): tanks, Q-tossing and spouts can fuel it. |
| `create_sa:fillable` | It uses water (Hydraulic or Steam): tanks, Q-tossing and spouts can fill it. |
| `create_sa:fuelable_chestplates` | It is a powered chestplate (jetpack or exoskeleton). |

```json
{
  "replace": false,
  "values": ["my_addon:iron_jetpack"]
}
```

And in your lang file, the description shown when holding SHIFT, using the tooltip key passed to the constructor:

```json
"item.my_addon.iron_jetpack": "Iron Jetpack",
"item_desc.iron_jetpack.desc": "A heavy steam jetpack forged from iron."
```

### 5. Looks

Your jetpack is drawn with the texture from `getArmorTexture` on the vanilla armour model. For a 3D model, register your own
`IClientItemExtensions` with `getHumanoidArmorModel` in `RegisterClientExtensionsEvent`, like for any custom armour. The animated
propellers and cogs of the built-in jetpacks are not a public API yet: if your addon needs them, open an issue.

### Tips

- The fuel helpers live in `FuelStorage` (`hasFuel`, `consume`, `fill`, `isFlying`) and work on any item with a fuel tank,
  including the ones from Create Stuff 'N Additions.
- `FuelType` decides the tanks: `HEAT` = lava, `HYDRAULIC` = water, `STEAM` = both.
- Keep your item ids stable: the fuel is stored on the item stack, so renaming an item empties it in existing worlds.

## Building from source

```bash
git clone https://github.com/furti-two/create-stuff-n-additions.git
cd create-stuff-n-additions
git checkout neoforge/1.21.1   # or forge/1.20.1, fabric/1.20.1
./gradlew build                # the jar ends up in build/libs/
```

NeoForge 1.21.1 needs Java 21, Forge and Fabric 1.20.1 need Java 17.

## Links and credits

- **Author**: [Furti_Two](https://www.curseforge.com/members/furti_two/projects)
  ([YouTube](https://www.youtube.com/@FurtiTwo), [Modrinth](https://modrinth.com/user/furti-two))
- **Contributors**: FuzeIII, To0pa
- **Mascot**: Unusual_Squad
- **Bug reports and ideas**: [GitHub issues](https://github.com/furti-two/create-stuff-n-additions/issues) or
  [Discord](https://discord.gg/k3fGJwJqzu)
- **Support the project**: [Ko-fi](https://ko-fi.com/furtitwo)

Create Stuff 'N Additions is an addon for [Create](https://github.com/Creators-of-Create/Create) and is not affiliated with the
Create team.
