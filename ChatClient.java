import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.util.List;
import java.util.ArrayList; // Unit 5: Collections

// Unit 2: AWT/Swing
// MVC Architecture setup (View components decoupled from Controller logic, Model is external)
public class ChatClient extends JFrame {
    // View Components
    private JTextArea chatDisplay;
    private JTextField messageInput;
    private JButton btnSend;
    private DefaultListModel<String> onlineUsersModel;
    private JList<String> onlineUsersList;
    private JLabel statusLabel;

    // Model/Networking State
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String username;

    // Unit 5: ArrayList<String> for online users list
    private ArrayList<String> onlineUsersArrayList = new ArrayList<>();

    // Generic MessageQueue usage (Unit 5: Collections & Generics)
    private MessageQueue<String> outgoingQueue = new MessageQueue<>();

    // LAN IP of the machine running ChatServer
    // Other devices on the same WiFi must use this IP to connect
    private static final String SERVER_IP = "10.216.43.89";
    private static final int SERVER_PORT = 5000;

    public ChatClient(String username) {
        this.username = username;
        setTitle("LAN Chat — " + username);
        setSize(800, 560);
        // CRITICAL FIX: DISPOSE_ON_CLOSE instead of EXIT_ON_CLOSE
        // EXIT_ON_CLOSE kills ALL open chat windows when one is closed.
        // DISPOSE_ON_CLOSE only closes THIS window, keeping others alive.
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(600, 400));

