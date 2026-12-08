# Java Networking

Java networking practical programs covering InetAddress, URL, URLConnection, TCP sockets, and UDP datagrams.

## Files
- InetAddressDemo.java — host name to IP address resolution
- URLDemo.java — URL component parsing
- URLConnectionDemo.java — opening a connection and reading a web response
- TCPServer.java and TCPClient.java — TCP client-server communication
- UDPServer.java and UDPClient.java — UDP datagram communication
- NetworkDemo.java — basic networking package demonstration

## Requirements
- JDK installed; java and javac available on PATH.
- Internet is required for InetAddressDemo (external DNS lookup) and URLConnectionDemo.
- TCP and UDP examples use localhost and do not require Internet access.

## Compile
Open a terminal in this directory and run:
```bash
javac *.java
```

## Run

### InetAddress
```bash
java InetAddressDemo
```

### URL
```bash
java URLDemo
```
This parses a sample URL and does not make a network request.

### URLConnection
```bash
java URLConnectionDemo
```
Requires an active Internet connection.

### TCP client-server
Open two terminals in this directory.

Terminal 1:
```bash
java TCPServer
```

Terminal 2:
```bash
java TCPClient
```

Start the server first. It listens on port 5000.

### UDP client-server
Open two terminals in this directory.

Terminal 1:
```bash
java UDPServer
```

Terminal 2:
```bash
java UDPClient
```

Start the server first. It listens on port 5001.

### NetworkDemo
```bash
java NetworkDemo
```
Expected output: Java Networking Package

## Common errors
- javac is not recognized: install a JDK and configure PATH.
- Connection refused: start the relevant server before its client.
- Unknown host: check Internet and DNS connectivity.
- Class not found: run commands from this directory and check class/file names.
- Port already in use: stop the process using port 5000 (TCP) or 5001 (UDP), or change the port in both corresponding programs.

## Source note
The supplied practical PDF refers to TCP/UDP and URL source programs from class notes but does not contain their complete source listings. The programs here are complete runnable implementations matching the behaviours and output flow described in the PDF. The PDF's recommended next extension is a simple two-way Java chat application.
