package Hotelapp;

interface Bookable {
    boolean book();
    boolean checkOut();
    boolean isAvailable();
}

package Hotelapp;









public abstract class Room implements Bookable {
    protected String roomNumber;
    protected double basePrice;
    protected boolean occupied;

    public Room(String roomNumber, double basePrice) {
        this.roomNumber = roomNumber;
        this.basePrice = basePrice;
        this.occupied = false;
    }

    public String getRoomNumber() { return roomNumber; }
    public double getBasePrice() { return basePrice; }
    public void setBasePrice(double basePrice) { this.basePrice = basePrice; }

    @Override
    public boolean isAvailable() { return !occupied; }

    @Override
    public boolean book() {
        if (!occupied) {
            occupied = true;
            return true;
        }
        return false;
    }

    @Override
    public boolean checkOut() {
        if (occupied) {
            occupied = false;
            return true;
        }
        return false;
    }

    public abstract double calculatePrice(int nights);
    public abstract String getRoomType();
    public abstract String getDetails();

    @Override
    public abstract String toString();
}





package Hotelapp;

class DeluxeRoom extends Room {
    private boolean hasSeaView;

    public DeluxeRoom(String roomNumber, double basePrice, boolean hasSeaView) {
        super(roomNumber, basePrice);
        this.hasSeaView = hasSeaView;
    }

    public boolean isHasSeaView() { return hasSeaView; }
    public void setHasSeaView(boolean hasSeaView) { this.hasSeaView = hasSeaView; }

    @Override
    public double calculatePrice(int nights) {
        double surcharge = hasSeaView ? 200000 : 0;
        return (basePrice + surcharge) * nights;
    }

    @Override
    public String getRoomType() { return "Deluxe"; }

    @Override
    public String getDetails() { return hasSeaView ? "Có view biển (+200k/đêm)" : "Không view biển"; }

    @Override
    public String toString() {
        return "DeluxeRoom[" + roomNumber + ", seaView=" + hasSeaView + "]";
    }
}






package Hotelapp;

class StandardRoom extends Room {
    public StandardRoom(String roomNumber, double basePrice) {
        super(roomNumber, basePrice);
    }

    @Override
    public double calculatePrice(int nights) {
        return basePrice * nights;
    }

    @Override
    public String getRoomType() { return "Standard"; }

    @Override
    public String getDetails() { return "Phòng tiêu chuẩn"; }

    @Override
    public String toString() {
        return "StandardRoom[" + roomNumber + ", " + basePrice + "]";
    }
}





package Hotelapp;

class SuiteRoom extends Room {
    private double serviceFee;

    public SuiteRoom(String roomNumber, double basePrice, double serviceFee) {
        super(roomNumber, basePrice);
        this.serviceFee = serviceFee;
    }

    public double getServiceFee() { return serviceFee; }
    public void setServiceFee(double serviceFee) { this.serviceFee = serviceFee; }

    @Override
    public double calculatePrice(int nights) {
        return (basePrice + serviceFee) * nights;
    }

    @Override
    public String getRoomType() { return "Suite"; }

    @Override
    public String getDetails() { return "Phí dịch vụ VIP: " + String.format("%,.0f đ/đêm", serviceFee); }

    @Override
    public String toString() {
        return "SuiteRoom[" + roomNumber + ", serviceFee=" + serviceFee + "]";
    }
}





package Hotelapp;

class Customer {
    private String name;
    private String phone;

    public Customer(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    public String getName() { return name; }
    public String getPhone() { return phone; }

    @Override
    public String toString() {
        return name + " (" + phone + ")";
    }
}






package Hotelapp;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Booking {
    private static int nextId = 1;
    private int bookingId;
    private Customer customer;
    private Room room;
    private int nights;
    private String timestamp;

    public Booking(Customer customer, Room room, int nights) {
        this.bookingId = nextId++;
        this.customer = customer;
        this.room = room;
        this.nights = nights;
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
    }

    public int getBookingId() { return bookingId; }
    public Customer getCustomer() { return customer; }
    public Room getRoom() { return room; }
    public int getNights() { return nights; }
    public String getTimestamp() { return timestamp; }

    public double calculateTotal() {
        return room.calculatePrice(nights);
    }
}





package Hotelapp;

import java.util.ArrayList;
import java.util.List;

public class HotelManager {
    private List<Room> rooms = new ArrayList<>();
    private List<Booking> bookings = new ArrayList<>();

