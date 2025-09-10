import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

class OrderItem {
    String foodName;
    int quantity;

    OrderItem(String foodName, int quantity) {
        this.foodName = foodName;
        this.quantity = quantity;
    }
}

public class UserPanel extends JFrame implements ActionListener {

    JTextField txtUser, txtPhone, txtQty;
    JTextArea txtAddress;
    JComboBox<String> cmbPayment, cmbFood;
    JButton btnAdd, btnSubmit, btnReset, btnCancel, btnRemove;

    JTable table;
    DefaultTableModel tableModel;

    Connection conn;
    List<OrderItem> orderItems = new ArrayList<>();

    private int loggedInUserId;  // ✅ store user id

    public UserPanel(int userId) {
        this.loggedInUserId = userId;

        setSize(1200, 850);
        setLocation(150, 0);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // ✅ DB Connection
        try {
            conn = DBConnection.getConnection();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Database connection failed: " + e.getMessage());
        }

        JPanel mainPanel = new JPanel();
        mainPanel.setBounds(0, 0, 1200, 850);
        mainPanel.setBackground(new Color(0, 188, 212));
        mainPanel.setLayout(null);
        add(mainPanel);

        JLabel heading = new JLabel("Place New Order");
        heading.setBounds(480, 40, 400, 40);
        heading.setFont(new Font("Tahoma", Font.BOLD, 30));
        heading.setForeground(Color.WHITE);
        mainPanel.add(heading);

        JLabel lblUser = new JLabel("Customer Name:");
        lblUser.setBounds(350, 100, 150, 30);
        lblUser.setFont(new Font("Tahoma", Font.PLAIN, 18));
        lblUser.setForeground(Color.WHITE);
        mainPanel.add(lblUser);

        txtUser = new JTextField();
        txtUser.setBounds(520, 100, 250, 30);
        mainPanel.add(txtUser);

        JLabel lblPhone = new JLabel("Phone No:");
        lblPhone.setBounds(350, 150, 150, 30);
        lblPhone.setFont(new Font("Tahoma", Font.PLAIN, 18));
        lblPhone.setForeground(Color.WHITE);
        mainPanel.add(lblPhone);

        txtPhone = new JTextField();
        txtPhone.setBounds(520, 150, 250, 30);
        txtPhone.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c)) {
                    e.consume();
                }
            }
        });
        mainPanel.add(txtPhone);

        JLabel lblAddress = new JLabel("Address:");
        lblAddress.setBounds(350, 200, 150, 30);
        lblAddress.setFont(new Font("Tahoma", Font.PLAIN, 18));
        lblAddress.setForeground(Color.WHITE);
        mainPanel.add(lblAddress);

        txtAddress = new JTextArea();
        txtAddress.setBounds(520, 200, 250, 60);
        txtAddress.setLineWrap(true);
        txtAddress.setWrapStyleWord(true);
        mainPanel.add(txtAddress);

        JLabel lblPayment = new JLabel("Mode of Payment:");
        lblPayment.setBounds(350, 280, 170, 30);
        lblPayment.setFont(new Font("Tahoma", Font.PLAIN, 18));
        lblPayment.setForeground(Color.WHITE);
        mainPanel.add(lblPayment);

        cmbPayment = new JComboBox<>(new String[]{"Cash", "Online"});
        cmbPayment.setBounds(520, 280, 250, 30);
        mainPanel.add(cmbPayment);

        JLabel lblFood = new JLabel("Food Item:");
        lblFood.setBounds(350, 330, 150, 30);
        lblFood.setFont(new Font("Tahoma", Font.PLAIN, 18));
        lblFood.setForeground(Color.WHITE);
        mainPanel.add(lblFood);

        cmbFood = new JComboBox<>(new String[]{"Pizza", "Burger", "Pasta", "Drinks"});
        cmbFood.setBounds(520, 330, 250, 30);
        mainPanel.add(cmbFood);

        JLabel lblQty = new JLabel("Quantity:");
        lblQty.setBounds(350, 380, 150, 30);
        lblQty.setFont(new Font("Tahoma", Font.PLAIN, 18));
        lblQty.setForeground(Color.WHITE);
        mainPanel.add(lblQty);

        txtQty = new JTextField();
        txtQty.setBounds(520, 380, 100, 30);
        txtQty.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c)) {
                    e.consume();
                }
            }
        });
        mainPanel.add(txtQty);

        btnAdd = new JButton("Add Item");
        btnAdd.setBounds(640, 380, 130, 30);
        btnAdd.setBackground(new Color(0, 123, 255));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.addActionListener(this);
        mainPanel.add(btnAdd);

        // TABLE to show added items
        tableModel = new DefaultTableModel(new String[]{"Food Item", "Quantity"}, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(350, 430, 420, 150);
        mainPanel.add(scrollPane);

        // REMOVE ITEM BUTTON
        btnRemove = new JButton("Remove Item");
        btnRemove.setBounds(780, 430, 150, 30);
        btnRemove.setBackground(new Color(255, 77, 77));
        btnRemove.setForeground(Color.WHITE);
        btnRemove.addActionListener(this);
        mainPanel.add(btnRemove);

        btnSubmit = new JButton("Submit Order");
        btnSubmit.setBounds(350, 620, 150, 40);
        btnSubmit.setBackground(new Color(40, 167, 69));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.addActionListener(this);
        mainPanel.add(btnSubmit);

        btnReset = new JButton("Reset");
        btnReset.setBounds(520, 620, 120, 40);
        btnReset.setBackground(new Color(255, 193, 7));
        btnReset.setForeground(Color.BLACK);
        btnReset.addActionListener(this);
        mainPanel.add(btnReset);

        btnCancel = new JButton("Cancel");
        btnCancel.setBounds(660, 620, 120, 40);
        btnCancel.setBackground(new Color(220, 53, 69));
        btnCancel.setForeground(Color.WHITE);
        btnCancel.addActionListener(this);
        mainPanel.add(btnCancel);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnAdd) {
            String food = cmbFood.getSelectedItem().toString();
            String qtyText = txtQty.getText();
            if (qtyText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter quantity!");
                return;
            }
            int qty = Integer.parseInt(qtyText);
            orderItems.add(new OrderItem(food, qty));
            tableModel.addRow(new Object[]{food, qty});
            txtQty.setText("");
        }
        else if (e.getSource() == btnRemove) {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Select an item to remove!");
                return;
            }
            orderItems.remove(selectedRow);
            tableModel.removeRow(selectedRow);
        }
        else if (e.getSource() == btnSubmit) {
            if (orderItems.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please add at least one item!");
                return;
            }
            String customerName = txtUser.getText();
            String phone = txtPhone.getText();
            String address = txtAddress.getText();
            String payment = cmbPayment.getSelectedItem().toString();

            try {
                conn.setAutoCommit(false);

                // ✅ Insert into Customers
                PreparedStatement ps1 = conn.prepareStatement(
                        "INSERT INTO Customers (name, phone_no, address) VALUES (?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS
                );
                ps1.setString(1, customerName);
                ps1.setString(2, phone);
                ps1.setString(3, address);
                ps1.executeUpdate();
                ResultSet rs1 = ps1.getGeneratedKeys();
                rs1.next();
                int customerId = rs1.getInt(1);

                // ✅ Insert into Orders
                PreparedStatement ps2 = conn.prepareStatement(
                        "INSERT INTO Orders (customer_id, user_id, mode_of_payment) VALUES (?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS
                );
                ps2.setInt(1, customerId);
                ps2.setInt(2, loggedInUserId);  // ✅ use the actual logged-in user id
                ps2.setString(3, payment);
                ps2.executeUpdate();

                ResultSet rs2 = ps2.getGeneratedKeys();
                rs2.next();
                int orderId = rs2.getInt(1);


                // ✅ Insert into Order_Items
                for (OrderItem item : orderItems) {
                    PreparedStatement ps3 = conn.prepareStatement(
                            "SELECT food_id FROM FoodItems WHERE food_name=?"
                    );
                    ps3.setString(1, item.foodName);
                    ResultSet rs3 = ps3.executeQuery();
                    int foodId = -1;
                    if (rs3.next()) {
                        foodId = rs3.getInt("food_id");
                    }

                    PreparedStatement ps4 = conn.prepareStatement(
                            "INSERT INTO Order_Items (order_id, food_id, quantity) VALUES (?, ?, ?)"
                    );
                    ps4.setInt(1, orderId);
                    ps4.setInt(2, foodId);
                    ps4.setInt(3, item.quantity);
                    ps4.executeUpdate();
                }

                conn.commit();
                JOptionPane.showMessageDialog(this, "Order placed successfully!");
                resetForm();

            } catch (Exception ex) {
                try { conn.rollback(); } catch (Exception ignore) {}
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
        else if (e.getSource() == btnReset) {
            resetForm();
        }
        else if (e.getSource() == btnCancel) {
            setVisible(false);
            new DashBoard();
        }
    }


    private void resetForm() {
        txtUser.setText("");
        txtPhone.setText("");
        txtAddress.setText("");
        cmbPayment.setSelectedIndex(0);
        cmbFood.setSelectedIndex(0);
        txtQty.setText("");
        orderItems.clear();
        tableModel.setRowCount(0);
    }

    public static void main(String[] args) {
        new UserPanel(1);
    }
}
