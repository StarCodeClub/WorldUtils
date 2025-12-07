<div align="center">
<h1>WorldUtils</h1>

[![Build Status](https://img.shields.io/badge/build-passing-brightgreen.svg)](https://github.com/StarCodeClub/WorldUtils) [![Version](https://img.shields.io/badge/version-1.3.3--SNAPSHOT-blue.svg)](https://github.com/StarCodeClub/WorldUtils/releases) [![Minecraft](https://img.shields.io/badge/minecraft-1.20.X--latest-green.svg)](https://www.spigotmc.org/) [![Folia](https://img.shields.io/badge/folia-supported-pink)](https://papermc.io/downloads/folia) [![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

<h4>A plugin for high-version Paper, Folia Minecraft servers, providing many practical world-related features and settings</h4>
</div>

> [!WARNING]
> 
> This plugin does not yet support multiple languages and currently only has a Simplified Chinese version. 
> If you are a user of other languages, please wait for further updates.

## ✨ Features

- **🔧 Flexible**: Hierarchical configuration system with support for configuration inheritance, making feature settings simple and clear
- **🔒 World Protection**: Provides 9 types of world protection
- **🌍 Independent World Properties**: Set separate GameMode for each world
- **💬 Messages**: Supports next-generation MiniMessage format, ActionBar notifications for players are more elegant, optimized for frequent triggers
- **⚡ High Performance**: Extremely lightweight, no redundant code, plugin size only 65KB
- **🎯 Permission System**: Fine-grained permission control, supports using permissions to bypass specific protections

## 🚀 Quick Start

### 1. Using Pre-compiled Binaries
**Visit [Releases](https://github.com/StarCodeClub/WorldUtils/releases) to get the latest pre-compiled version**

### 2. Build Yourself

- **Java 21** or higher
- **Maven 3.6+** (only required for compilation)

1. Clone the repository:
```bash
git clone https://github.com/StarCodeClub/WorldUtils.git
cd WorldUtils
```

2. Compile the plugin:
```bash
mvn clean package
```

3. After compilation, find `WorldUtils-1.3.0-SNAPSHOT.jar` in the `target/` directory

## 📖 Usage

### Configuration File Structure

```yaml
# Plugin prefix (MiniMessage format)
plugin-prefix: "<shadow:#000000FF><gradient:#ff7300:#ff3c00><b>[WU]</b></gradient></shadow>"

# World configuration files
configs:
  # The configuration file must include the default node, please do not delete!!!
  default:
    # Prevent players from modifying the world (placing blocks, filling with water/lava, placing paintings, modifying item frames and flower pots...)
    anti-world-edit: false
    # Prevent players from PVP (players damaging each other)
    anti-pvp: false
    # Prevent players from entering the world (cannot be intercepted immediately on Folia, but will be teleported to Fallback World within 2s)
    anti-player-enter: false
    # If a player is found in a world where entry is prohibited, the player will be teleported to that world's spawn point
    world-enter-fallback: "world"
    # Make explosions not destroy blocks in this world (EntityExplodeEvent)
    anti-explosion: false
    # Prevent players from interacting with blocks in this world (opening containers, using workbenches, etc.) (PlayerInteractEvent)
    anti-block-interaction: false
    # Prevent players from using items in this world (throwing snowballs, eggs, shooting arrows, using spawn eggs, etc.)
    anti-use-item: false
    # Prevent players from attacking entities in this world (does not include player vs player damage)
    anti-attack-entity: false
    # Prevent players from interacting with entities in this world (riding mounts, trading with villagers, etc.) (onPlayerInteractEntity)
    anti-entity-interaction: false
    # Prevent players from picking up or dropping items in this world (PlayerPickupItemEvent, PlayerDropItemEvent)
    anti-pickup-drop-items: false

    # Set separate game mode for each world, leave empty to not change
    world-gamemode: ""
    # Force maintain player's game mode in this world
    # Requires world-gamemode to be set to take effect
    force-world-gamemode: false

    # ActionBar notification displayed when player lacks permission (MiniMessage format)
    # Optimized for frequent triggers, will only send once within 1s, fill with empty string "" to not send to player
    message:
      anti-world-edit: "{plugin-prefix} <red>You don't have permission to modify this world.</red>"
      anti-pvp: "{plugin-prefix} <red>PVP is disabled in this world.</red>"
      # ... other messages

  # Inheritance configuration example
  common:
    parent: default  # Inherit default configuration
    anti-world-edit: true
    anti-explosion: true

  hub-config:
    parent: common  # Inherit common configuration
    anti-block-interaction: true
    anti-attack-entity: true

# Specify which worlds use which configuration
world-config:
  "world": common        # world world uses common configuration
  "hub": hub-config      # hub world uses hub-config configuration
  "world_the_end": disable  # Disable WorldUtils in this world
```

### Feature Description

| Protection Type            | Description              | Covered Events                                    | Folia Support                           |
|---------------------------|--------------------------|--------------------------------------------------|----------------------------------------|
| `anti-world-edit`         | Prevent world modification| Prevent block placement/destruction, bucket operations, painting/item frame interaction | Full support✅                          |
| `anti-pvp`                | Prevent player combat     | Cancel damage between players                     | Full support✅                          |
| `anti-player-enter`       | Prevent world entry       | Intercept world switching teleportation           | Cannot intercept immediately, but can teleport to fallback world within 2s |
| `anti-explosion`          | Prevent explosion block damage | Prevent TNT, creeper, fireball explosions (non-entity damage) | Full support✅                          |
| `anti-block-interaction`  | Prevent block interaction | Intercept opening containers, using workbenches, etc. | Full support✅                          |
| `anti-attack-entity`      | Prevent entity attack     | Prevent attacking or killing non-player entities  | Full support✅                          |
| `anti-entity-interaction` | Prevent entity interaction| Intercept riding mounts, using leads, trading with villagers, etc. | Full support✅                          |
| `anti-pickup-drop-items`  | Prevent item pickup/drop  | Prevent players from picking up or dropping items in this world | Full support✅                          |
| `anti-use-item`           | Prevent item usage        | Intercept throwing snowballs, eggs, shooting arrows, using spawn eggs, etc. | Full support✅                          |
| `world-gamemode`          | Independent world game mode| Change game mode when switching worlds            | Full support✅                          |

## 🎮 Commands & Permissions

### Command List

| Command                                            | Description                 | Permission   |
|---------------------------------------------------|----------------------------|--------------|
| `/wu help`                                        | Show help information       | `wu.admin`   |
| `/wu status`                                      | View protection settings overview | `wu.admin`   |
| `/wu status <world>`                              | View specified world protection settings | `wu.admin`   |
| `/wu set-config <world> <protect_config/disable>` | Switch world protection configuration | `wu.admin`   |
| `/wu reload`                                      | Reload configuration file   | `wu.admin`   |
| `/wu version`                                     | Show plugin version         | `wu.admin`   |

### Permission System
This plugin has no default permissions
#### Admin Permissions
- `wu.admin` - Use all /wu commands (default: OP)

#### Bypass Permissions
- `wu.bypass.*` - Bypass all world protections (default: OP)
- `wu.bypass.<world>.anti-world-edit` - Bypass world edit protection in specified world
- `wu.bypass.<world>.anti-pvp` - Bypass PVP protection in specified world
- `wu.bypass.<world>.anti-player-enter` - Bypass entry protection in specified world
- `wu.bypass.<world>.anti-block-interaction` - Bypass block interaction protection in specified world
- `wu.bypass.<world>.anti-attack-entity` - Bypass entity attack protection in specified world
- `wu.bypass.<world>.anti-entity-interaction` - Bypass entity interaction protection in specified world
- `wu.bypass.<world>.anti-pickup-drop-items` - Bypass item pickup/drop protection in specified world
- `wu.bypass.<world>.anti-use-item` - Bypass item usage protection in specified world
- `wu.bypass.change-gamemode` - With this permission, WU will not modify your game mode
---

If you encounter problems or have feature suggestions, please submit them at [GitHub Issues](https://github.com/StarCodeClub/WorldUtils/issues).  
This project is licensed under the MIT License, see [LICENSE](LICENSE) file for details.