# Sales Analyzer — Naive vs. Multi-Threaded vs. Multi-Process

Operating Systems course project (ENCS class). The same sales-data aggregation
task is implemented three ways to compare execution models:

- `SalesAnalyzerNaive.java` — single-threaded, sequential baseline.
- `SalesAnalyzerMultiThread.java` — splits the workload across multiple threads
  within one process (shared memory, thread synchronization).
- `SalesAnalyzerMultiProcess.java` — splits the workload across multiple OS
  processes (inter-process communication, no shared memory).

Each version reads a set of CSV chunks (`src/data/xaa.csv` … `xat.csv`,
provided by the course, not included here), aggregates order counts, revenue,
and profit, and reports the totals along with wall-clock timing — the point
being to compare throughput and overhead between the three concurrency models.

## Structure

```
src/         Java source for all three implementations
docs/        Full writeup: methodology, benchmarks, and analysis (Report.pdf)
```

## Running

Each file is a self-contained `public class` with a `main` method. Compile and
run whichever variant you want to test, pointing it at your own CSV data under
`src/data/`:

```bash
javac SalesAnalyzerNaive.java && java SalesAnalyzerNaive
javac SalesAnalyzerMultiThread.java && java SalesAnalyzerMultiThread
javac SalesAnalyzerMultiProcess.java && java SalesAnalyzerMultiProcess
```

See `docs/Report.pdf` for the full results and discussion.

---
Author: Ahmad Khdair
