# LAN-Based Chat App 💬

A **Java-based LAN Messaging System** built as a college project covering key Java syllabus topics.

## 📚 Syllabus Coverage

| Unit | Topic | Where Used |
|------|-------|-----------|
| Unit 2 | AWT/Swing GUI | `LoginFrame.java`, `ChatClient.java` |
| Unit 3 | Event Handling (Action, Key, Window Listener) | `LoginFrame.java`, `ChatClient.java` |
| Unit 4 | Networking (Socket, ServerSocket, InetAddress) | `ChatServer.java`, `ChatClient.java` |
| Unit 4 | JDBC (PreparedStatement, ResultSet, DriverManager) | `DBHelper.java` |
| Unit 5 | Collections & Generics (ArrayList, HashMap, LinkedList) | `ChatServer.java`, `MessageQueue.java` |

## 🗂️ Project Structure

```
📁 LAN BASED MESSAGING
 ├── ChatServer.java       → Server (port 5000), manages all clients
 ├── ChatClient.java       → Client GUI with chat window
 ├── LoginFrame.java       → Login & Register screen
 ├── DBHelper.java         → JDBC database operations
 ├── MessageQueue.java     → Generic Queue using LinkedList<T>
 ├── database_setup.sql    → MySQL setup script
 ├── run_project.bat       → One-click: compiles + starts server + client
 └── run_client.bat        → Opens an additional client window
```

## ⚙️ Requirements

- Java 17+
- MySQL 8.0+
- `mysql-connector-j-8.0.33.jar` placed in the project folder

## 🚀 How to Run

### 1. Setup Database (run ONCE in MySQL Workbench)
```sql
-- Run database_setup.sql in MySQL Workbench
```

### 2. Open Firewall Ports (run ONCE in PowerShell as Admin)
```
netsh advfirewall firewall add rule name="MySQL LAN" dir=in action=allow protocol=TCP localport=3306
netsh advfirewall firewall add rule name="LAN Chat" dir=in action=allow protocol=TCP localport=5000
```

### 3. Start the Server + Client
Double-click **`run_project.bat`**

### 4. Add More Clients (same or different laptop on same WiFi)
Double-click **`run_client.bat`**

## 🌐 LAN Setup (Two Laptops on Same WiFi)

| Laptop | Action |
|--------|--------|
| **Host (Server)** | Run `run_project.bat` |
| **Friend's Laptop** | Copy folder → Run `run_client.bat` only |

> Both laptops must be on the **same WiFi network**.

## 👤 How to Add Users
No predefined users! Click **Sign Up** in the Login window to register.
