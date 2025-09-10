import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class AdminPanel extends JFrame {

    Connection conn;
    private JLabel adminName;
    private DefaultTableModel model;
    int adminId;

    public AdminPanel(Connection conn, int adminId) {
        this.conn = conn;
        this.adminId = adminId;
        setSize(1200, 850);
        setLocation(150, 0);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // BACKGROUND PANEL
        JPanel mainPanel = new JPanel();
        mainPanel.setBounds(0, 0, 1200, 850);
        mainPanel.setBackground(new Color(0, 188, 212)); // cyan blue
        mainPanel.setLayout(null);
        add(mainPanel);

        // TOP ICON (delivery)
        ImageIcon i1 = new ImageIcon(getClass().getResource("icons/logo.png"));
        JLabel topIcon = new JLabel(i1);
        topIcon.setBounds(530, 20, 128, 128);
        mainPanel.add(topIcon);

        // SYSTEM TITLE
        JLabel title = new JLabel("Online Food Ordering System");
        title.setBounds(400, 130, 400, 40);
        title.setFont(new Font("Tahoma", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setBorder(BorderFactory.createLineBorder(Color.CYAN, 2));
        mainPanel.add(title);

        // ADMIN IMAGE (large icon)
        ImageIcon i2 = new ImageIcon(getClass().getResource("icons/administrator.png"));
        JLabel adminIcon = new JLabel(i2);
        adminIcon.setBounds(520, 200, 128, 128);
        mainPanel.add(adminIcon);

        // ADMIN ROLE
        JButton adminRole = new JButton("Admin");
        adminRole.setBounds(530, 340, 100, 30);
        adminRole.setBackground(Color.WHITE);
        adminRole.setForeground(Color.BLACK);
        adminRole.setFont(new Font("Tahoma", Font.BOLD, 16));
        adminRole.setFocusPainted(false);
        mainPanel.add(adminRole);

        // ADMIN NAME
        String adminFullName = getAdminName(adminId);

        JLabel adminName = new JLabel(adminFullName);
        adminName.setBounds(500, 375, 250, 30);
        adminName.setFont(new Font("Tahoma", Font.BOLD, 20));
        adminName.setForeground(Color.GREEN);
        mainPanel.add(adminName);


        JLabel reportTitle = new JLabel("Sales Report");
        reportTitle.setBounds(500, 445, 300, 30);
        reportTitle.setFont(new Font("Tahoma", Font.BOLD, 20));
        reportTitle.setForeground(Color.WHITE);
        mainPanel.add(reportTitle);

        // TABLE FOR SALES REPORT
        String[] columnNames = {"User ID", "User Name", "Total Orders"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        JTable table = new JTable(model);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(200, 480, 800, 250);
        mainPanel.add(scrollPane);

        loadSalesReport(model);

        setVisible(true);
    }

    // Fetch logged-in admin name
    private String getAdminName(int adminId) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT first_name, last_name FROM users WHERE user_id = ? AND role = 'Admin'"
            );
            ps.setInt(1, adminId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("first_name") + " " + rs.getString("last_name");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "Admin"; // fallback
    }

    // Load sales report into table
    private void loadSalesReport(DefaultTableModel model) {
        try {
            PreparedStatement ps = conn.prepareStatement(
"SELECT \n" +
        "    u.user_id, \n" +
        "    CONCAT(u.first_name, ' ', u.last_name) AS user_name, \n" +
        "    COUNT(o.order_id) AS total_orders\n" +
        "FROM users u\n" +
        "LEFT JOIN orders o ON u.user_id = o.user_id\n" +
        "WHERE u.role = 'User'   -- ✅ exclude admins here\n" +
        "GROUP BY u.user_id, user_name;\n"
            );
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("user_id"),
                        rs.getString("user_name"),
                        rs.getInt("total_orders")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public static void main(String[] args) {
        try {
            Connection conn = DBConnection.getConnection(); // ✅ use DBConnection
            new AdminPanel(conn,1);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
