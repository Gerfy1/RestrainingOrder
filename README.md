# RestrainingOrder

A lightweight Minecraft plugin that allows players to create a personal forcefield, keeping unwanted players at a safe distance. Built for modern servers with legacy support.

## Overview

RestrainingOrder is designed for survival servers (SMPs) to give players a non-intrusive tool against harassment, trolling, or stalking. When activated against a specific user, the plugin utilizes vector math to smoothly push the targeted player away if they enter a 5-block radius, preventing them from approaching.

## Features

- Targeted Protection: Players choose exactly who they want to block.
- Smooth Physics: Uses velocity vectors to push invaders away, avoiding teleportation glitches or safe-block calculation lag.
- Audio Feedback: Plays a sound cue when the forcefield is triggered.
- Bilingual Support: Configuration available in English and Portuguese.
- Broad Compatibility: Runs on any Bukkit/Spigot/Paper server from version 1.13 up to 1.21+.

## Commands

- `/restrain <player>` - Toggles the restraining order against a specific player.
  - Aliases: `/proteger`, `/ro`

## Installation

1. Download the latest `.jar` file from the Releases tab.
2. Place the file inside your server's `plugins` folder.
3. Restart your server.
4. (Optional) Open `plugins/RestrainingOrder/config.yml` to set the language to 'pt' or customize the messages.

## Building from Source

This project uses Maven for dependency management. To compile the plugin yourself, clone the repository and run:


mvn clean package

The compiled .jar will be available in the target/ directory.
