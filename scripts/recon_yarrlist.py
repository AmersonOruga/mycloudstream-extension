#!/usr/bin/env python3
"""Recon and filter YarrList movie/TV and anime sites for CloudStream 3."""
import concurrent.futures
import html
import json
import re
import urllib.request
from pathlib import Path

HEADERS = {
    "User-Agent": (
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
        "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
    )
}

NON_ENGLISH_MARKERS = [
    "kostenlos", "gratis ansehen", "deutsch", "español", "français",
    "italiano", "português", "türkçe", "polski", "русский",
]


def fetch_yarrlist(page_url: str) -> list[tuple[str, str]]:
    req = urllib.request.Request(page_url, headers=HEADERS)
    data = urllib.request.urlopen(req, timeout=15).read().decode("utf-8", "ignore")
    buttons = re.findall(
        r'<a[^>]*class=["\'][^"\']*play-button[^"\']*["\'][^>]*href=["\']([^"\']+)["\'][^>]*>(.*?)</a>',
        data,
        re.S,
    )
    if not buttons:
        buttons = re.findall(
            r'<a[^>]*href=["\']([^"\']+)["\'][^>]*class=["\'][^"\']*play-button[^"\']*["\'][^>]*>(.*?)</a>',
            data,
            re.S,
        )
    results = []
    for href, inner in buttons:
        name = re.sub(r"<[^>]+>", " ", inner)
        name = html.unescape(re.sub(r"\s+", " ", name)).strip()
        results.append((name, href))
    return results


def probe_site(category: str, item: tuple[str, str]) -> dict:
    name, url = item
    entry = {
        "name": name,
        "url": url,
        "category": category,
        "status": None,
        "pass": False,
        "reason": "",
        "title": "",
        "is_spa": False,
        "has_dub_mention": False,
    }
    try:
        req = urllib.request.Request(url, headers=HEADERS)
        resp = urllib.request.urlopen(req, timeout=8)
        entry["status"] = resp.status
        entry["final_url"] = resp.geturl()
        body = resp.read(60000).decode("utf-8", "ignore")
        title_m = re.search(r"<title>(.*?)</title>", body, re.I | re.S)
        title = html.unescape(title_m.group(1)).strip() if title_m else ""
        entry["title"] = title[:100]

        lower = body.lower()
        if any(
            m in lower
            for m in [
                "just a moment",
                "cf-browser-verification",
                "attention required",
                "verifying your browser",
            ]
        ):
            entry["reason"] = "cloudflare_or_bot_gate"
            return entry

        if any(m in lower for m in NON_ENGLISH_MARKERS):
            entry["reason"] = "non_english"
            return entry

        # Check if pure empty SPA shell
        text_only = re.sub(r"<script.*?</script>|<style.*?</style>|<[^>]+>", " ", body, flags=re.S)
        text_len = len(re.sub(r"\s+", " ", text_only).strip())
        entry["is_spa"] = text_len < 250 and ('id="root"' in lower or 'id="app"' in lower)
        entry["has_dub_mention"] = "dub" in lower

        if category == "anime" and not entry["has_dub_mention"]:
            entry["reason"] = "no_dub_mention_on_home"
            return entry

        entry["pass"] = True
        entry["reason"] = "ok_spa" if entry["is_spa"] else "ok_html"
        return entry
    except Exception as exc:
        entry["reason"] = f"error: {str(exc)[:80]}"
        return entry


def main() -> None:
    movies = fetch_yarrlist("https://yarrlist.net/movies-and-tv-shows")
    anime = fetch_yarrlist("https://yarrlist.net/anime-list")

    with concurrent.futures.ThreadPoolExecutor(max_workers=12) as ex:
        movie_results = list(ex.map(lambda x: probe_site("movies_tv", x), movies))
        anime_results = list(ex.map(lambda x: probe_site("anime", x), anime))

    out = {
        "movies_tv": [r for r in movie_results if r["pass"]],
        "anime_dub": [r for r in anime_results if r["pass"]],
        "rejected": [r for r in movie_results + anime_results if not r["pass"]],
    }
    out_path = Path("docs/superpowers/specs/yarrlist-filtered.json")
    out_path.write_text(json.dumps(out, indent=2), encoding="utf-8")
    print(f"Movies/TV passed: {len(out['movies_tv'])}/{len(movie_results)}")
    print(f"Anime Dub passed: {len(out['anime_dub'])}/{len(anime_results)}")
    print(f"Rejected: {len(out['rejected'])}")


if __name__ == "__main__":
    main()
