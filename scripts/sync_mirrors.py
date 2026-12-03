#!/usr/bin/env python3
"""On-demand sync script to update mirrored .cs3 plugins from upstream repos."""
import json
import pathlib
import subprocess
import urllib.request

REPOS = [
    "https://raw.githubusercontent.com/phisher98/cloudstream-extensions-phisher/refs/heads/builds/plugins.json",
    "https://raw.githubusercontent.com/kotlinsyd/plaviohd/refs/heads/builds/plugins.json",
    "https://raw.githubusercontent.com/KSHITIJ8473/raghav/refs/heads/builds/plugins.json",
]
WANTED_TYPES = {"Movie", "TvSeries", "Anime", "AnimeMovie", "OVA"}
EXCLUDE_NAMES = {"GoldenAudiobooks", "Comix", "Jellyfin", "PublicSportsIPTV", "QuickIPTV", "OneTouchTV", "YTS", "TorraStream", "TorrentsV1"}
OWN_PLUGINS = {"AnimeGGProvider"}


def main() -> None:
    builds_dir = pathlib.Path("/tmp/cs-builds-sync")
    if builds_dir.exists():
        subprocess.run(["git", "worktree", "remove", "--force", str(builds_dir)], check=False)
    subprocess.run(["git", "worktree", "add", str(builds_dir), "builds"], check=True)

    try:
        plugins_path = builds_dir / "plugins.json"
        current = {p["internalName"]: p for p in json.loads(plugins_path.read_text(encoding="utf-8"))}
        updated = 0

        for repo_url in REPOS:
            try:
                data = json.loads(
                    urllib.request.urlopen(urllib.request.Request(repo_url, headers={"User-Agent": "Mozilla/5.0"}), timeout=15)
                    .read()
                    .decode("utf-8")
                )
            except Exception as exc:
                print(f"Skip {repo_url}: {exc}")
                continue

            for p in data:
                if p.get("language") != "en" or p.get("status") != 1:
                    continue
                name = p.get("name", "")
                iname = p.get("internalName", name)
                if iname in OWN_PLUGINS or name in EXCLUDE_NAMES or not (set(p.get("tvTypes", [])) & WANTED_TYPES):
                    continue

                existing = current.get(iname)
                if not existing:
                    continue
                if existing.get("fileHash") == p.get("fileHash") and existing.get("version") == p.get("version"):
                    continue

                filename = p["url"].split("/")[-1]
                try:
                    cs3_bytes = urllib.request.urlopen(
                        urllib.request.Request(p["url"], headers={"User-Agent": "Mozilla/5.0"}), timeout=20
                    ).read()
                    (builds_dir / filename).write_bytes(cs3_bytes)
                    p["url"] = f"https://raw.githubusercontent.com/AmersonOruga/mycloudstream-extension/builds/{filename}"
                    p["repositoryUrl"] = "https://github.com/AmersonOruga/mycloudstream-extension"
                    current[iname] = p
                    updated += 1
                    print(f"Updated/Added: {filename}")
                except Exception as exc:
                    print(f"Failed {filename}: {exc}")

        if updated:
            plugins_path.write_text(json.dumps(list(current.values()), indent=4), encoding="utf-8")
            subprocess.run(["git", "-C", str(builds_dir), "add", "-A"], check=True)
            subprocess.run(["git", "-C", str(builds_dir), "commit", "-m", f"chore: sync {updated} upstream plugins"], check=True)
            subprocess.run(["git", "-C", str(builds_dir), "push", "origin", "builds"], check=True)
            print(f"Pushed {updated} updates to builds.")
        else:
            print("All mirrored plugins are already up to date.")
    finally:
        subprocess.run(["git", "worktree", "remove", "--force", str(builds_dir)], check=False)


if __name__ == "__main__":
    main()
