# ArcherX Ide 1.0.1 Beta — Rebrand and CI audit

## Product identity

- Display name: ArcherX Ide
- Version: 1.0.1 Beta
- Android application ID: `com.archerx.ide`
- Android Gradle namespace: `com.archerx.ide`
- Main product theme: Violet
- Developer: ArchX
- UI Designer: CazielX
- Support: KayserX

The application's own source namespaces were migrated to `com.archerx.ide` and subpackages:
- former `pro.sketchware` application package → `com.archerx.ide`
- former `org.sketchware.daygreen` feature package → `com.archerx.ide.core`
- former `extensions.fora2323.daygreen` package → `com.archerx.ide.imports`
- former `extensions.anbui.daydream` package → `com.archerx.ide.features`

The inherited editor/runtime packages `com.besome.sketch` and `a.a.a` are deliberately retained. They contain the underlying visual editor and generator implementation; renaming those core namespaces without a full compatibility and build test risks breaking editor, project import, and APK generation. Internal class names such as `SketchwareUtil` also remain where they are part of that inherited engine.

## Telegram removal audit

The previous source contained active Telegram automation in both CI systems:
- GitHub debug workflow used Pyrogram, a userbot session, live build logs, and a Telegram APK sender.
- GitLab CI called the Telegram Bot API for build status and release messages.
- Old scripts included `send_telegram.py`, `send_telegram_debug.py`, and `live_log.py`.

Those paths have been removed:
- `send_telegram.py` — deleted
- `send_telegram_debug.py` — deleted
- `live_log.py` — deleted
- Telegram logo resource — deleted
- Telegram-specific strings and channel settings — removed
- Pyrogram/TGCrypto installs and Telegram secrets — removed from CI

A source-text audit of workflows, scripts, resources, and documentation returned **zero Telegram transport references**.

## Discord delivery

All automated build/release notifications now use a Discord webhook:
- GitHub debug: uploads Android 26+ and Android 33+ APKs as workflow artifacts, then posts a Discord embed linking to the Actions run.
- GitHub release: attaches both APKs to a GitHub Release, then posts the release notes and direct APK links to Discord.
- GitLab: keeps the APKs as GitLab job artifacts and posts the pipeline link to Discord.

Required secret/variable:
- GitHub Actions repository secret: `DISCORD_WEBHOOK_URL`
- GitLab CI/CD variable: `DISCORD_WEBHOOK_URL`

The webhook URL is not stored in source. Debug and GitLab messages link to the run/pipeline page because large APK files should be downloaded from the artifact storage rather than relying on Discord's attachment-size limits. GitHub release notifications include direct GitHub Release APK links.

## UI and asset changes

- Replaced launcher, adaptive foreground, monochrome, splash, project placeholder, toolbar wordmark, and documentation brand assets with a flat geometric ArcherX mark.
- Replaced DayGreen palette marks and Sketchware-branded editor icon artwork while preserving selected legacy resource IDs where they are still referenced by compatibility mappings.
- Updated the Violet color palette and ArcherX typography/style identifiers.
- Refined the main search toolbar proportions, project list row spacing/ripple, workspace title visibility, drawer header/team presentation, and About screen.
- Added a clear source-foundation attribution in About/NOTICE instead of presenting the inherited engine as newly authored.

## Build verification status

XML resources were parsed successfully and the three Discord Python notifier scripts passed Python syntax compilation. The CI workflows and release metadata were statically reviewed.

A local Android build could not be completed in this environment because the Gradle wrapper distribution (`gradle-9.6.1`) could not be downloaded: `services.gradle.org` was unreachable. Therefore no APK build or device-level UI test is claimed by this audit.
