# Multi-User TCP Client-Server Chat Application

A console-based Java chat application using TCP sockets and multithreading. Multiple clients can connect to one server, exchange messages in real time, and see join/leave notifications.

## Features
- Multiple simultaneous TCP client connections.
- One dedicated `ClientHandler` thread per connected client.
- Server broadcasts each message to all other connected clients.
- Username prompt and join/leave notifications.
- `/quit` command for graceful client exit.
- Core Java only; no external dependencies.

## Project structure
```text
MultiUserTCPChat/
├── ChatServer.java
├── ClientHandler.java
├── ChatClient.java
└── README.md
```

## Requirements
- JDK 8 or later
- Terminal / VS Code terminal
- Port `5000` available on the server computer

Check Java:
```bash
java -version
javac -version
```

## Compile
Run from this folder:
```bash
javac ChatServer.java ClientHandler.java ChatClient.java
```

## Run
**Terminal 1 — server**
```bash
java ChatServer
```

**Terminal 2 — first client**
```bash
java ChatClient
```
Enter a username when prompted.

**Terminal 3 — second client**
```bash
java ChatClient
```

Run `java ChatClient` in more terminals to connect additional users. Keep the server running. Type a message and press Enter to send it. Type `/quit` to leave. Each message is delivered to all other connected clients.

## Connect computers on the same network
1. Run `ChatServer` on the host computer.
2. Find the host's private IPv4 address (for example, `ipconfig` on Windows or `ip addr` on Linux).
3. In `ChatClient.java`, replace `localhost` in `SERVER_HOST` with that IPv4 address.
4. Allow inbound TCP port `5000` through the host firewall and ensure network devices can communicate.
5. Compile and run the client on each other computer.

Do not expose this educational server directly to the public internet without authentication, TLS encryption, input validation and appropriate network protections.

## How it works
1. `ChatServer` opens a `ServerSocket` on port 5000 and waits for connections using `accept()`.
2. Each accepted socket gets a new `ClientHandler` thread.
3. The handler reads the client's username and incoming messages.
4. `ChatServer.broadcast()` forwards messages to all connected clients except the sender.
5. `ChatClient` uses a background receiver thread while the main thread reads keyboard input and sends messages.

## Concepts demonstrated
| Concept | Purpose |
|---|---|
| `ServerSocket` | Listens for TCP connections |
| `Socket` | Represents a client-server connection |
| TCP | Reliable, connection-oriented communication |
| `Thread` | Handles clients concurrently |
| `BufferedReader` | Reads incoming text |
| `PrintWriter` | Sends text |
| Broadcasting | Forwards messages to connected clients |

## Common errors
| Error | Solution |
|---|---|
| Connection refused | Start the server first; check host and port |
| Address already in use | Stop the previous server or change port in both classes |
| Class not found | Compile from this folder and use the exact class name |
| javac not recognized | Install a JDK and configure PATH |
| Other computers cannot connect | Check server IP, network connectivity and firewall for TCP 5000 |

## Learning outcome
Demonstrates practical Java network programming, TCP socket communication, multithreaded client handling, and client-server architecture.
