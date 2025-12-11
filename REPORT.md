# Data Processing System Report

## 1. Overview
The goal of this assignment was to design and implement a Data Processing System that simulates multiple worker threads processing data in parallel. The system utilizes a shared queue where producer threads add tasks and consumer (worker) threads retrieve and process them. This report details the implementation in two programming languages: Java and Go, highlighting the differences in concurrency models and error handling mechanisms.

## 2. Concurrency Techniques

### Java Implementation
In Java, the system uses the `SharedQueue` class to manage tasks. Concurrency is handled using the `java.util.concurrent.locks` package.
- **Locking Mechanism**: A `ReentrantLock` is used to ensure mutual exclusion when accessing the shared queue. This prevents race conditions where multiple threads might try to add or remove items simultaneously.
- **Condition Variables**: Two `Condition` objects, `notFull` and `notEmpty`, are used to coordinate threads.
    - Producers wait on `notFull` if the queue is at capacity.
    - Consumers wait on `notEmpty` if the queue is empty.
- **Thread Management**: An `ExecutorService` (specifically a fixed thread pool) is used to manage worker threads efficiently, abstracting away the manual creation and starting of `Thread` objects.

### Go Implementation
Go's concurrency model differs significantly, relying on Goroutines and Channels (CSP model).
- **Goroutines**: Workers are launched as lightweight threads called goroutines using the `go` keyword. They are far cheaper to create than OS threads.
- **Channels**: A buffered channel `jobs` serves as the shared queue. Channels in Go are inherently thread-safe, removing the need for explicit locks (mutexes) for queue operations.
    - Producers send tasks to the `jobs` channel.
    - Workers range over the `jobs` channel to receive tasks.
- **Synchronization**: A `sync.WaitGroup` is used to wait for all worker goroutines to complete processing before the main program exits.

### Comparison
- **Java** follows a "communicating by sharing memory" approach where access to shared data (the queue) is synchronized using locks.
- **Go** follows a "sharing memory by communicating" approach where data is passed between goroutines via channels, implicitly handling synchronization.

## 3. Exception and Error Handling

### Java
Java uses a traditional try-catch-finally block structure.
- **InterruptedException**: Handled specifically to manage thread interruptions gracefully, often restoring the interrupt status.
- **Resource Management**: Critical sections are wrapped in `try-finally` blocks to ensure locks are always unlocked, preventing deadlocks even if exceptions occur.

### Go
Go handles errors as values returned from functions.
- **Explicit Error Checks**: After every operation that might fail (though less common in basic memory operations), errors are checked immediately.
- **Defer**: The `defer` keyword is used to ensure cleanup actions (like calling `wg.Done()`) are performed when a function exits, similar to Java's `finally`.

## 4. GitHub Repository
[Link to your GitHub Repository](https://github.com/your-username/dataprocessing-assign6)

## 5. Sample Output
*(Please append screenshots of your local execution here. Due to environment constraints, I could not generate runtime screenshots.)*
