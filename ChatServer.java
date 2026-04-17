import java.io.*;
import java.net.*;
import java.util.*;

// Unit 4: Networking
public class ChatServer {
    private static final int PORT = 5000;
    
    // Unit 5: Collections Framework
    // ArrayList to store list of client sockets
    private static ArrayList<Socket> clientSockets = new ArrayList<>();
    // HashMap to map usernames to their socket
    private static HashMap<String, Socket> userSocketMap = new HashMap<>();

    public static void main(String[] args) {
        System.out.println("Starting Chat Server...");
        
        // Auto-initialize DB so the user doesn't need to do it manually!
        DBHelper.initializeDatabase();
        
        // Unit 4: Networking (ServerSocket on port 5000)
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            // Unit 4: Networking (InetAddress)
            System.out.println("Server running on IP: " + InetAddress.getLocalHost().getHostAddress() + " Port: " + PORT);

            // Accept multiple clients using threads
            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("New client connected: " + socket.getInetAddress().getHostAddress());
                
                clientSockets.add(socket); // Adding to ArrayList
                
                ClientHandler clientThread = new ClientHandler(socket);
                clientThread.start(); // Starting thread for client
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Broadcast messages to all connected clients
    public static synchronized void broadcastMessage(String message, Socket excludeSocket) {
        // Unit 5: Collections Iteration over ArrayList<Socket>
        for (Socket socket : clientSockets) {
            if (socket != excludeSocket) {
                try {
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                    out.println(message);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // Send online users list to all clients
    public static synchronized void broadcastOnlineUsers() {
        StringBuilder usersMsg = new StringBuilder("ONLINE_USERS:");
        // Unit 5: Collections Framework (Iterating over HashMap keys)
        for (String user : userSocketMap.keySet()) {
            usersMsg.append(user).append(",");
        }
        for (Socket socket : clientSockets) {
            try {
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                out.println(usersMsg.toString());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    // Inner class for handling client threads
    static class ClientHandler extends Thread {
        private Socket socket;
        private String username;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                // Unit 4: Networking (Streams)
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                // First message should be the username
                username = in.readLine();
                if (username != null && !username.trim().isEmpty()) {
                    // Unit 5: Collections Framework (put in HashMap<String, Socket>)
                    userSocketMap.put(username, socket);
                    broadcastOnlineUsers();
                    broadcastMessage("SERVER: " + username + " has joined the chat.", socket);

                    String message;
                    while ((message = in.readLine()) != null) {
                        System.out.println("Received: " + message);
                        // Unit 4: JDBC (Save to database)
                        DBHelper.saveMessage(username, message);
                        // Broadcast to others
                        broadcastMessage(username + ": " + message, socket);
                    }
                }
            } catch (IOException e) {
                System.out.println("Client disconnected unexpectedly: " + username);
            } finally {
                if (username != null) {
                    userSocketMap.remove(username); // Remove from HashMap
                    broadcastOnlineUsers();
                    broadcastMessage("SERVER: " + username + " has left the chat.", socket);
                }
                clientSockets.remove(socket); // Remove from ArrayList
                try {
                    socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
