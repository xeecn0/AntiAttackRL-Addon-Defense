**最新版本：** [在此处下载最新版本 JAR](https://github.com/xeecn0/AntiAttackRL-Addon-Defense/releases/download/phase1-latest/AntiAttackRL-Addon-Defense-1.0.0-phase1.jar) · [查看 Release 页面](https://github.com/xeecn0/AntiAttackRL-Addon-Defense/releases/tag/phase1-latest)

# AntiAttackRL Addon Defense

A modular extension project for **AntiAttackRL**. This repository hosts additional defensive modules that integrate with the AntiAttackRL runtime rather than bundling or replacing the core plugin.

**Runtime dependencies:** AntiAttackRL (hard dependency) and ProtocolLib (required by the current packet module).

## Phase 1

The first integration stage introduces the Container Packet Guard as an AATRL `RootModule` extension.

- Uses AATRL's module lifecycle.
- Declares hard dependencies on AntiAttackRL and ProtocolLib.
- Cancels suspicious container packet activity and records diagnostic logs.
- Does not execute ban commands or kick players.
- Keeps the project structure open for later modules and development stages.

## Build

GitHub Actions builds on pushes to `main`, pull requests, and manual runs. It targets Java 8 and publishes a runtime JAR and a `-sources.jar`. Every successful push to `main` also updates the rolling **Phase 1 Build** prerelease and attaches both JARs there. Workflow artifacts are retained separately on the Actions run.

## Installation

1. Install a compatible AntiAttackRL build.
2. Install ProtocolLib.
3. Put the addon JAR in the server's `plugins` directory.
4. Restart the server and verify the `CPGModule.enable` setting in AATRL's configuration.

The current source targets the Bukkit/Spigot 1.12.2 API line. Runtime compatibility must be tested against the exact AntiAttackRL build and server software.

## Community

AntiAttackRL discussion group: **580659670**

## Project status

Phase 1 integration and build scaffolding. Later stages may add modules, configuration, compatibility improvements, and tests. The project is not restricted to the current packet-defense module.
