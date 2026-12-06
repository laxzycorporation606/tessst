import json
import os
import urllib.request

webhook = os.environ.get("DISCORD_WEBHOOK_URL", "").strip()
if not webhook:
    raise SystemExit("Missing GitLab CI/CD variable: DISCORD_WEBHOOK_URL")

project = os.environ.get("CI_PROJECT_PATH", "ArcherX")
pipeline = os.environ.get("CI_PIPELINE_URL", "")
commit = os.environ.get("CI_COMMIT_SHORT_SHA", "-")
ref = os.environ.get("CI_COMMIT_REF_NAME", "-")
payload = {
    "username": "ArcherX Releases",
    "embeds": [{
        "title": "ArcherX Ide · GitLab pipeline completed",
        "url": pipeline,
        "description": "Android 26+ and Android 33+ release jobs completed. APK artifacts are available from the build jobs in this pipeline.",
        "color": 0x8064E8,
        "fields": [
            {"name": "Project", "value": project, "inline": True},
            {"name": "Branch", "value": ref, "inline": True},
            {"name": "Commit", "value": f"`{commit}`", "inline": True},
            {"name": "Pipeline and APK artifacts", "value": f"[Open GitLab pipeline]({pipeline})", "inline": False},
        ],
        "footer": {"text": "ArcherX Ide · GitLab CI"},
    }]
}
request = urllib.request.Request(
    webhook,
    data=json.dumps(payload).encode("utf-8"),
    headers={"Content-Type": "application/json", "User-Agent": "ArcherX-GitLab-Notifier"},
    method="POST",
)
with urllib.request.urlopen(request, timeout=30) as response:
    if response.status not in (200, 204):
        raise SystemExit(f"Discord webhook returned HTTP {response.status}")
print("Discord GitLab pipeline notification sent.")
