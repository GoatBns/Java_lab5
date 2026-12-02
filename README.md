# Lab 5 - Multithreaded TCP Server

## Overview

This project implements and compares two TCP server architectures:

- **Multithreaded TCP server**: one thread per client (`part1-multithreading` branch).
- **Thread pool TCP server**: a fixed number of worker threads (`part2-thread-pool` branch).

The `main` branch contains the merged final version of both parts.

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

## Lab Report

The complete lab report, including implementation steps, experimental results, screenshots and performance analysis, is available here:

[Download the Lab 5 Report (PDF)](docs/Lab5_Report.pdf)

## Authors

- Rania BENSLIMA
- Douae

ENSEA - 3RTS - Network Programming Lab
