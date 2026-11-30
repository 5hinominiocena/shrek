import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.File;
import java.text.DecimalFormat;

public class ShreksEateryPOS extends JFrame {

    // Menu data
    private final String[] itemNames = {
        "Garden Salad", "Fried Chicken", "French Fries",
        "Cheeseburger", "Fried Rice", "Spicy Ramen",
        "Grilled Steak", "Beef Tacos", "Ice Cream Sundae"
    };

    private final double[] itemPrices = {
        120.00, 150.00, 80.00,
        130.00, 110.00, 140.00,
        250.00, 135.00, 95.00
    };

    // Matched to your exact files inside the 'images' folder
    private final String[] imagePaths = {
        "images/salad.jpg", "images/friedchicken.jpg", "images/fries.jpg",
        "images/burger.jpg", "images/friedrice.jpg", "images/ramen.jpg",
        "images/steak.jpg", "images/taco.jpg", "images/parfait.jpg"
    };

    private int[] quantities = new int[9];
    private int[] itemsSoldToday = new int[9];
    private double totalSalesToday = 0.0;
    private JLabel[] qtyLabels = new JLabel[9];

    // Right panel components
    private JTextArea orderListArea;
    private JTextField totalField;
    private JTextField cashField;
    private JTextField changeField;

    private final DecimalFormat df = new DecimalFormat("0.00");

    // Color Palette
    private final Color BG_DARK = new Color(36, 40, 44);
    private final Color CARD_BG = new Color(46, 51, 56);
    private final Color BORDER_COLOR = new Color(85, 92, 99);
    private final Color TEXT_LIGHT = new Color(240, 242, 245);
    private final Color BTN_GREEN = new Color(46, 184, 92);
    private final Color BTN_BLUE = new Color(18, 165, 224);
    private final Color BTN_ORANGE = new Color(243, 156, 18);

    public ShreksEateryPOS() {
        setTitle("Shrek's Eatery - Point of Sale");
        setSize(1200, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout(15, 15));

        // Top Header
        JLabel titleLabel = new JLabel("SHREK'S EATERY", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Serif", Font.BOLD, 30));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(new EmptyBorder(15, 0, 5, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Main Content Split (Left: Menu Grid + Action Buttons | Right: Order Receipt & Payment)
        JPanel mainPanel = new JPanel(new BorderLayout(15, 0));
        mainPanel.setBackground(BG_DARK);
        mainPanel.setBorder(new EmptyBorder(0, 20, 20, 20));

        // Left Section
        JPanel leftPanel = new JPanel(new BorderLayout(0, 12));
        leftPanel.setBackground(BG_DARK);

        // 3x3 Food Grid
        JPanel gridPanel = new JPanel(new GridLayout(3, 3, 12, 12));
        gridPanel.setBackground(BG_DARK);

        for (int i = 0; i < 9; i++) {
            gridPanel.add(createItemCard(i));
        }
        leftPanel.add(gridPanel, BorderLayout.CENTER);

        // Bottom Action Buttons
        JPanel bottomBtnPanel = new JPanel(new GridLayout(1, 3, 12, 0));
        bottomBtnPanel.setBackground(BG_DARK);
        bottomBtnPanel.setPreferredSize(new Dimension(0, 48));

        JButton placeOrderBtn = createActionButton("PLACE ORDER", BTN_GREEN);
        JButton newCustomerBtn = createActionButton("NEW CUSTOMER", BTN_BLUE);
        JButton inventoryBtn = createActionButton("INVENTORY", BTN_BLUE);

        placeOrderBtn.addActionListener(e -> placeOrder());
        newCustomerBtn.addActionListener(e -> resetOrder());
        inventoryBtn.addActionListener(e -> showInventory());

        bottomBtnPanel.add(placeOrderBtn);
        bottomBtnPanel.add(newCustomerBtn);
        bottomBtnPanel.add(inventoryBtn);

        leftPanel.add(bottomBtnPanel, BorderLayout.SOUTH);
        mainPanel.add(leftPanel, BorderLayout.CENTER);

        // Right Section (Order List & Totals)
        JPanel rightPanel = new JPanel(new BorderLayout(0, 12));
        rightPanel.setBackground(BG_DARK);
        rightPanel.setPreferredSize(new Dimension(350, 0));

        // Order List Box
        JPanel orderBox = new JPanel(new BorderLayout(0, 6));
        orderBox.setBackground(BG_DARK);

        JLabel orderHeader = new JLabel("ORDER LIST:");
        orderHeader.setFont(new Font("SansSerif", Font.BOLD, 14));
        orderHeader.setForeground(TEXT_LIGHT);
        orderBox.add(orderHeader, BorderLayout.NORTH);

        orderListArea = new JTextArea();
        orderListArea.setEditable(false);
        orderListArea.setBackground(CARD_BG);
        orderListArea.setForeground(TEXT_LIGHT);
        orderListArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        orderListArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(orderListArea);
        scrollPane.setBorder(new LineBorder(BORDER_COLOR, 1));
        orderBox.add(scrollPane, BorderLayout.CENTER);

        rightPanel.add(orderBox, BorderLayout.CENTER);

        // Payment Panel
        JPanel paymentPanel = new JPanel(new GridBagLayout());
        paymentPanel.setBackground(BG_DARK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 4, 5, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // TOTAL Row
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.25;
        paymentPanel.add(createPaymentLabel("TOTAL:"), gbc);

        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.55;
        totalField = createPaymentField("0.00", false);
        paymentPanel.add(totalField, gbc);

        // CASH Row
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.25;
        paymentPanel.add(createPaymentLabel("CASH:"), gbc);

        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.55;
        cashField = createPaymentField("0.00", true);
        paymentPanel.add(cashField, gbc);

        gbc.gridx = 2; gbc.gridy = 1; gbc.weightx = 0.20;
        JButton okBtn = new JButton("OK");
        okBtn.setBackground(BTN_ORANGE);
        okBtn.setForeground(Color.WHITE);
        okBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        okBtn.setFocusPainted(false);
        okBtn.setBorderPainted(false);
        okBtn.setMargin(new Insets(0, 0, 0, 0));
        okBtn.setPreferredSize(new Dimension(60, 34));
        okBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        okBtn.addActionListener(e -> calculateChange());
        paymentPanel.add(okBtn, gbc);

        // CHANGE Row
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.25;
        paymentPanel.add(createPaymentLabel("CHANGE:"), gbc);

        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 0.55;
        changeField = createPaymentField("0.00", false);
        paymentPanel.add(changeField, gbc);

        rightPanel.add(paymentPanel, BorderLayout.SOUTH);
        mainPanel.add(rightPanel, BorderLayout.EAST);

        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel createItemCard(int index) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER_COLOR, 1),
            new EmptyBorder(8, 8, 8, 8)
        ));

