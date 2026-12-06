import json
import os
import sys
import urllib.request
from pathlib import Path

webhook = os.environ.get("DISCORD_WEBHOOK_URL", "").strip()
if not webhook:
    raise SystemExit("Missing GitHub Actions secret: DISCORD_WEBHOOK_URL")

version = os.environ["VERSION"]
tag = os.environ.get("TAG", version.replace(" ", "-").lower())
app_name = os.environ.get("APP_NAME", "ArcherX Ide")
package = os.environ.get("PACKAGE", "com.archerx.ide")
repo = os.environ["REPO"]
notes_file = Path(os.environ.get("NOTES_FILE", "notes.md"))
notes = notes_file.read_text(encoding="utf-8").strip() if notes_file.exists() else "Maintenance and improvements."
release_url = f"https://github.com/{repo}/releases/tag/{tag}"

apk26 = f"https://github.com/{repo}/releases/download/{tag}/app-release-android26.apk"
apk33 = f"https://github.com/{repo}/releases/download/{tag}/app-release-android33.apk"

description = notes[:2500] if notes else "New Android release is ready."
payload = {
    "username": "ArcherX Releases",
    "embeds": [{
        "title": f"{app_name} {version}",
        "url": release_url,
        "description": description,
        "color": 0x8064E8,
        "fields": [
            {"name": "Package", "value": f"`{package}`", "inline": True},
            {"name": "Version", "value": f"`{version}`", "inline": True},
            {"name": "Android SDK 26+", "value": f"[Download APK]({apk26})", "inline": True},
            {"name": "Android SDK 33+", "value": f"[Download APK]({apk33})", "inline": True},
        ],
        "footer": {"text": "ArcherX Ide • Official release"},
    }]
}
request = urllib.request.Request(
    webhook,
    data=json.dumps(payload).encode("utf-8"),
    headers={"Content-Type": "application/json", "User-Agent": "ArcherX-Release-Bot"},
    method="POST",
)
try:
    with urllib.request.urlopen(request, timeout=30) as response:
        if response.status not in (200, 204):
            raise SystemExit(f"Discord webhook returned HTTP {response.status}")
except Exception as exc:
    raise SystemExit(f"Discord notification failed: {type(exc).__name__}: {exc}")
print(f"Discord release notification sent for {app_name} {version}.")
