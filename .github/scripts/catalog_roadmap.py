"""Write the latest catalog build's totals into ROADMAP.md, between the catalog markers.

Usage: python3 catalog_roadmap.py catalog-out/stats.json ROADMAP.md
"""
import json
import sys
import time

TOPS = {
    "acts": "Acts", "positions": "Positions", "bodies": "Bodies", "people": "People", "looks": "Looks",
    "kink": "Kink & fetish", "outfits": "Outfits", "drawn": "Drawn, 3D & AI", "media": "Formats", "creators": "Creators",
}
MILESTONES = [1_000, 10_000, 50_000, 250_000]


def main() -> None:
    stats = json.load(open(sys.argv[1]))
    path = sys.argv[2]
    text = open(path).read()
    start, end = "<!-- catalog:start -->", "<!-- catalog:end -->"
    if start not in text or end not in text:
        print("no catalog markers in ROADMAP.md")
        return
    feeds = stats["feeds"]
    nxt = next((m for m in MILESTONES if feeds < m), None)
    when = time.strftime("%Y-%m-%d %H:%M UTC", time.gmtime(stats["version"]))
    lines = [
        start,
        f"**Latest catalog build ({when}): {feeds:,} working feeds from {stats['sources']} sites** "
        f"(plus {stats.get('unchecked', 0):,} unchecked feeds from sources CI can't reach, which the app checks itself). "
        f"{stats['added']:,} added, {stats['removed']:,} removed, {stats['checked']:,} checked this run ({stats['passed']:,} passed), {stats['minutes']} min. "
        + (f"Next milestone: {nxt:,}." if nxt else "250,000 reached: keep it healthy and growing."),
        "",
        "| Site | Feeds |",
        "|---|---|",
    ]
    lines += [f"| {h} | {n:,} |" for h, n in sorted(stats["perHost"].items(), key=lambda kv: -kv[1])]
    lines += ["", "| Category | Feeds |", "|---|---|"]
    lines += [f"| {name} | {stats['perTopCategory'].get(cid, 0):,} |" for cid, name in TOPS.items()]
    if stats["broken"]:
        lines += ["", "Broken in the latest run: " + "; ".join(stats["broken"])]
    lines.append(end)
    a = text.index(start)
    b = text.index(end) + len(end)
    open(path, "w").write(text[:a] + "\n".join(lines) + text[b:])


if __name__ == "__main__":
    main()
