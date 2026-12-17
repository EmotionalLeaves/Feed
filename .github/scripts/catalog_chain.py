"""Add this build's delta to the chain of small updates the app applies one after another.

Usage: python3 catalog_chain.py catalog-out/stats.json deltas-v2.json catalog-out
Reads the previous manifest (if any), copies delta-v2.json.gz to delta-v2-<from>.json.gz, appends
the link, keeps the newest KEEP links and writes the manifest plus a list of asset names to delete.
"""
import json
import os
import shutil
import sys

KEEP = 96  # four days of hourly builds


def main() -> None:
    stats = json.load(open(sys.argv[1]))
    manifest_path, out = sys.argv[2], sys.argv[3]
    manifest = json.load(open(manifest_path)) if os.path.exists(manifest_path) else {"latest": 0, "links": []}
    frm, to = stats.get("fromVersion", 0), stats["version"]
    links = [l for l in manifest.get("links", []) if l["to"] <= frm or frm == 0]
    if frm > 0:
        name = f"delta-v2-{frm}.json.gz"
        shutil.copy(os.path.join(out, "delta-v2.json.gz"), os.path.join(out, name))
        links.append({"from": frm, "to": to, "file": name, "bytes": os.path.getsize(os.path.join(out, name))})
    keep = links[-KEEP:]
    dropped = [l["file"] for l in links[:-KEEP]] if len(links) > KEEP else []
    # The full download's size, so the app can tell when a long chain costs more than starting over.
    full = os.path.join(out, "catalog-v3.db.xz")
    doc = {"latest": to, "links": keep}
    if os.path.exists(full):
        doc["full"] = os.path.getsize(full)
    json.dump(doc, open(os.path.join(out, "deltas-v2.json"), "w"))
    open(os.path.join(out, "drop.txt"), "w").write("\n".join(dropped))
    print(f"chain: {len(keep)} links, latest {to}, dropping {len(dropped)}")


if __name__ == "__main__":
    main()