    public HotelManager() {
        rooms.add(new StandardRoom("101", 500000));
        rooms.add(new StandardRoom("102", 500000));
        rooms.add(new DeluxeRoom("201", 800000, true));
        rooms.add(new DeluxeRoom("202", 800000, false));
        rooms.add(new SuiteRoom("301", 1500000, 300000));
    }

    public List<Room> getRooms() { return rooms; }
    public List<Booking> getBookings() { return bookings; }

    public Room findRoom(String roomNumber) {
        for (Room r : rooms) {
            if (r.getRoomNumber().equalsIgnoreCase(roomNumber)) return r;
        }
        return null;
    }

    public boolean addRoom(Room room) {
        if (findRoom(room.getRoomNumber()) != null) return false;
        rooms.add(room);
        return true;
    }

    public void removeRoom(Room room) {
        rooms.remove(room);
    }

    public boolean bookRoom(String roomNumber, Customer customer, int nights) {
        Room r = findRoom(roomNumber);
        if (r != null && r.book()) {
            bookings.add(new Booking(customer, r, nights));
            return true;
        }
        return false;
    }

    public boolean checkOutRoom(String roomNumber) {
        Room r = findRoom(roomNumber);
        return r != null && r.checkOut();
    }

    public double getTotalRevenue() {
        double total = 0;
        for (Booking b : bookings) {
            total += b.calculateTotal();
        }
        return total;
    }

