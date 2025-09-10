import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class SignUp extends JFrame implements ActionListener {

    JPanel rightPanel, loginPanel, signupPanel;
    JPasswordField passField;
    JButton BackBtn, signupBtn;
    JTextField firstName,lastName,username;
    JComboBox roleBox;

    SignUp() {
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

        JLabel welcome = new JLabel("Create Your Account");
        welcome.setBounds(150, 140, 350, 40);
        welcome.setFont(new Font("Tahoma", Font.BOLD, 30));
        welcome.setForeground(Color.WHITE);
        loginPanel.add(welcome);

        JLabel fname = new JLabel("First Name");
        fname.setFont(new Font("Tahoma", Font.PLAIN, 18)); // smaller font for neat UI
        fname.setForeground(Color.WHITE);
        fname.setBounds(100, 240, 250, 40);  // moved a bit up
        loginPanel.add(fname);

        firstName = new JTextField();
        firstName.setBounds(200, 240, 250, 40);
        loginPanel.add(firstName);


        JLabel lname = new JLabel("Last Name");
        lname.setFont(new Font("Tahoma", Font.PLAIN, 18)); // smaller font for neat UI
        lname.setForeground(Color.WHITE);
        lname.setBounds(100, 300, 250, 40);  // moved a bit up
        loginPanel.add(lname);

        lastName = new JTextField();
        lastName.setBounds(200, 300, 250, 40);
        loginPanel.add(lastName);

        // ICON + USER TYPE DROPDOWN
        JLabel role = new JLabel("Role");
        role.setFont(new Font("Tahoma", Font.PLAIN, 18)); // smaller font for neat UI
        role.setForeground(Color.WHITE);
        role.setBounds(100, 360, 40, 40);
        loginPanel.add(role);

        String roles[] = {"User", "Admin"};
        roleBox = new JComboBox<>(roles);
        roleBox.setBounds(200, 360, 250, 40);
        loginPanel.add(roleBox);

        JLabel user = new JLabel("User Name");
        user.setFont(new Font("Tahoma", Font.PLAIN, 18)); // smaller font for neat UI
        user.setForeground(Color.WHITE);
        user.setBounds(100, 420, 250, 40);  // moved a bit up
        loginPanel.add(user);

        username = new JTextField();
        username.setBounds(200, 420, 250, 40);
        loginPanel.add(username);

        JLabel pass = new JLabel("Password");
        pass.setFont(new Font("Tahoma", Font.PLAIN, 18)); // smaller font for neat UI
        pass.setForeground(Color.WHITE);
        pass.setBounds(100, 480, 250, 40);  // moved a bit up
        loginPanel.add(pass);

        passField = new JPasswordField();
        passField.setBounds(200, 480, 250, 40);
        loginPanel.add(passField);


        // SIGNUP BUTTON
        signupBtn = new JButton("SIGNUP");
        signupBtn.setBounds(200, 560, 250, 40);
        signupBtn.setBackground(Color.MAGENTA);
        signupBtn.setForeground(Color.WHITE);
        signupBtn.addActionListener(this);
        loginPanel.add(signupBtn);

        // Back
        BackBtn = new JButton("BACK");
        BackBtn.setBounds(200, 620, 250, 40);
        BackBtn.setBackground(Color.BLACK);
        BackBtn.setForeground(Color.WHITE);
        BackBtn.addActionListener(this);
        loginPanel.add(BackBtn);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == signupBtn  ) {
            String fname = firstName.getText();
            String lname = lastName.getText();
            String uname = username.getText();
            String pass = new String(passField.getPassword());
            String role = roleBox.getSelectedItem().toString();

            try{
                Connection conn = DBConnection.getConnection();

                String sql = "INSERT INTO USERS (first_name, last_name, username, password, role) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement pst = conn.prepareStatement(sql);
                pst.setString(1, fname);
                pst.setString(2, lname);
                pst.setString(3, uname);
                pst.setString(4, pass); // ⚠ Later use hashing for security
                pst.setString(5, role);

                int rows = pst.executeUpdate();

                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Account Created Successfully!");
                    setVisible(false);
                    new DashBoard();
                }else {
                JOptionPane.showMessageDialog(this, "Invalid username or password", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
                conn.close();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }

        }
        else if (e.getSource() == BackBtn ) {
            setVisible(false);
            new DashBoard();
        }
    }
    public static void main(String[] args) {
        new SignUp();
    }
}
