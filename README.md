# ⚔️ SurvivalPlus — Minecraft Spigot Plugin

A Spigot/Paper plugin that enhances the vanilla survival experience with kits, player stats, quality-of-life commands, and customizable messages.

![Java](https://img.shields.io/badge/Java-17+-orange?style=flat-square&logo=java)
![Spigot](https://img.shields.io/badge/Spigot-1.20+-yellow?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-green?style=flat-square)

---

## ✨ Features

- 📦 **Kit system** — fully configurable kits with cooldowns via `config.yml`
- 🎉 **Custom join/quit messages** — personalized with color codes
- 🛡 **New player protection** — cancels fall damage on first login
- 💚 `/heal` — restore full health, hunger and saturation
- 🍖 `/feed` — restore hunger and saturation
- 📊 `/stats` — shows session death count per player
- 🔒 Permission-based commands (`survivalplus.heal`, `survivalplus.feed`, `survivalplus.kit`)

---

## 🚀 Installation

1. Download or build `SurvivalPlus.jar`
2. Drop into your server's `/plugins/` folder
3. Restart the server
4. Edit `plugins/SurvivalPlus/config.yml` as needed
5. Use `/reload` or restart to apply config changes

### Build from source

```bash
git clone https://github.com/RoxyRg/mc-survivalplus.git
cd mc-survivalplus
mvn clean package
# Output: target/SurvivalPlus-1.0.0.jar
```

---

## 📋 Commands

| Command | Permission | Description |
|---------|-----------|-------------|
| `/kit <name>` | `survivalplus.kit` (default: all) | Claim a kit |
| `/heal [player]` | `survivalplus.heal` (default: op) | Full heal |
| `/feed [player]` | `survivalplus.feed` (default: op) | Full feed |
| `/stats [player]` | _(open)_ | View session death stats |

---

## ⚙️ Configuration

Edit `config.yml` to customize kits, cooldowns, and messages:

```yaml
kits:
  starter:
    cooldown_seconds: 0
    items:
      - material: STONE_SWORD
        amount: 1
        name: "Starter Sword"
      - material: BREAD
        amount: 16
```

Color codes use the `§` prefix (e.g., `§a` = green, `§e` = yellow, `§c` = red).

---

## 🔧 Requirements

- Java 17+
- Spigot or Paper 1.20+

---

## 👤 Author

**Alan Méndez** — [github.com/RoxyRg](https://github.com/RoxyRg)

---

## 📄 License

MIT
