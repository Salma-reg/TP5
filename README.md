# TP5 — Multithreaded TCP Server

Java for Networks — 3RTS (2026-27) · Instructor: Linda Senigagliesi

Turning the single-threaded `TCPServer` of TP3 into a server that handles
several clients at the same time: one thread per client, then the study of a
race condition on shared counters, and finally a more scalable architecture
based on a thread pool.


## Programs
| File | Description |
|------|-------------|
| `ThreadTest` | Threads by extending `Thread`: shows thread order and the states NEW / RUNNABLE / TERMINATED (Step 2) |
| `RunnableTest` | Same with `Runnable` instead of `Thread` (Step 3) |
| `ConnectionThread` | Handles one client in its own thread; shared counters + `printThreadStats` |
| `MultithreadedTCPServer` | Thread-per-client server: one `ConnectionThread` per connection (Steps 4-10, 15) |
| `ClientHandler` | Same work as `ConnectionThread` but as a `Runnable`, for the pool (Step 12) |
| `ThreadPoolTCPServer` | Pool server (`ExecutorService`), graceful shutdown on `stop` (Steps 12-15) |
| `LoadTestClient` | Load test: N clients × M messages, used to show the race condition and to compare the servers |
| `TCPClient` | TCP client from TP3 (used to connect to the servers) |

## Quick start
```
# Thread-per-client server + a client
java MultithreadedTCPServer 8081
java TCPClient localhost 8081

# Load test (N clients, M messages each)
java LoadTestClient localhost 8081 50 1000      # race condition on int counters
                                                # (fixed with AtomicInteger)

# Thread pool server (pool of 3) + graceful shutdown
java ThreadPoolTCPServer 8081 3
# type 'stop' in the server console to shut it down cleanly

# Compare the two architectures with 200 clients
java MultithreadedTCPServer 8081   &&  java LoadTestClient localhost 8081 200 200
java ThreadPoolTCPServer 8081 10   &&  java LoadTestClient localhost 8081 200 200
```

## Notes
- The shared counters use `AtomicInteger`: `totalMessages++` on a plain `int` is
  not atomic, so concurrent threads lose increments (race condition).
- `cleanup()` runs in a `finally` block, so each client's socket is always
  closed, even on an error or an abrupt disconnect.
- Thread per client: one thread per client (simple, but threads and memory grow
  with the number of clients). Thread pool: a fixed number of threads take the
  connections from a queue (scales to many clients).
- The `ServerSocket` backlog is raised to 300 so a burst of 200 connections is
  not refused.
