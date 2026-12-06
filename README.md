<p align="center">
  <img src="assets/ArcherX-Brand.png" width="112" alt="ArcherX Ide mark">
</p>

<h1 align="center">ArcherX Ide</h1>
<p align="center"><b>Android visual development workspace</b></p>
<p align="center">Version 1.0.1 Beta · Violet</p>

ArcherX Ide is an Android-first development environment with a distinct product identity, a visual project workflow, source editing, build tooling, and an integrated AI assistant.

## Team

- Developer: ArchX
- UI Designer: CazielX
- Support: KayserX

## Build

The project uses Gradle and requires JDK 17.

```bash
chmod +x gradlew
./gradlew assembleDebug
./gradlew assembleRelease
```

Release builds are configured for Android 26+ and Android 33+.

## Discord release notifications

Both GitHub Actions and GitLab CI send build/release notifications through a Discord webhook. Configure the same webhook URL as a secret/CI variable named `DISCORD_WEBHOOK_URL`.

- GitHub: Repository → Settings → Secrets and variables → Actions → New repository secret.
- GitLab: Project → Settings → CI/CD → Variables → `DISCORD_WEBHOOK_URL` (masked and protected where appropriate). The GitLab notification job is skipped when this variable is absent.

The webhook URL must never be committed to the repository. GitHub release notifications include direct APK links. Debug builds link to the GitHub Actions run where the APK artifacts can be downloaded. GitLab notifications link to the pipeline containing the APK artifacts.

## Open-source foundation and notices

ArcherX Ide is a distinct product identity built on an existing open-source Android visual development project. The upstream implementation and its license notices remain relevant to the portions derived from that project. Review `LICENSE` and the original project history before redistributing.

Original source foundation: https://github.com/fora2323/Sketchware-DayGreen

## Important

- Back up existing projects before installing or updating.
- A successful CI workflow does not replace device testing.
- AI features require a supported provider, valid credentials, network access, and available quota.
