# Laboratory work 13 — evidence

Variant 1: `BookService.byId` with Caffeine; asynchronous loan confirmation; overdue-loan report every 30 seconds; 300 ms wait endpoint, Tomcat pool 20, concurrency 200.

## Load measurements

Each measured run used 2,000 requests at concurrency 200. Before each run, the same endpoint received a warm-up of 500 requests at concurrency 50. Every row reports the run's own p50 and p99 latency, not an average. The platform and virtual-thread runs used `/api/slow` on the Spring MVC application; WebFlux runs used the separate Reactor Netty app on port 8081.

| Configuration | Concurrency | req/s | p50, ms | p99, ms | Errors |
|---|---:|---:|---:|---:|---:|
| MVC, platform threads (pool of 20) | 200 | 61.10 | 3273.88 | 3702.10 | 0 |
| MVC, virtual threads | 200 | 591.70 | 312.44 | 461.14 | 0 |
| WebFlux, `Mono.delay` | 200 | 614.90 | 305.04 | 485.35 | 0 |
| WebFlux, `Thread.sleep` on event loop | 200 | 25.47 | 7582.83 | 14677.94 | 0 |
| WebFlux, sleep on `boundedElastic` | 200 | 231.31 | 621.95 | 1875.39 | 0 |

## Little’s law

1. The platform-thread ceiling is 20 threads / 0.300 seconds = 66.7 requests per second.
2. MVC measured 61.10 requests per second, about 92% of that ceiling; p50 latency reached 3.27 seconds because requests queued behind the small pool at concurrency 200.
3. Virtual threads raised throughput to 591.70 requests per second because sleeping requests no longer occupy one of the 20 platform workers; the remaining limit is the machine and server overhead.
4. `Mono.delay` reached 614.90 requests per second, while blocking the event loop collapsed throughput to 25.47 because each event-loop thread was held during `Thread.sleep`.
5. `boundedElastic` recovered throughput to 231.31 requests per second, but its bounded worker pool and scheduling overhead still limit it below the non-blocking timer and virtual-thread runs.

## Reproduction and notes

The repeatable runner is `docs/lab13-benchmark.ps1`; it uses .NET `HttpClient` and is reused for every row. The lab handout suggests `oha`, `hey`, or Apache Bench; automatic review rejected downloading and executing the upstream `oha` binary, so this local runner was used instead. The measured runs reported zero HTTP errors. For the oral defense, a suitable catalogue choice is Spring MVC with virtual threads and Caffeine: the existing catalogue uses blocking JPA, so MVC fits its data access while Caffeine avoids repeated reads; converting the JPA flows to WebFlux would require a reactive data layer, and WebFlux would add little value for this blocking catalogue workload.
