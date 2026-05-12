# Multi-Threaded Banking System (Java)

A high-performance, thread-safe banking application developed in Core Java. This project demonstrates advanced concurrency concepts, business logic encapsulation, and secure transaction handling.

## Key Features

- **Concurrency Management**: Uses `ReentrantLock` with `tryLock` timeouts to prevent data corruption.
- **Deadlock Prevention**: Implements ordered locking logic to ensure system stability during transfers.
- **Financial Precision**: Utilizes `long` (cents) for balance to eliminate floating-point rounding errors.
- **Bank Policy Enforcement**: Strictly enforces a $1000 minimum balance for all accounts.
- **Interactive Menu**: User-friendly CLI for creating accounts, authenticated login, and transfers.
- **Detailed Audit Trail**: Every transaction is logged with timestamps and participant details.

## Tech Stack

- **Language**: Java 17+
- **Concurrency Utilities**: ExecutorService, CountDownLatch, ReentrantLock, ConcurrentHashMap.
- **Data Handling**: Java Streams, Functional Predicates.

## How to Run

1. Clone the repo.
2. Compile: `javac *.java`
3. Run: `java BankingApp`
