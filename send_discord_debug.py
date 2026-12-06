import json
import os
import urllib.request

webhook = os.environ.get("DISCORD_WEBHOOK_URL", "").strip()
if not webhook:
    raise SystemExit("Missing required GitHub Actions secret: DISCORD_WEBHOOK_URL")

app_name = os.environ.get("APP_NAME", "ArcherX Ide")
version = os.environ.get("VERSION", "Debug build")
repo = os.environ.get("REPO", "")
run_url = os.environ.get("RUN_URL", "")
branch = os.environ.get("BRANCH", "")
author = os.environ.get("COMMIT_AUTHOR", "")
message = os.environ.get("COMMIT_MESSAGE", "").strip() or "No commit message supplied."

payload = {
    "username": "ArcherX Build",
    "embeds": [{
        "title": f"{app_name} · {version}",
        "url": run_url,
        "description": message[:900],
        "color": 0x8064E8,
        "fields": [
            {"name": "Repository", "value": repo or "ArcherX", "inline": True},
            {"name": "Branch", "value": branch or "-", "inline": True},
            {"name": "Triggered by", "value": author or "-", "inline": True},
            {"name": "APK artifacts", "value": f"[Open build run and download artifacts]({run_url})", "inline": False},
        ],
        "footer": {"text": "ArcherX Ide · Automated debug build"},
    }]
}
request = urllib.request.Request(
    webhook,
    data=json.dumps(payload).encode("utf-8"),
    headers={"Content-Type": "application/json", "User-Agent": "ArcherX-Build-Notifier"},
    method="POST",
)
with urllib.request.urlopen(request, timeout=30) as response:
    if response.status not in (200, 204):
        raise SystemExit(f"Discord webhook returned HTTP {response.status}")
print("Discord debug-build notification sent.")
