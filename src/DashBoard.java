import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class DashBoard extends JFrame implements ActionListener {
    JButton loginBtn, signupBtn;
    JComboBox<String> roleBox;
    JPasswordField passField;
    JTextField emailField;


    DashBoard() {
        setSize(1200, 850);
        setLocation(150, 0);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // LEFT IMAGE (Burger)
        ImageIcon i1 = new ImageIcon(getClass().getResource("icons/Cover_Image.jpg"));
        JLabel image = new JLabel(i1);
        image.setBounds(0, 0, 682, 900); // layout of frame
        add(image);

        // RIGHT PANEL (Login Section)
        JPanel loginPanel = new JPanel();
        loginPanel.setBounds(650, 0, 650, 900);
        loginPanel.setBackground(new Color(0, 188, 212)); // cyan/blue shade
        loginPanel.setLayout(null);
        add(loginPanel);

        // CART LOGO
        ImageIcon i2 = new ImageIcon(getClass().getResource("icons/logo.png"));
        JLabel cartLogo = new JLabel(i2);
        cartLogo.setBounds(230, 40, 128, 128);
        loginPanel.add(cartLogo);

        // WELCOME TEXT
        JLabel welcome = new JLabel("Welcome!");
        welcome.setBounds(230, 140, 300, 40);
        welcome.setFont(new Font("Tahoma", Font.BOLD, 30));
        welcome.setForeground(Color.WHITE);
        loginPanel.add(welcome);

        JLabel subText = new JLabel("Login To Your Account");
        subText.setBounds(200, 200, 300, 30);
        subText.setFont(new Font("Tahoma", Font.BOLD, 18));
        subText.setForeground(Color.WHITE);
        loginPanel.add(subText);

        // USERNAME FIELD with placeholder
        ImageIcon i3 = new ImageIcon(getClass().getResource("icons/user.png"));
        JLabel emailIcon = new JLabel(i3);
        emailIcon.setBounds(150, 300, 40, 40);
        loginPanel.add(emailIcon);

        emailField = new JTextField("Enter Username");
        emailField.setBounds(200, 300, 250, 40);
        emailField.setForeground(Color.GRAY);
        loginPanel.add(emailField);

        emailField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (emailField.getText().equals("Enter Username")) {
                    emailField.setText("");
                    emailField.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (emailField.getText().isEmpty()) {
                    emailField.setForeground(Color.GRAY);
                    emailField.setText("Enter Username");
                }
            }
        });

        // PASSWORD FIELD with placeholder
        ImageIcon i4 = new ImageIcon(getClass().getResource("icons/key-chain.png"));
        JLabel passIcon = new JLabel(i4);
        passIcon.setBounds(150, 360, 40, 40);
        loginPanel.add(passIcon);

        passField = new JPasswordField("Enter Password");
        passField.setBounds(200, 360, 250, 40);
        passField.setForeground(Color.GRAY);
        passField.setEchoChar((char) 0); // show placeholder text
        loginPanel.add(passField);

        passField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                String passText = new String(passField.getPassword());
                if (passText.equals("Enter Password")) {
                    passField.setText("");
                    passField.setForeground(Color.BLACK);
                    passField.setEchoChar('•'); // start masking
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                String passText = new String(passField.getPassword());
                if (passText.isEmpty()) {
                    passField.setForeground(Color.GRAY);
                    passField.setText("Enter Password");
                    passField.setEchoChar((char) 0); // show placeholder again
                }
            }
        });


        // ICON + USER TYPE DROPDOWN
        ImageIcon i5 = new ImageIcon(getClass().getResource("icons/multi_user.png"));
        JLabel userIcon = new JLabel(i5); // replace with your icon
        userIcon.setBounds(150, 420, 40, 40);
        loginPanel.add(userIcon);

        String roles[] = {"User", "Admin"};
        roleBox = new JComboBox<>(roles);
        roleBox.setBounds(200, 420, 250, 40);
        loginPanel.add(roleBox);

// LOGIN BUTTON
        loginBtn = new JButton("LOGIN");   // ✅ assign to class field
        loginBtn.setBounds(200, 540, 250, 40);
        loginBtn.setBackground(Color.BLUE);
        loginBtn.setForeground(Color.WHITE);
        loginBtn.addActionListener(this);
        loginPanel.add(loginBtn);

// SIGNUP BUTTON
        signupBtn = new JButton("SIGNUP");  // ✅ assign to class field
        signupBtn.setBounds(200, 600, 250, 40);
        signupBtn.setBackground(Color.MAGENTA);
        signupBtn.setForeground(Color.WHITE);
        signupBtn.addActionListener(this);
        loginPanel.add(signupBtn);


        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginBtn) {
            try {
                // Get entered values
                String uname = emailField.getText();
                String pass = new String(passField.getPassword());
                String role = roleBox.getSelectedItem().toString();

                // Skip if placeholders are still there
                if (uname.equals("Enter Username") || pass.equals("Enter Password")) {
                    JOptionPane.showMessageDialog(this, "Please enter valid username and password.");
                    return;
                }

                // Database Connection
                Connection conn = DBConnection.getConnection();

                String sql = "SELECT * FROM USERS WHERE username = ? AND password = ? AND role = ?";
                PreparedStatement pst = conn.prepareStatement(sql);
                pst.setString(1, uname);
                pst.setString(2, pass);  // ⚠ Later use hashing
                pst.setString(3, role);

                var rs = pst.executeQuery();

                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, "Login Successful!");
                    setVisible(false);

                    int userId = rs.getInt("user_id");   // ✅ capture user_id

                    if (role.equals("Admin")) {
                        new AdminPanel(DBConnection.getConnection(), userId);
                    } else {
                        new UserPanel(userId);
                    }
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Invalid Username/Password/Role",
                            "Login Failed",
                            JOptionPane.ERROR_MESSAGE);
                }
                rs.close();
                pst.close();
                conn.close();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Error: " + ex.getMessage(),
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        } else if (e.getSource() == signupBtn) {
            setVisible(false);
            new SignUp();
        }
    }

    public static void main(String[] args) {
        new DashBoard();
    }
}
