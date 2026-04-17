import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

// Unit 2: AWT/Swing (GUI Components)
public class LoginFrame extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnRegister;
    private Point initialClick;

    public LoginFrame() {
        // MVC Architecture: View layer logic
        setTitle("LAN Messaging - Welcome");
        setSize(600, 400); // Larger size for split view
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setUndecorated(true); // Modern frameless window

        // Initialize Database dynamically when app opens!
        DBHelper.initializeDatabase();

        // Main Container
        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        
        // --- Left Branding Panel ---
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(new Color(41, 128, 185)); // Beautiful deep blue
        leftPanel.setPreferredSize(new Dimension(250, 400));
        
        JLabel brandLabel = new JLabel("<html><center><span style='font-size:16px; font-weight:normal;'>Welcome to</span><br><br><span style='font-size:28px; font-weight:bold; letter-spacing: 2px;'>LAN CHAT</span><br><br><span style='font-size:10px;'>Secure Local Messaging</span></center></html>", SwingConstants.CENTER);
        brandLabel.setForeground(Color.WHITE);
        brandLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        leftPanel.add(brandLabel, BorderLayout.CENTER);
        
        // --- Right Form Panel ---
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(new EmptyBorder(30, 40, 50, 40));
        
        // Close Button (Top Right)
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topBar.setBackground(Color.WHITE);
        topBar.setMaximumSize(new Dimension(400, 30));
        JLabel closeBtn = new JLabel("X");
        closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        closeBtn.setForeground(new Color(150, 150, 150));
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { System.exit(0); }
            public void mouseEntered(MouseEvent e) { closeBtn.setForeground(Color.RED); }
            public void mouseExited(MouseEvent e) { closeBtn.setForeground(new Color(150, 150, 150)); }
        });
        topBar.add(closeBtn);

        // Form Title
        JLabel titleLabel = new JLabel("Sign In or Register");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(50, 50, 50));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Username Field
        JLabel userLabel = new JLabel("USERNAME");
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        userLabel.setForeground(new Color(120, 120, 120));
        txtUsername = new JTextField();
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUsername.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));

        // Password Field
        JLabel passLabel = new JLabel("PASSWORD");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        passLabel.setForeground(new Color(120, 120, 120));
        txtPassword = new JPasswordField();
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));

        // Buttons
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        btnLogin = new JButton("LOGIN");
        styleButton(btnLogin, new Color(46, 204, 113)); // Emerald Green
        
        btnRegister = new JButton("SIGN UP");
        styleButton(btnRegister, new Color(52, 152, 219)); // Blue

        buttonPanel.add(btnLogin);
        buttonPanel.add(btnRegister);

        // Add components to Right Panel
        rightPanel.add(topBar);
        rightPanel.add(Box.createVerticalStrut(10));
        rightPanel.add(titleLabel);
        rightPanel.add(Box.createVerticalStrut(30));
        
        JPanel uPanel = new JPanel(new BorderLayout());
        uPanel.setBackground(Color.WHITE);
        uPanel.add(userLabel, BorderLayout.NORTH);
        uPanel.add(Box.createVerticalStrut(5), BorderLayout.CENTER);
        uPanel.add(txtUsername, BorderLayout.SOUTH);
        uPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        rightPanel.add(uPanel);

        rightPanel.add(Box.createVerticalStrut(15));
        
        JPanel pPanel = new JPanel(new BorderLayout());
        pPanel.setBackground(Color.WHITE);
        pPanel.add(passLabel, BorderLayout.NORTH);
        pPanel.add(Box.createVerticalStrut(5), BorderLayout.CENTER);
        pPanel.add(txtPassword, BorderLayout.SOUTH);
        pPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        rightPanel.add(pPanel);

        rightPanel.add(Box.createVerticalStrut(35));
        rightPanel.add(buttonPanel);

        mainContainer.add(leftPanel, BorderLayout.WEST);
        mainContainer.add(rightPanel, BorderLayout.CENTER);
        add(mainContainer);

        // Allow Window Dragging (Since it's undecorated)
        MouseAdapter dragListener = new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                initialClick = e.getPoint();
                getComponentAt(initialClick);
            }
            public void mouseDragged(MouseEvent e) {
                int thisX = getLocation().x;
                int thisY = getLocation().y;
                int xMoved = e.getX() - initialClick.x;
                int yMoved = e.getY() - initialClick.y;
                int X = thisX + xMoved;
                int Y = thisY + yMoved;
                setLocation(X, Y);
            }
        };
        leftPanel.addMouseListener(dragListener);
        leftPanel.addMouseMotionListener(dragListener);
        rightPanel.addMouseListener(dragListener);
        rightPanel.addMouseMotionListener(dragListener);

        // Event Handling
        btnLogin.addActionListener(e -> authenticate());
        btnRegister.addActionListener(e -> registerNewUser());
        txtPassword.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) authenticate();
            }
        });
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false); // Removes native border, makes it pure flat UI
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effect
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(bg.darker());
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bg);
            }
        });
    }

    // MVC Architecture: Controller logic for Registration
    private void registerNewUser() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and password cannot be empty.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (DBHelper.registerUser(username, password)) {
            JOptionPane.showMessageDialog(this, "Registration Successful! You can now click Login.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Username already exists or database error.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // MVC Architecture: Controller logic for Login
    private void authenticate() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        // Unit 4: JDBC (Validating with DB acting as Model)
        if (DBHelper.validateUser(username, password)) {
            dispose(); // Close login window
            // Open Chat Client Window
            SwingUtilities.invokeLater(() -> new ChatClient(username).setVisible(true));
        } else {
            JOptionPane.showMessageDialog(this, "Invalid credentials or DB connection failed.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
