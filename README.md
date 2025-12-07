<div align="center">
<h1>WorldUtils</h1>

[![Build Status](https://img.shields.io/badge/build-passing-brightgreen.svg)](https://github.com/StarCodeClub/WorldUtils) [![Version](https://img.shields.io/badge/version-1.3.3--SNAPSHOT-blue.svg)](https://github.com/StarCodeClub/WorldUtils/releases) [![Minecraft](https://img.shields.io/badge/minecraft-1.20.X--latest-green.svg)](https://www.spigotmc.org/) [![Folia](https://img.shields.io/badge/folia-supported-pink)](https://papermc.io/downloads/folia) [![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

<h4>适用于高版本 Paper、Folia 的 Minecraft 服务端的插件，提供许多有关世界的实用功能和设置</h4>
<h4>Language: 简体中文 | [English](README_en.md)</h4>
</div>

## ✨ 特性

- **🔧 灵活**：层次化配置系统，支持配置继承，简单明确地完成功能设置
- **🔒 世界保护**：提供 9 种世界保护
- **🌍 独立世界属性**: 为每个世界设置单独的 GameMode
- **💬 消息**：支持使用下一代 MiniMessage 格式，ActionBar 提示玩家更加优雅，已做频繁触发优化
- **⚡ High Performance**：极度轻量，无冗余代码，插件大小仅65KB
- **🎯 权限系统**：精细的权限控制，支持使用权限绕过特定保护

## 🚀 快速开始

### 1.使用预编译二进制文件
**进入 [Releases](https://github.com/StarCodeClub/WorldUtils/releases) 获取最新的预编译版本**

### 2.自行编译

- **Java 21** 或更高版本
- **Maven 3.6+** (仅编译时需要)

1. 克隆仓库：
```bash
git clone https://github.com/StarCodeClub/WorldUtils.git
cd WorldUtils
```

2. 编译插件：
```bash
mvn clean package
```

3. 编译完成后，在 `target/` 目录下找到 `WorldUtils-1.3.0-SNAPSHOT.jar`

## 📖 使用方法

### 配置文件结构

```yaml
# 插件前缀 (MiniMessage 格式)
plugin-prefix: "<shadow:#000000FF><gradient:#ff7300:#ff3c00><b>[WU]</b></gradient></shadow>"

# 世界配置文件
configs:
  # 配置文件必须包含 default 节点，请勿删除！！！
  default:
    # 禁止玩家修改世界（放置方块，填充水、岩浆，放置画，修改物品展示框和花盆...）
    anti-world-edit: false
    # 禁止玩家 pvp (玩家互相伤害)
    anti-pvp: false
    # 禁止玩家进入世界 (folia 上无法立刻拦截，但于在2s内将会传送至 Fallback World)
    anti-player-enter: false
    # 如果发现玩家处于禁止进入的世界，将会将玩家传送至该世界出生点
    world-enter-fallback: "world"
    # 使爆炸在该世界不破坏方块 (EntityExplodeEvent)
    anti-explosion: false
    # 禁止玩家与该世界的方块交互 (打开容器，使用工作台等) (PlayerInteractEvent)
    anti-block-interaction: false
    # 禁止玩家在此世界使用物品 (丢雪球、鸡蛋，射箭，使用刷怪蛋等)
    anti-use-item: false
    # 禁止玩家攻击该世界的实体 (不包含玩家互相伤害)
    anti-attack-entity: false
    # 禁止玩家在该世界与实体交互 (骑乘坐骑，与村民交易等) (onPlayerInteractEntity)
    anti-entity-interaction: false
    # 禁止玩家在该世界捡起或丢弃物品 (PlayerPickupItemEvent, PlayerDropItemEvent)
    anti-pickup-drop-items: false

    # 为每个世界切换单独的游戏模式, 设置为空则为不更改
    world-gamemode: ""
    # 强制保持玩家在此世界的游戏模式
    # 需设置 world-gamemode 才会生效
    force-world-gamemode: false

    # 玩家无权限时 ActionBar 显示的提示 (MiniMessage 格式)
    # 已做频繁触发优化，1s 内只会发送一次, 填空字符串 "" 则不会向玩家发送
    message:
      anti-world-edit: "{plugin-prefix} <red>你没有权限修改这个世界.</red>"
      anti-pvp: "{plugin-prefix} <red>已禁止在该世界 PVP.</red>"
      # ... 其他消息

  # 继承配置示例
  common:
    parent: default  # 继承 default 配置
    anti-world-edit: true
    anti-explosion: true

  hub-config:
    parent: common  # 继承 common 配置
    anti-block-interaction: true
    anti-attack-entity: true

# 指定哪些世界使用哪个配置
world-config:
  "world": common        # world 世界使用 common 配置
  "hub": hub-config      # hub 世界使用 hub-config 配置
  "world_the_end": disable  # 在此世界禁用 WorldUtils
```

### 功能说明

| 保护类型                      | 说明        | 涵盖事件                    | Folia 支持                         |
|---------------------------|-----------|-------------------------|----------------------------------|
| `anti-world-edit`         | 禁止修改世界    | 禁止方块放置/破坏、桶操作、画/物品展示框交互 | 完整支持✅                            |
| `anti-pvp`                | 禁止玩家之间战斗  | 取消玩家间伤害                 | 完整支持✅                            |
| `anti-player-enter`       | 禁止玩家进入世界  | 拦截世界切换传送                | 无法立刻拦截，但可以在2s内传送至 fallback world |
| `anti-explosion`          | 禁止爆炸破坏方块  | 阻止TNT、苦力怕、烈焰弹爆炸 (非实体破坏) | 完整支持✅                            |
| `anti-block-interaction`  | 禁止与方块交互   | 拦截打开容器，使用工作台等           | 完整支持✅                            |
| `anti-attack-entity`      | 禁止攻击实体    | 禁止攻击或杀死非玩家实体            | 完整支持✅                            |
| `anti-entity-interaction` | 禁止与实体交互   | 拦截骑乘坐骑，使用栓绳，与村民交易等      | 完整支持✅                            |
| `anti-pickup-drop-items`  | 禁止丢弃/拿取物品 | 禁止玩家在该世界捡起或丢弃物品         | 完整支持✅                            |
| `anti-use-item`           | 禁止使用物品    | 拦截丢雪球、鸡蛋，射箭，使用刷怪蛋等      | 完整支持✅                            |
| `world-gamemode`          | 独立世界游戏模式  | 切换世界时更改游戏模式             | 完整支持✅                            |

## 🎮 命令与权限

### 命令列表

| 命令                                                | 说明         | 权限         |
|---------------------------------------------------|------------|------------|
| `/wu help`                                        | 显示帮助信息     | `wu.admin` |
| `/wu status`                                      | 查看保护设置总览   | `wu.admin` |
| `/wu status <world>`                              | 查看指定世界保护设置 | `wu.admin` |
| `/wu set-config <world> <protect_config/disable>` | 切换某世界的保护配置 | `wu.admin` |
| `/wu reload`                                      | 重载配置文件     | `wu.admin` |
| `/wu version`                                     | 显示插件版本     | `wu.admin` |

### 权限系统
本插件无任何默认权限
#### 管理员权限
- `wu.admin` - 使用所有 /wu 命令（默认：OP）

#### 绕过权限
- `wu.bypass.*` - 绕过所有世界保护（默认：OP）
- `wu.bypass.<world>.anti-world-edit` - 绕过指定世界的世界编辑保护
- `wu.bypass.<world>.anti-pvp` - 绕过指定世界的 PVP 保护
- `wu.bypass.<world>.anti-player-enter` - 绕过指定世界的进入保护
- `wu.bypass.<world>.anti-block-interaction` - 绕过指定世界的方块交互保护
- `wu.bypass.<world>.anti-attack-entity` - 绕过指定世界的攻击实体保护
- `wu.bypass.<world>.anti-entity-interaction` - 绕过指定世界的实体交互保护
- `wu.bypass.<world>.anti-pickup-drop-items` - 绕过指定世界的丢弃/拿取物品保护
- `wu.bypass.<world>.anti-use-item` - 绕过指定世界的使用物品保护
- `wu.bypass.change-gamemode` - 拥有次权限 WU 将不会修改您的游戏模式
---

如果您遇到问题或有功能建议，请在 [GitHub Issues](https://github.com/StarCodeClub/WorldUtils/issues) 提交。  
本项目采用 MIT 许可证，详见 [LICENSE](LICENSE) 文件。
