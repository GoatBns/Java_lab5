# Lab 5 - Multithreaded TCP Server

## Project Overview

This project implements and compares two TCP server architectures:

- Multithreaded TCP server: one thread per client.
- Thread pool TCP server: a fixed number of worker threads.

The objective is to study concurrent connections, thread safety,
race conditions, resource management and server performance.

## Technologies

- Java 25
- TCP sockets
- Thread and Runnable
- ExecutorService
- AtomicInteger
- JUnit 5
- JaCoCo
- Git and GitHub

## Project Structure

```text
Java_lab5/
├── src/
│   ├── main/java/fr/ensea/rts/tcp/
│   │   ├── ThreadTest.java
│   │   ├── ThreadTestMain.java
│   │   ├── RunnableTest.java
│   │   ├── client/
│   │   │   ├── TCPClient.java
│   │   │   └── LoadTestClient.java
│   │   └── server/
│   │       ├── TCPServer.java
│   │       ├── MessageHistory.java
│   │       ├── ConnectionThread.java
│   │       ├── MultithreadedTCPServer.java
│   │       ├── ClientHandler.java
│   │       └── ThreadPoolTCPServer.java
│   └── test/
├── dist/
├── lib/
├── docs/images/
├── .gitignore
└── README.md
```

## Main Features

- Simultaneous TCP client connections.
- Unique client identification.
- Welcome messages and echo responses.
- Thread-safe shared counters.
- Race condition detection and correction.
- Fixed thread pool management.
- Graceful thread pool shutdown.
- Automated load testing.
- Thread and memory monitoring.

## Requirements

- JDK 25
- Git
- PowerShell for the commands below.

No Maven installation is required.

## Installation

```powershell
git clone https://github.com/GoatBns/Java_lab5.git
cd Java_lab5
```

## Compilation

```powershell
$files = Get-ChildItem src/main/java -Recurse -Filter *.java
javac -d out/main $files.FullName
```

## Running the Applications

Executable JAR files are available in the `dist` directory.

### Multithreaded TCP Server

```powershell
java -jar dist/MultithreadedTCPServer.jar 8080
```

### Thread Pool TCP Server

```powershell
java -jar dist/ThreadPoolTCPServer.jar 8080 3
```

Arguments:

- `8080`: server port.
- `3`: number of worker threads.

Type `stop` in the thread pool server terminal to stop
accepting new connections and wait for existing clients to finish.

### TCP Client

Open another terminal:

```powershell
java -jar dist/TCPClient.jar localhost 8080
```

Type a message to receive an echo from the server.
Type `quit` to disconnect.

### Load Test Client

```powershell
java -jar dist/LoadTestClient.jar localhost 8080 50 1000
```

Arguments:

- `localhost`: server address.
- `8080`: server port.
- `50`: number of clients.
- `1000`: messages per client.

The expected number of exchanged messages is 50,000.

## Performance Comparison

Both servers were tested with 200 clients sending
1,000 messages each.

| Metric | Multithreaded Server | Thread Pool Server |
|---|---:|---:|
| Clients | 200 | 200 |
| Successful clients | 200 | 200 |
| Failed clients | 0 | 0 |
| Messages exchanged | 200,000 | 200,000 |
| Maximum observed active threads | 201 | 12 |
| Maximum observed heap usage (KB) | 95,191 | 103,311 |
| Execution time (ms) | 51,407 | 51,237 |

The thread pool used approximately 94% fewer threads
while maintaining similar execution time.

The memory measurement represents Java heap usage
and does not include thread stack memory.

## Unit and Integration Testing

The project uses JUnit 5 for automated testing.

- `MessageHistoryTest`: message storage, ordering and encapsulation.
- `ThreadPoolTCPServerTest`: server configuration and invalid pool sizes.
- `ClientConnectionTest`: TCP communication, echo responses,
  client disconnection, socket cleanup and atomic counters.

### Compile the Tests

```powershell
$tests = Get-ChildItem src/test/java -Recurse -Filter *.java
javac -cp "out/main;lib/junit-platform-console-standalone.jar" -d out/test $tests.FullName
```

### Run the Tests

```powershell
java -jar lib/junit-platform-console-standalone.jar execute --class-path "out/main;out/test" --scan-class-path
```

## Code Coverage - JaCoCo

### Generate the Coverage Report

```powershell
New-Item -ItemType Directory -Force target

java "-javaagent:lib/jacocoagent.jar=destfile=target/jacoco.exec,append=false" -jar lib/junit-platform-console-standalone.jar execute --class-path "out/main;out/test" --scan-class-path

java -jar lib/jacococli.jar report target/jacoco.exec --classfiles out/main --sourcefiles src/main/java --html target/coverage

Start-Process target/coverage/index.html
```

### Coverage Results

| Metric | Initial coverage | Final coverage |
|---|---:|---:|
| Overall instruction coverage | 4% | 25% |
| Overall branch coverage | 4% | 20% |
| Server package instruction coverage | 6% | 42% |

The addition of TCP integration tests increased the overall
instruction coverage from 4% to 25%.

![JaCoCo Coverage Report](docs/images/jacoco-coverage.png)

*Figure: JaCoCo coverage report after integration testing.*

The automated tests provide partial code coverage.
Concurrent connections, thread pool management, graceful
shutdown and performance were also tested manually.

## Work Distribution

| Part | Tasks | Contributor |
|---|---|---|
| Part 1 | Steps 1 to 7 | Douae |
| Part 2 | Steps 8 to 15 | Rania |

The Git commit history provides the progressive
implementation of the different lab steps.
## Lab Report

The complete lab report includes the implementation steps,
experimental results, screenshots and performance analysis.

[Download the Lab 5 Report (PDF)](docs/Lab5_Report.pdf)

## Authors

- Rania BENSLIMA
- Douae


ENSEA - 3RTS - Network Programming Lab