        // Image Display
        JLabel imgLabel = new JLabel("", SwingConstants.CENTER);
        imgLabel.setPreferredSize(new Dimension(160, 105));
        imgLabel.setOpaque(true);
        imgLabel.setBackground(new Color(30, 33, 36));
        imgLabel.setToolTipText(itemNames[index] + " - ₱" + df.format(itemPrices[index]));

        File imgFile = new File(imagePaths[index]);
        if (imgFile.exists()) {
            ImageIcon rawIcon = new ImageIcon(imagePaths[index]);
            Image scaledImg = rawIcon.getImage().getScaledInstance(175, 110, Image.SCALE_SMOOTH);
            imgLabel.setIcon(new ImageIcon(scaledImg));
        } else {
            imgLabel.setText("<html><center>" + itemNames[index] + "<br>₱" + df.format(itemPrices[index]) + "</center></html>");
            imgLabel.setForeground(TEXT_LIGHT);
            imgLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        }
        card.add(imgLabel, BorderLayout.CENTER);

        // Quantity Controls Panel (-  0  +)
        JPanel qtyPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 2));
        qtyPanel.setBackground(CARD_BG);

        JButton minusBtn = createQtyButton("-");
        JButton plusBtn = createQtyButton("+");

        qtyLabels[index] = new JLabel("0", SwingConstants.CENTER);
        qtyLabels[index].setForeground(Color.WHITE);
        qtyLabels[index].setFont(new Font("SansSerif", Font.BOLD, 15));
        qtyLabels[index].setPreferredSize(new Dimension(28, 26));

        minusBtn.addActionListener(e -> updateQuantity(index, -1));
        plusBtn.addActionListener(e -> updateQuantity(index, 1));

        qtyPanel.add(minusBtn);
        qtyPanel.add(qtyLabels[index]);
        qtyPanel.add(plusBtn);

        card.add(qtyPanel, BorderLayout.SOUTH);
        return card;
    }

    private JButton createQtyButton(String symbol) {
        JButton btn = new JButton(symbol);
        btn.setPreferredSize(new Dimension(34, 26));
        btn.setMargin(new Insets(0, 0, 0, 0));
        btn.setFont(new Font("SansSerif", Font.BOLD, 16));
        btn.setBackground(new Color(235, 238, 242));
        btn.setForeground(new Color(30, 33, 36));
        btn.setFocusPainted(false);
        btn.setBorder(new LineBorder(new Color(180, 185, 190), 1));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton createActionButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JLabel createPaymentLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.RIGHT);
        label.setForeground(TEXT_LIGHT);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        return label;
    }

    private JTextField createPaymentField(String initialText, boolean editable) {
        JTextField field = new JTextField(initialText);
        field.setEditable(editable);
        field.setBackground(CARD_BG);
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setFont(new Font("SansSerif", Font.BOLD, 14));
        field.setPreferredSize(new Dimension(130, 34));
        field.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER_COLOR, 1),
            new EmptyBorder(0, 8, 0, 8)
        ));
        return field;
    }

    private void updateQuantity(int index, int delta) {
        int newQty = quantities[index] + delta;
        if (newQty < 0) return;

        quantities[index] = newQty;
        qtyLabels[index].setText(String.valueOf(newQty));
        refreshOrderList();
    }

    private void refreshOrderList() {
        StringBuilder sb = new StringBuilder();
        double total = 0.0;

        for (int i = 0; i < 9; i++) {
            if (quantities[i] > 0) {
                double subtotal = quantities[i] * itemPrices[i];
                total += subtotal;
                sb.append(String.format("%-16s x%-2d  %8s\n",
                    itemNames[i], quantities[i], df.format(subtotal)));
            }
        }

        orderListArea.setText(sb.toString());
        totalField.setText(df.format(total));
        changeField.setText("0.00");
    }

    private void calculateChange() {
        try {
            double total = Double.parseDouble(totalField.getText());
            double cash = Double.parseDouble(cashField.getText().trim());

            if (total <= 0) {
                JOptionPane.showMessageDialog(this, "No items in order.", "Empty Order", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (cash < total) {
                JOptionPane.showMessageDialog(this, "Insufficient cash amount!", "Payment Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double change = cash - total;
            changeField.setText(df.format(change));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for CASH.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void placeOrder() {
        
    double total = Double.parseDouble(totalField.getText());
    if (total <= 0) {
        JOptionPane.showMessageDialog(this, "Please add items before placing an order.", "Empty Order", JOptionPane.WARNING_MESSAGE);
        return;
    }
    double cash;
    try { cash = Double.parseDouble(cashField.getText().trim()); }
    catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Please enter a valid cash payment first.", "Payment Required", JOptionPane.WARNING_MESSAGE);
        return;
    }
    if (cash < total) {
        JOptionPane.showMessageDialog(this, "Cash entered is less than the total!", "Payment Error", JOptionPane.ERROR_MESSAGE);
        return;
    }
    double change = cash - total;
    changeField.setText(df.format(change));

    // --- SAVE TO DATABASE ---
    try (java.sql.Connection conn = DBConnection.getConnection()) {
        // 1. Insert into orders, get the new order_id
        String orderSql = "INSERT INTO orders (total_amount, cash_amount, change_amount) VALUES (?, ?, ?)";
        java.sql.PreparedStatement ps = conn.prepareStatement(orderSql, java.sql.Statement.RETURN_GENERATED_KEYS);
        ps.setDouble(1, total);
        ps.setDouble(2, cash);
        ps.setDouble(3, change);
        ps.executeUpdate();

        java.sql.ResultSet rs = ps.getGeneratedKeys();
        int orderId = -1;
        if (rs.next()) orderId = rs.getInt(1);

        // 2. Insert each item
        String itemSql = "INSERT INTO order_items (order_id, item_id, quantity, price) VALUES (?, ?, ?, ?)";
        java.sql.PreparedStatement ps2 = conn.prepareStatement(itemSql);
        for (int i = 0; i < 9; i++) {
            if (quantities[i] > 0) {
                ps2.setInt(1, orderId);
                ps2.setInt(2, i + 1); // Garden Salad = 1, Fried Chicken = 2, etc.
                ps2.setInt(3, quantities[i]);
                ps2.setDouble(4, itemPrices[i]);
                ps2.executeUpdate();
                itemsSoldToday[i] += quantities[i];
            }
        }
        totalSalesToday += total;
        JOptionPane.showMessageDialog(this, "Order Placed Successfully!\nOrder ID: " + orderId + "\nTotal: " + df.format(total), "Receipt - Shrek's Eatery", JOptionPane.INFORMATION_MESSAGE);
    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        return;
    }
    resetOrder();

    }

    private void resetOrder() {
        for (int i = 0; i < 9; i++) {
            quantities[i] = 0;
            qtyLabels[i].setText("0");
        }
        orderListArea.setText("");
        totalField.setText("0.00");
        cashField.setText("0.00");
        changeField.setText("0.00");
    }

    private void showInventory() {
        StringBuilder inv = new StringBuilder("ITEMS SOLD TODAY:\n\n");
        int totalItemsCount = 0;

        for (int i = 0; i < 9; i++) {
            inv.append(String.format("%-18s : %d sold\n", itemNames[i], itemsSoldToday[i]));
            totalItemsCount += itemsSoldToday[i];
        }

        inv.append("\n------------------------------\n");
        inv.append(String.format("Total Items Sold : %d\n", totalItemsCount));
        inv.append(String.format("Total Sales      : ₱%s", df.format(totalSalesToday))); 

        JOptionPane.showMessageDialog(this, inv.toString(), "Daily Sales Summary", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new ShreksEateryPOS().setVisible(true));
    }
}