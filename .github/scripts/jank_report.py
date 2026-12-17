"""Summarise a Perfetto trace of feed swipes: where the app's main and render threads spend time.

Usage: python3 jank_report.py swipe.pftrace dev.pfeed.debug >> $GITHUB_STEP_SUMMARY
Prints markdown. Never fails the build: a missing or unreadable trace prints one line.
"""
import sys


def main() -> None:
    path, pkg = sys.argv[1], sys.argv[2]
    try:
        from perfetto.trace_processor import TraceProcessor
        tp = TraceProcessor(trace=path)
    except Exception as e:  # noqa: BLE001 - report, don't fail CI
        print(f"- Scroll trace: not readable ({type(e).__name__}: {str(e)[:120]})")
        return

    def q(sql):
        return list(tp.query(sql))

    procs = q(f"select upid, pid from process where name = '{pkg}' or name like '{pkg}:%' order by pid limit 1")
    if not procs:
        print("- Scroll trace: the app's process isn't in the trace")
        return
    upid, pid = procs[0].upid, procs[0].pid
    threads = {r.utid: r.name for r in q(f"select utid, tid, name from thread where upid = {upid}")}
    main = [u for u, n in threads.items() if q(f"select tid from thread where utid = {u}")[0].tid == pid]
    render = [u for u, n in threads.items() if n == "RenderThread"]

    frames = q(f"""
        select s.dur from slice s join thread_track tt on s.track_id = tt.id
        where tt.utid in ({','.join(map(str, main)) or -1}) and s.name like 'Choreographer#doFrame%'""")
    durs = sorted(f.dur / 1e6 for f in frames)
    # The app's own work in a frame: the frame minus the time the main thread sat waiting for the
    # RenderThread (postAndWait). On the emulator that wait is GPU emulation, not anything the app does.
    work = q(f"""
        select f.dur - coalesce((select sum(d.dur) from descendant_slice(f.id) d where d.name = 'postAndWait'), 0) as w
        from slice f join thread_track tt on f.track_id = tt.id
        where tt.utid in ({','.join(map(str, main)) or -1}) and f.name like 'Choreographer#doFrame%' and f.depth = 0""")
    work = sorted(r.w / 1e6 for r in work)
    print("### Where scrolling time goes (traced swipes)")
    print()

    def line(label, xs):
        n = len(xs)
        print(f"- {label}: {n} frames, median {xs[n // 2]:.1f} ms, 90th {xs[min(n - 1, n * 9 // 10)]:.1f} ms, "
              f"worst {xs[-1]:.1f} ms, over 16.7 ms: {sum(d > 16.7 for d in xs)}")

    if durs:
        line("Main-thread frames, as drawn", durs)
    if work:
        line("App's own work per frame (without waiting on the GPU)", work)

    def table(title, utids):
        if not utids:
            return
        rows = q(f"""
            select s.name as name, count(*) as n, sum(s.dur) / 1e6 as total, max(s.dur) / 1e6 as worst
            from slice s join thread_track tt on s.track_id = tt.id
            where tt.utid in ({','.join(map(str, utids))}) and s.depth > 0 and s.dur > 0
            group by s.name order by total desc limit 18""")
        print()
        print(f"**{title}** (slices inside frames and tasks, by total time)")
        print()
        print("| Slice | Count | Total ms | Worst ms |")
        print("|---|---|---|---|")
        for r in rows:
            name = (r.name or "?").replace("|", "/")[:70]
            print(f"| {name} | {r.n} | {r.total:.1f} | {r.worst:.1f} |")

    table("Main thread", main)
    named = q(f"""select s.name as name, count(*) as n, sum(s.dur) / 1e6 as total, max(s.dur) / 1e6 as worst
        from slice s join thread_track tt on s.track_id = tt.id join thread t using (utid)
        where t.upid = {upid} and s.name like 'pf:%' group by s.name order by total desc""")
    if named:
        print()
        print("**The app's own named sections**")
        print()
        for r in named:
            print(f"- {r.name}: {r.n}×, {r.total:.1f} ms in total, worst {r.worst:.1f} ms")
    table("RenderThread", render)
    gc = q(f"""select count(*) as n, coalesce(sum(s.dur), 0) / 1e6 as total from slice s join thread_track tt on s.track_id = tt.id
               join thread t using (utid) where t.upid = {upid} and s.name like '%GC%'""")
    if gc and gc[0].n:
        print()
        print(f"- Garbage collection slices: {gc[0].n}, {gc[0].total:.1f} ms in total")
    tp.close()


if __name__ == "__main__":
    main()
