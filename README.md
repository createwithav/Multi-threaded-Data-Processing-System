# Data Processing System

This project implements a multi-threaded data processing system in both Java and Go.

## Prerequisites

- **Java**: JDK 8 or higher
- **Go**: Go 1.20 or higher

## structure

- `java/`: Contains the Java implementation.
- `go/`: Contains the Go implementation.

## How to Run

### Java

1. Navigate to the Java source directory:
   ```bash
   cd java/src
   ```
2. Compile the Java files:
   ```bash
   javac com/example/dataprocessing/*.java
   ```
3. Run the application:
   ```bash
   java com.example.dataprocessing.Main
   ```

### Go

1. Navigate to the Go directory:
   ```bash
   cd go
   ```
2. Run the application:
   ```bash
   go run main.go
   ```

## Features

- **Shared Queue**: Thread-safe task queue.
- **Worker Threads**: Simulate processing with random delays.
- **Graceful Shutdown**: Ensures all tasks are processed before exiting.
- **Logging**: Console output for task events and errors.