    public List<Room> filterRooms(String type) {
        if (type == null || type.equals("Tất cả")) return new ArrayList<>(rooms);
        List<Room> result = new ArrayList<>();
        for (Room r : rooms) {
            if (r.getRoomType().equals(type)) result.add(r);
        }
        return result;
    }
}





package Hotelapp;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class HotelApp extends JFrame {
    private final HotelManager manager = new HotelManager();

    private DefaultTableModel bookingRoomModel;
    private DefaultTableModel manageRoomModel;
    private DefaultTableModel historyModel;

    private JLabel lblTotalRooms, lblAvailable, lblOccupied, lblRevenue;
    private JComboBox<String> cboFilterType;

    public HotelApp() {
        setTitle("HỆ THỐNG QUẢN LÝ PHÒNG KHÁCH SẠN (OOP JAVA)");
        setSize(1100, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabbedPane.addTab("Đặt & Trả Phòng", createTabBooking());
        tabbedPane.addTab("Lịch Sử Đặt Phòng", createTabHistory());
        tabbedPane.addTab("Quản Lý Phòng", createTabManageRooms());

        add(tabbedPane);
        refreshAll();
    }

    private void styleTable(JTable table) {
        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JTableHeader header = table.getTableHeader();
        header.setDefaultRenderer((tbl, value, isSelected, hasFocus, row, col) -> {
            JLabel lbl = new JLabel(value == null ? "" : value.toString());
            lbl.setOpaque(true);
            lbl.setBackground(new Color(15, 30, 80)); // Màu nền tiêu đề (đổi mã RGB theo ý thích)
            lbl.setForeground(Color.WHITE);           // Màu chữ tiêu đề
            lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, Color.WHITE));
            return lbl;
    });
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 215, 225)),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblTitle.setForeground(new Color(100, 110, 125));
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        valueLabel.setForeground(accent);
        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createTabBooking() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel kpiPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        lblTotalRooms = new JLabel("0");
        lblAvailable = new JLabel("0");
        lblOccupied = new JLabel("0");
        lblRevenue = new JLabel("0 đ");
        kpiPanel.add(createKpiCard("TỔNG SỐ PHÒNG", lblTotalRooms, new Color(25, 100, 200)));
        kpiPanel.add(createKpiCard("PHÒNG TRỐNG", lblAvailable, new Color(35, 155, 86)));
        kpiPanel.add(createKpiCard("ĐANG THUÊ", lblOccupied, new Color(220, 120, 25)));
        kpiPanel.add(createKpiCard("TỔNG DOANH THU", lblRevenue, new Color(115, 55, 175)));
        root.add(kpiPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(8, 8));
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterPanel.add(new JLabel("Lọc theo loại phòng:"));
        cboFilterType = new JComboBox<>(new String[]{"Tất cả", "Standard", "Deluxe", "Suite"});
        cboFilterType.addActionListener(e -> refreshBookingTable());
        filterPanel.add(cboFilterType);
        centerPanel.add(filterPanel, BorderLayout.NORTH);

        bookingRoomModel = new DefaultTableModel(
                new String[]{"Mã Phòng", "Loại Phòng", "Giá Cơ Bản", "Chi Tiết", "Trạng Thái"}, 0
        ) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable tblBooking = new JTable(bookingRoomModel);
        styleTable(tblBooking);
        centerPanel.add(new JScrollPane(tblBooking), BorderLayout.CENTER);
        root.add(centerPanel, BorderLayout.CENTER);

        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setPreferredSize(new Dimension(280, 0));
        rightPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Thao tác đặt / trả phòng"),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        JTextField txtSelectedRoom = new JTextField();
        txtSelectedRoom.setEditable(false);
        JTextField txtCustomerName = new JTextField();
        JTextField txtPhone = new JTextField();
        JTextField txtNights = new JTextField("1");
        JButton btnBook = new JButton("Đặt phòng");
        JButton btnCheckOut = new JButton("Trả phòng");

        btnBook.setBackground(new Color(25, 100, 200));
        btnBook.setForeground(Color.WHITE);
        btnCheckOut.setBackground(new Color(200, 70, 60));
        btnCheckOut.setForeground(Color.WHITE);
        btnBook.setContentAreaFilled(false);
        btnBook.setOpaque(true);
        btnCheckOut.setContentAreaFilled(false);
        btnCheckOut.setOpaque(true);

        rightPanel.add(new JLabel("Phòng đang chọn:")); rightPanel.add(txtSelectedRoom);
        rightPanel.add(Box.createVerticalStrut(10));
        rightPanel.add(new JLabel("Tên khách hàng:")); rightPanel.add(txtCustomerName);
        rightPanel.add(Box.createVerticalStrut(10));
        rightPanel.add(new JLabel("Số điện thoại:")); rightPanel.add(txtPhone);
        rightPanel.add(Box.createVerticalStrut(10));
        rightPanel.add(new JLabel("Số đêm lưu trú:")); rightPanel.add(txtNights);
        rightPanel.add(Box.createVerticalStrut(18));

        JPanel actionBtns = new JPanel(new GridLayout(1, 2, 10, 0));
        actionBtns.add(btnBook);
        actionBtns.add(btnCheckOut);
        rightPanel.add(actionBtns);
        root.add(rightPanel, BorderLayout.EAST);

        tblBooking.getSelectionModel().addListSelectionListener(e -> {
            int row = tblBooking.getSelectedRow();
            if (row >= 0) {
                txtSelectedRoom.setText(bookingRoomModel.getValueAt(row, 0).toString());
            }
        });

        btnBook.addActionListener(e -> {
            String roomNum = txtSelectedRoom.getText().trim();
            String name = txtCustomerName.getText().trim();
            String phone = txtPhone.getText().trim();
            if (roomNum.isEmpty() || name.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn phòng và nhập đầy đủ tên, SĐT khách hàng!");
                return;
            }
            try {
                int nights = Integer.parseInt(txtNights.getText().trim());
                if (nights <= 0) throw new NumberFormatException();
                if (manager.bookRoom(roomNum, new Customer(name, phone), nights)) {
                    JOptionPane.showMessageDialog(this, "Đặt phòng " + roomNum + " thành công!");
                    txtCustomerName.setText("");
                    txtPhone.setText("");
                    txtNights.setText("1");
                    refreshAll();
                } else {
                    JOptionPane.showMessageDialog(this, "Phòng " + roomNum + " đang có khách thuê!");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Số đêm phải là số nguyên dương!");
            }
        });

        btnCheckOut.addActionListener(e -> {
            String roomNum = txtSelectedRoom.getText().trim();
            if (roomNum.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn phòng cần trả!");
                return;
            }
            if (manager.checkOutRoom(roomNum)) {
                JOptionPane.showMessageDialog(this, "Đã trả phòng " + roomNum + " thành công!");
                refreshAll();
            } else {
                JOptionPane.showMessageDialog(this, "Phòng này hiện đang trống!");
            }
        });

        return root;
    }

    private JPanel createTabHistory() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("LỊCH SỬ ĐẶT PHÒNG");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(new Color(15, 30, 80));
        root.add(title, BorderLayout.NORTH);

        historyModel = new DefaultTableModel(
                new String[]{"Mã Booking", "Khách Hàng", "SĐT", "Mã Phòng", "Loại Phòng", "Số Đêm", "Tổng Tiền", "Thời Gian"}, 0
        ) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable tblHistory = new JTable(historyModel);
        styleTable(tblHistory);
        root.add(new JScrollPane(tblHistory), BorderLayout.CENTER);
        return root;
    }

    private JPanel createTabManageRooms() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridLayout(2, 4, 12, 8));
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Thông tin phòng"),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        JTextField txtRoomNum = new JTextField();
        JComboBox<String> cboType = new JComboBox<>(new String[]{"Standard", "Deluxe", "Suite"});
        JTextField txtPrice = new JTextField();
        JTextField txtExtra = new JTextField();
        JCheckBox chkSeaView = new JCheckBox("View biển (Deluxe)");

        form.add(new JLabel("Mã phòng:")); form.add(txtRoomNum);
        form.add(new JLabel("Loại phòng:")); form.add(cboType);
        form.add(new JLabel("Giá cơ bản (đ):")); form.add(txtPrice);
        form.add(new JLabel("Phụ thu / Phí Suite:"));
        JPanel extraPanel = new JPanel(new BorderLayout(5, 0));
        extraPanel.add(txtExtra, BorderLayout.CENTER);
        extraPanel.add(chkSeaView, BorderLayout.EAST);
        form.add(extraPanel);
        root.add(form, BorderLayout.NORTH);

        manageRoomModel = new DefaultTableModel(
                new String[]{"Mã Phòng", "Loại Phòng", "Giá Cơ Bản", "Chi Tiết", "Trạng Thái"}, 0
        ) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable tblManage = new JTable(manageRoomModel);
        styleTable(tblManage);
        root.add(new JScrollPane(tblManage), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        JButton btnAdd = new JButton("Thêm phòng");
        JButton btnUpdate = new JButton("Cập nhật");
        JButton btnDelete = new JButton("Xóa phòng");
        JButton btnRefresh = new JButton("Làm mới");
        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnRefresh);
        root.add(btnPanel, BorderLayout.SOUTH);

        tblManage.getSelectionModel().addListSelectionListener(e -> {
            int row = tblManage.getSelectedRow();
            if (row >= 0) {
                Room r = manager.getRooms().get(row);
                txtRoomNum.setText(r.getRoomNumber());
                txtPrice.setText(String.valueOf((long) r.getBasePrice()));
                cboType.setSelectedItem(r.getRoomType());
                if (r instanceof DeluxeRoom) {
                    chkSeaView.setSelected(((DeluxeRoom) r).isHasSeaView());
                    txtExtra.setText("");
                } else if (r instanceof SuiteRoom) {
                    txtExtra.setText(String.valueOf((long) ((SuiteRoom) r).getServiceFee()));
                    chkSeaView.setSelected(false);
                } else {
                    txtExtra.setText("");
                    chkSeaView.setSelected(false);
                }
            }
        });

        btnAdd.addActionListener(e -> {
            try {
                String num = txtRoomNum.getText().trim();
                double price = Double.parseDouble(txtPrice.getText().trim());
                if (num.isEmpty()) throw new IllegalArgumentException("Mã phòng không được để trống!");
                String type = (String) cboType.getSelectedItem();
                Room newRoom;
                if ("Standard".equals(type)) {
                    newRoom = new StandardRoom(num, price);
                } else if ("Deluxe".equals(type)) {
                    newRoom = new DeluxeRoom(num, price, chkSeaView.isSelected());
                } else {
                    double fee = txtExtra.getText().trim().isEmpty() ? 0 : Double.parseDouble(txtExtra.getText().trim());
                    newRoom = new SuiteRoom(num, price, fee);
                }
                if (manager.addRoom(newRoom)) {
                    refreshAll();
                    JOptionPane.showMessageDialog(this, "Thêm phòng thành công!");
                } else {
                    JOptionPane.showMessageDialog(this, "Mã phòng đã tồn tại!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Dữ liệu không hợp lệ: " + ex.getMessage());
            }
        });

        btnUpdate.addActionListener(e -> {
            String num = txtRoomNum.getText().trim();
            Room r = manager.findRoom(num);
            if (r == null) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy phòng " + num + " để cập nhật!");
                return;
            }
            try {
                r.setBasePrice(Double.parseDouble(txtPrice.getText().trim()));
                if (r instanceof DeluxeRoom) {
                    ((DeluxeRoom) r).setHasSeaView(chkSeaView.isSelected());
                } else if (r instanceof SuiteRoom && !txtExtra.getText().trim().isEmpty()) {
                    ((SuiteRoom) r).setServiceFee(Double.parseDouble(txtExtra.getText().trim()));
                }
                refreshAll();
                JOptionPane.showMessageDialog(this, "Cập nhật phòng thành công!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Giá hoặc phí phải là số!");
            }
        });

        btnDelete.addActionListener(e -> {
            int row = tblManage.getSelectedRow();
            if (row >= 0) {
                Room r = manager.getRooms().get(row);
                manager.removeRoom(r);
                refreshAll();
            } else {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn phòng cần xóa!");
            }
        });

        btnRefresh.addActionListener(e -> {
            txtRoomNum.setText("");
            txtPrice.setText("");
            txtExtra.setText("");
            chkSeaView.setSelected(false);
            tblManage.clearSelection();
            refreshAll();
        });

        return root;
    }

    private void refreshBookingTable() {
        bookingRoomModel.setRowCount(0);
        String selectedType = (String) cboFilterType.getSelectedItem();
        for (Room r : manager.filterRooms(selectedType)) {
            bookingRoomModel.addRow(new Object[]{
                    r.getRoomNumber(),
                    r.getRoomType(),
                    String.format("%,.0f đ", r.getBasePrice()),
                    r.getDetails(),
                    r.isAvailable() ? "Trống" : "Đang thuê"
            });
        }
    }

    private void refreshAll() {
        refreshBookingTable();

        manageRoomModel.setRowCount(0);
        int avail = 0, occ = 0;
        for (Room r : manager.getRooms()) {
            if (r.isAvailable()) avail++; else occ++;
            manageRoomModel.addRow(new Object[]{
                    r.getRoomNumber(),
                    r.getRoomType(),
                    String.format("%,.0f đ", r.getBasePrice()),
                    r.getDetails(),
                    r.isAvailable() ? "Trống" : "Đang thuê"
            });
        }

        historyModel.setRowCount(0);
        for (Booking b : manager.getBookings()) {
            historyModel.addRow(new Object[]{
                    b.getBookingId(),
                    b.getCustomer().getName(),
                    b.getCustomer().getPhone(),
                    b.getRoom().getRoomNumber(),
                    b.getRoom().getRoomType(),
                    b.getNights(),
                    String.format("%,.0f đ", b.calculateTotal()),
                    b.getTimestamp()
            });
        }

        lblTotalRooms.setText(String.valueOf(manager.getRooms().size()));
        lblAvailable.setText(String.valueOf(avail));
        lblOccupied.setText(String.valueOf(occ));
        lblRevenue.setText(String.format("%,.0f đ", manager.getTotalRevenue()));
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new HotelApp().setVisible(true));
    }
}