        initComponents();
        setupEvents();
        connectToServer();
        loadHistory();
    }

    private void initComponents() {
        // Unit 2: AWT/Swing Components
        getContentPane().setBackground(new Color(245, 247, 250));
        setLayout(new BorderLayout(0, 0));

        // --- TOP BAR ---
        JPanel topBar = new JPanel(new BorderLayout(10, 5));
        topBar.setBackground(new Color(41, 128, 185));
        topBar.setBorder(new EmptyBorder(10, 15, 10, 15));

        JLabel titleLabel = new JLabel("LAN Chat  —  Logged in as: " + username);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLabel.setForeground(Color.WHITE);

        statusLabel = new JLabel("● Connecting...");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(255, 220, 100));

        topBar.add(titleLabel, BorderLayout.WEST);
        topBar.add(statusLabel, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // --- CHAT DISPLAY (Centre) ---
        chatDisplay = new JTextArea();
        chatDisplay.setEditable(false);
        chatDisplay.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        chatDisplay.setBackground(Color.WHITE);
        chatDisplay.setForeground(new Color(40, 40, 40));
        chatDisplay.setLineWrap(true);
        chatDisplay.setWrapStyleWord(true);
        chatDisplay.setBorder(new EmptyBorder(10, 12, 10, 12));

        JScrollPane scrollChat = new JScrollPane(chatDisplay);
        scrollChat.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        add(scrollChat, BorderLayout.CENTER);

        // --- RIGHT PANEL: Online Users ---
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(new Color(235, 240, 245));
        rightPanel.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(210, 215, 220)));
        rightPanel.setPreferredSize(new Dimension(170, 0));

        JLabel onlineLabel = new JLabel("  Online Users", SwingConstants.LEFT);
        onlineLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        onlineLabel.setForeground(new Color(60, 60, 60));
        onlineLabel.setBorder(new EmptyBorder(10, 8, 10, 5));
        onlineLabel.setBackground(new Color(220, 228, 235));
        onlineLabel.setOpaque(true);

        onlineUsersModel = new DefaultListModel<>();
        onlineUsersList = new JList<>(onlineUsersModel);
        onlineUsersList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        onlineUsersList.setBackground(new Color(235, 240, 245));
        onlineUsersList.setSelectionBackground(new Color(200, 220, 240));
        onlineUsersList.setBorder(new EmptyBorder(5, 10, 5, 5));

        rightPanel.add(onlineLabel, BorderLayout.NORTH);
        rightPanel.add(new JScrollPane(onlineUsersList), BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);

        // --- BOTTOM INPUT BAR ---
        JPanel bottomPanel = new JPanel(new BorderLayout(8, 0));
        bottomPanel.setBackground(new Color(245, 247, 250));
        bottomPanel.setBorder(new EmptyBorder(10, 12, 12, 12));

        messageInput = new JTextField();
        messageInput.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        messageInput.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 190, 200)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        btnSend = new JButton("Send ➤");
        btnSend.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSend.setBackground(new Color(46, 204, 113));
        btnSend.setForeground(Color.WHITE);
        btnSend.setFocusPainted(false);
        btnSend.setBorderPainted(false);
        btnSend.setPreferredSize(new Dimension(100, 40));
        btnSend.setCursor(new Cursor(Cursor.HAND_CURSOR));

        bottomPanel.add(messageInput, BorderLayout.CENTER);
        bottomPanel.add(btnSend, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void setupEvents() {
        // Unit 3: Event Handling (ActionListener)
        btnSend.addActionListener(e -> processMessageInput());

        // Unit 3: Event Handling (KeyListener)
        messageInput.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) processMessageInput();
            }
        });

        // Unit 3: Event Handling (WindowListener)
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                disconnect();
            }
        });
    }

    // Unit 4: Networking (Connect to server via Socket and InetAddress)
    private void connectToServer() {
        try {
            InetAddress serverAddress = InetAddress.getByName(SERVER_IP);
            socket = new Socket(serverAddress, SERVER_PORT);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // Register username with server (first message sent)
            out.println(username);

            // Update status label
            SwingUtilities.invokeLater(() -> {
                statusLabel.setText("● Connected");
                statusLabel.setForeground(new Color(100, 255, 150));
            });

            // Background thread to listen for incoming messages from server
            new Thread(() -> {
                try {
                    String serverMsg;
                    while ((serverMsg = in.readLine()) != null) {
                        final String msg = serverMsg;
                        if (msg.startsWith("ONLINE_USERS:")) {
                            updateOnlineUsers(msg.substring(13));
                        } else {
                            appendMessage(msg);
                        }
                    }
                } catch (IOException ex) {
                    appendMessage("⚠ Disconnected from server.");
                    SwingUtilities.invokeLater(() -> {
                        statusLabel.setText("● Disconnected");
                        statusLabel.setForeground(new Color(255, 100, 100));
                    });
                }
            }).start();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Could not connect to Server.\nMake sure ChatServer is running first!\n\nError: " + e.getMessage(),
                    "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadHistory() {
        // Unit 4: JDBC (Loading history via ResultSet)
        List<String> history = DBHelper.getChatHistory();
        if (!history.isEmpty()) {
            appendMessage("──── Chat History ────");
            for (String msg : history) {
                appendMessage(msg);
            }
            appendMessage("──── Live Chat ────");
        }
    }

    private void processMessageInput() {
        String msg = messageInput.getText().trim();
        if (!msg.isEmpty()) {
            outgoingQueue.enqueue(msg); // Unit 5: Generic MessageQueue
            sendMessageToServer();
        }
    }

    private void sendMessageToServer() {
        if (out != null && !outgoingQueue.isEmpty()) {
            String msg = outgoingQueue.dequeue();
            out.println(msg);
            appendMessage("Me: " + msg); // Show own message immediately
            messageInput.setText("");
            messageInput.requestFocus();
        }
    }

    private void appendMessage(String msg) {
        SwingUtilities.invokeLater(() -> {
            chatDisplay.append(msg + "\n");
            chatDisplay.setCaretPosition(chatDisplay.getDocument().getLength());
        });
    }

    private void updateOnlineUsers(String usersString) {
        SwingUtilities.invokeLater(() -> {
            onlineUsersModel.clear();
            onlineUsersArrayList.clear();
            String[] users = usersString.split(",");
            for (String u : users) {
                if (!u.isEmpty()) {
                    onlineUsersArrayList.add(u);
                    onlineUsersModel.addElement("● " + u);
                }
            }
        });
    }

    private void disconnect() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
