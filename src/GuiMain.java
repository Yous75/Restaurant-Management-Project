import model.Datastore;
import model.order.*;
import model.menu.MenuDish;

import controller.OrderController;
import model.reports.DailyReportStrategy;
import model.reports.ReportData;
import model.reports.ReportManager;
import model.payment.CardPayment;
import model.payment.CashPayment;
import model.payment.Payment;
import model.payment.PaymentModel;
import model.payment.PaymentResult;
import model.payment.PaymentStatus;
import model.payment.PaymentStrategy;
import model.customer.*;
import model.table.*;
import model.delivery.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

// Swing GUI run it instead of Main

public class GuiMain {


    static boolean silent = false;   // tests
    static String last = "";         //used by the tests so i will remove them before submitting

    static void msg(Component p, String text, boolean error) {
        last = text;
        if (!silent) {
            JOptionPane.showMessageDialog(p, text, error ? "Error" : "Information",
                    error ? JOptionPane.ERROR_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
        }
    }

    static int num(String text, String what) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(what + " must be a whole number.");
        }
    }

    static boolean confirm(Component p, String text) {
        return silent || JOptionPane.showConfirmDialog(p, text, "Confirm", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    static DefaultTableModel grid(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    static final Color BG = new Color(0xF7F2EA), CARD = Color.WHITE, SIDE = new Color(0x2B2118), ACCENT = new Color(0xDA291C),
            TEXT = new Color(0x2B2118), MUTED = new Color(0x8A7F73), LINE = new Color(0xE6DED2),
            GREEN = new Color(0x3E8E5A), RED = new Color(0xC0392B), AMBER = new Color(0xD99A2B), BLUE = new Color(0x3C7BB5);
    static Font font = new Font("SansSerif", Font.PLAIN, 13);

    static Font font(int style, float size) { return font.deriveFont(style, size); }

    static void theme() {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch (Exception ignored) { }
        java.util.Set<String> fams = new java.util.HashSet<>(java.util.Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String f : new String[]{"Segoe UI", "Inter", "Helvetica Neue", "Open Sans", "Ubuntu"})
            if (fams.contains(f)) { font = new Font(f, Font.PLAIN, 13); break; }
        for (String k : new String[]{"Label", "TextField", "ComboBox", "CheckBox", "RadioButton", "Spinner", "Table", "TableHeader", "OptionPane.messageFont", "OptionPane.buttonFont"})
            UIManager.put(k + (k.startsWith("Option") ? "" : ".font"), font);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("CheckBox.foreground", TEXT);
        UIManager.put("RadioButton.foreground", TEXT);
        UIManager.put("Panel.background", BG);
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("ScrollBar.width", 10);
    }


    @SuppressWarnings("serial")
    static class Btn extends JButton {
        final Color base;
        final boolean plain;
        boolean hover;

        Btn(String text, Color base, boolean plain) {
            super(text);
            this.base = base;
            this.plain = plain;
            setContentAreaFilled(false); setBorderPainted(false); setFocusPainted(false); setOpaque(false);
            setFont(font(Font.BOLD, 12.5f));
            setForeground(plain ? TEXT : Color.WHITE);
            setBorder(new EmptyBorder(9, 16, 9, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = plain ? (hover ? new Color(0xF1E9DD) : CARD) : (hover ? base.darker() : base);
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            if (plain) { g2.setColor(LINE); g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12); }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    @SuppressWarnings("serial")
    static class Card extends JPanel {
        Card(LayoutManager lm) { super(lm); setOpaque(false); setBorder(new EmptyBorder(12, 14, 12, 14)); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(CARD); g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.setColor(LINE); g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.dispose();
        }
    }

    static Color pill(String s) {
        s = s.toLowerCase();
        if (s.equals("available") || s.equals("paid") || s.equals("served") || s.equals("ready")) return GREEN;
        if (s.equals("occupied") || s.equals("preparing") || s.equals("new")) return AMBER;
        if (s.equals("reserved") || s.equals("refunded")) return BLUE;
        if (s.equals("cancelled")) return RED;
        return MUTED;
    }

    @SuppressWarnings("serial")
    static JTable tableOf(DefaultTableModel m, String name) {
        JTable t = new JTable(m) {
            @Override public Component prepareRenderer(javax.swing.table.TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (c instanceof JComponent && !(c instanceof JLabel && "pill".equals(((JLabel) c).getName())))
                    c.setBackground(isRowSelected(row) ? new Color(0xFFE9A8) : (row % 2 == 0 ? CARD : new Color(0xFCFAF6)));
                if (!(c instanceof JLabel && "pill".equals(c.getName()))) c.setForeground(TEXT);
                return c;
            }
        };
        t.setName(name);
        t.setRowHeight(34);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setAutoCreateRowSorter(true);
        DefaultTableCellRenderer cell = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, sel, false, r, c);
                l.setBorder(new EmptyBorder(0, 12, 0, 8));
                l.setHorizontalAlignment(SwingConstants.LEFT);
                return l;
            }
        };
        t.setDefaultRenderer(Object.class, cell);
        t.setDefaultRenderer(Integer.class, cell);
        for (int i = 0; i < t.getColumnCount(); i++)
            if (t.getColumnName(i).equals("Status"))
                t.getColumnModel().getColumn(i).setCellRenderer(new DefaultTableCellRenderer() {
                    @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int r, int c) {
                        JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, sel, foc, r, c);
                        l.setName("pill");
                        l.setOpaque(true);
                        l.setBackground(sel ? new Color(0xFFE9A8) : (r % 2 == 0 ? CARD : new Color(0xFCFAF6)));
                        l.setForeground(pill(String.valueOf(v)));
                        l.setFont(font(Font.BOLD, 12f));
                        l.setBorder(new EmptyBorder(0, 12, 0, 8));
                        l.setHorizontalAlignment(SwingConstants.LEFT);
                        l.setText("\u25CF  " + v);
                        return l;
                    }
                });
        javax.swing.table.JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(0, 36));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, false, false, r, c);
                l.setBackground(new Color(0xF1E9DD)); l.setForeground(MUTED); l.setOpaque(true);
                l.setFont(font(Font.BOLD, 11.5f));
                l.setBorder(new EmptyBorder(0, 12, 0, 8));
                l.setHorizontalAlignment(SwingConstants.LEFT);
                return l;
            }
        });
        return t;
    }

    static JScrollPane scroll(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(new LineBorder(LINE, 1, true));
        sp.getViewport().setBackground(CARD);
        return sp;
    }

    static JTextField field(String name, int cols) {
        JTextField f = new JTextField(cols);
        f.setName(name);
        f.setBorder(javax.swing.BorderFactory.createCompoundBorder(new LineBorder(LINE, 1, true), new EmptyBorder(6, 8, 6, 8)));
        f.setBackground(CARD);
        f.setCaretColor(ACCENT);
        return f;
    }

    @SuppressWarnings("serial")
    static <T> JComboBox<T> flat(JComboBox<T> c) {
        c.setUI(new BasicComboBoxUI() {
            @Override protected JButton createArrowButton() {
                JButton b = new JButton() {
                    @Override public void paint(Graphics g) {
                        g.setColor(CARD); g.fillRect(0, 0, getWidth(), getHeight());
                        g.setColor(MUTED);
                        int cx = getWidth() / 2, cy = getHeight() / 2;
                        g.fillPolygon(new int[]{cx - 4, cx + 4, cx}, new int[]{cy - 2, cy - 2, cy + 3}, 3);
                    }
                };
                b.setBorder(BorderFactory.createEmptyBorder());
                return b;
            }
        });
        c.setBackground(CARD);
        c.setBorder(new LineBorder(LINE, 1, true));
        c.setPreferredSize(new Dimension(Math.max(c.getPreferredSize().width, 110), 32));
        return c;
    }

    static <T extends AbstractButton> T plainButton(T b) { b.setOpaque(false); b.setFocusPainted(false); b.setForeground(TEXT); return b; }

    static JButton button(String text, String name, Runnable action, Component parent) {
        String t = text.toLowerCase();
        boolean danger = t.contains("delete") || t.contains("cancel") || t.contains("refund") || t.contains("remove");
        boolean primary = t.startsWith("add") || t.startsWith("create") || t.equals("pay");
        JButton b = new Btn(text, danger ? new Color(0x3B3B3B) : ACCENT, !danger && !primary);
        b.setName(name);
        b.addActionListener(e -> {
            try {
                action.run();
            } catch (IllegalArgumentException | IllegalStateException ex) {
                msg(parent, ex.getMessage(), true);
            }
        });
        return b;
    }

    static JPanel row(Component... items) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        p.setOpaque(false);
        for (Component c : items) {
            if (c instanceof JLabel && !"x".equals(c.getName())) { c.setForeground(MUTED); c.setFont(font(Font.BOLD, 12f)); }
            p.add(c);
        }
        return p;
    }

    static JComponent card(JComponent inner) {
        Card c = new Card(new BorderLayout());
        inner.setOpaque(false);
        c.add(inner);
        return c;
    }

    @SuppressWarnings("serial")
    static abstract class Screen extends JPanel {
        Screen() { super(new BorderLayout(0, 12)); setOpaque(false); }
        abstract void refresh();
    }


    @SuppressWarnings("serial")
    static class CustomerScreen extends Screen {
        final CustomerModel model;
        final DefaultTableModel rows = grid("ID", "Name", "Address", "Phone");
        final JTable table = tableOf(rows, "customerTable");
        final JTextField id = field("cId", 5), name = field("cName", 12), address = field("cAddress", 14), phone = field("cPhone", 10);

        CustomerScreen(CustomerModel model) {
            this.model = model;
            add(scroll(table), BorderLayout.CENTER);
            JPanel form = new JPanel(new GridLayout(0, 1));
            form.add(row(new JLabel("ID"), id, new JLabel("Name"), name, new JLabel("Address"), address, new JLabel("Phone"), phone));
            form.add(row(
                    button("Add", "cAdd", this::add, this),
                    button("Update selected", "cUpdate", this::update, this),
                    button("Delete selected", "cDelete", this::delete, this),
                    button("Clear", "cClear", this::clear, this)));
            add(card(form), BorderLayout.SOUTH);
            table.getSelectionModel().addListSelectionListener(e -> {
                int r = table.getSelectedRow();
                if (r >= 0 && !e.getValueIsAdjusting()) {
                    int m = table.convertRowIndexToModel(r);
                    id.setText(rows.getValueAt(m, 0).toString());
                    name.setText(rows.getValueAt(m, 1).toString());
                    address.setText(rows.getValueAt(m, 2).toString());
                    phone.setText(rows.getValueAt(m, 3).toString());
                }
            });
            refresh();
        }

        int selectedId() {
            int r = table.getSelectedRow();
            if (r < 0) throw new IllegalArgumentException("Select a customer in the list first.");
            return (Integer) rows.getValueAt(table.convertRowIndexToModel(r), 0);
        }

        void add() {
            String n = name.getText().trim();
            if (n.isEmpty()) throw new IllegalArgumentException("Name cannot be empty.");
            if (!model.addCustomer(new Customer(num(id.getText(), "ID"), n, address.getText().trim(), phone.getText().trim())))
                throw new IllegalArgumentException("A customer with this ID already exists.");
            clear();
            refresh();
        }

        void update() {
            int old = selectedId();
            if (!model.updateCustomer(old, num(id.getText(), "ID"), phone.getText().trim(),
                    name.getText().trim(), address.getText().trim()))
                throw new IllegalArgumentException("Update failed (the new ID is already used).");
            refresh();
        }

        void delete() {
            int old = selectedId();
            if (confirm(this, "Delete customer #" + old + "?")) {
                model.deleteCustomer(old);
                clear();
                refresh();
            }
        }

        void clear() { id.setText(""); name.setText(""); address.setText(""); phone.setText(""); table.clearSelection(); }

        @Override void refresh() {
            rows.setRowCount(0);
            for (Customer c : model.getAllCustomers())
                rows.addRow(new Object[]{c.getCustomerid(), c.getName(), c.getAddress(), c.getphone()});
        }
    }

    @SuppressWarnings("serial")
    static class TableScreen extends Screen {
        final TableModel model;
        final DefaultTableModel rows = grid("ID", "Capacity", "Location", "Status");
        final JTable table = tableOf(rows, "tableTable");
        final JTextField id = field("tId", 5), capacity = field("tCapacity", 5), location = field("tLocation", 12);
        final JComboBox<TableStatus> status = flat(new JComboBox<>(TableStatus.values()));

        TableScreen(TableModel model) {
            this.model = model;
            status.setName("tStatus");
            add(scroll(table), BorderLayout.CENTER);
            JPanel form = new JPanel(new GridLayout(0, 1));
            form.add(row(new JLabel("ID"), id, new JLabel("Capacity"), capacity, new JLabel("Location"), location, new JLabel("Status"), status));
            form.add(row(
                    button("Add", "tAdd", this::add, this),
                    button("Update selected", "tUpdate", this::update, this),
                    button("Set status of selected", "tSetStatus", this::setStatus, this),
                    button("Delete selected", "tDelete", this::delete, this)));
            add(card(form), BorderLayout.SOUTH);
            table.getSelectionModel().addListSelectionListener(e -> {
                int r = table.getSelectedRow();
                if (r >= 0 && !e.getValueIsAdjusting()) {
                    int m = table.convertRowIndexToModel(r);
                    id.setText(rows.getValueAt(m, 0).toString());
                    capacity.setText(rows.getValueAt(m, 1).toString());
                    location.setText(rows.getValueAt(m, 2).toString());
                    status.setSelectedItem(rows.getValueAt(m, 3));
                }
            });
            refresh();
        }

        int selectedId() {
            int r = table.getSelectedRow();
            if (r < 0) throw new IllegalArgumentException("Select a table in the list first.");
            return (Integer) rows.getValueAt(table.convertRowIndexToModel(r), 0);
        }

        void add() {
            int cap = num(capacity.getText(), "Capacity");
            if (cap <= 0) throw new IllegalArgumentException("Capacity must be above 0.");
            if (!model.addTable(new Table(num(id.getText(), "ID"), cap, location.getText().trim())))
                throw new IllegalArgumentException("A table with this ID already exists.");
            refresh();
        }

        void update() {
            int old = selectedId();
            if (!model.updateTable(old, num(id.getText(), "ID"), num(capacity.getText(), "Capacity"),
                    location.getText().trim(), (TableStatus) status.getSelectedItem()))
                throw new IllegalArgumentException("Update failed (the new ID is already used).");
            refresh();
        }

        void setStatus() { model.changeTableStatus(selectedId(), (TableStatus) status.getSelectedItem()); }

        void delete() {
            int old = selectedId();
            if (confirm(this, "Delete table #" + old + "?")) {
                model.deleteTable(old);
                refresh();
            }
        }

        @Override void refresh() {
            rows.setRowCount(0);
            for (Table t : model.getAllTables())
                rows.addRow(new Object[]{t.getTableId(), t.getCapacity(), t.getLocation(), t.getStatus()});
        }
    }

    @SuppressWarnings("serial")
    static class OrderScreen extends Screen {
        final OrderController controller;
        final CustomerModel customers;
        final TableModel tables;
        final DefaultTableModel orderRows = grid("Order", "Type", "Table / Customer", "Status", "Total (DZD)");
        final DefaultTableModel lineRows = grid("#", "Dish", "Qty", "Subtotal (DZD)");
        final JTable orderTable = tableOf(orderRows, "orderTable");
        final JTable lineTable = tableOf(lineRows, "lineTable");
        final JComboBox<String> type = flat(new JComboBox<>(OrderType.values()));
        final JTextField reference = field("oRef", 5);
        final JCheckBox happy = plainButton(new JCheckBox("Happy hour"));
        final JComboBox<String> dish = flat(new JComboBox<>());
        final JSpinner qty = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
        final JLabel info = new JLabel(" ");

        OrderScreen(OrderController controller, CustomerModel customers, TableModel tables) {
            this.controller = controller;
            this.customers = customers;
            this.tables = tables;
            type.setName("oType");
            happy.setName("oHappy");
            dish.setName("oDish");
            dish.setPreferredSize(new Dimension(230, 32));
            qty.setName("oQty");
            info.setName("oInfo");
            info.setPreferredSize(new Dimension(520, 24));
            for (MenuDish m : controller.menuItems()) dish.addItem(m.getname() + " - " + m.getprice_dish() + " DZD");

            JPanel top = new JPanel(new GridLayout(0, 1));
            top.add(row(new JLabel("New order:"), type, new JLabel("Table / Customer ID"), reference, happy,
                    button("Create order", "oCreate", this::create, this)));
            add(card(top), BorderLayout.NORTH);

            JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scroll(orderTable), scroll(lineTable));
            split.setResizeWeight(0.55); split.setBorder(null); split.setOpaque(false); split.setDividerSize(10);
            add(split, BorderLayout.CENTER);

            JPanel bottom = new JPanel(new GridLayout(0, 1));
            bottom.add(row(new JLabel("Dish"), dish, new JLabel("Qty"), qty,
                    button("Add dish", "oAddDish", this::addDish, this),
                    button("Remove selected line", "oRemoveLine", this::removeLine, this)));
            bottom.add(row(
                    button("Next status", "oNext", this::next, this),
                    button("Cancel order", "oCancel", this::cancel, this), info));
            add(card(bottom), BorderLayout.SOUTH);

            orderTable.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) showLines(); });
            refresh();
        }

        Order selected() {
            int r = orderTable.getSelectedRow();
            if (r < 0) throw new IllegalArgumentException("Select an order in the list first.");
            int id = (Integer) orderRows.getValueAt(orderTable.convertRowIndexToModel(r), 0);
            for (Order o : controller.orders()) if (o.getId() == id) return o;
            throw new IllegalArgumentException("Order not found.");
        }

        void create() {
            String t = (String) type.getSelectedItem();
            int ref = num(reference.getText(), t.equals(OrderType.DINE_IN) ? "Table number" : "Customer ID");
            if (t.equals(OrderType.DINE_IN) && tables.findTableById(ref) == null)
                throw new IllegalArgumentException("Table " + ref + " does not exist.");
            if (!t.equals(OrderType.DINE_IN) && customers.findCustomerById(ref) == null)
                throw new IllegalArgumentException("Customer " + ref + " does not exist.");
            Order o = controller.create(t, ref, happy.isSelected());
            refresh();
            select(o.getId());
        }

        void addDish() {
            Order o = selected();
            controller.addItem(o.getId(), dish.getSelectedIndex() + 1, (Integer) qty.getValue());
            refresh();
            select(o.getId());
        }

        void removeLine() {
            Order o = selected();
            int r = lineTable.getSelectedRow();
            if (r < 0) throw new IllegalArgumentException("Select a dish line first.");
            controller.removeLine(o.getId(), (Integer) lineRows.getValueAt(lineTable.convertRowIndexToModel(r), 0));
            refresh();
            select(o.getId());
        }

        void next() {
            Order o = selected();
            String s = o.getStatus();
            String n;
            if (s.equals(OrderStatus.NEW)) n = OrderStatus.PREPARING;
            else if (s.equals(OrderStatus.PREPARING)) n = OrderStatus.READY;
            else if (s.equals(OrderStatus.READY)) {
                if (o.getType().equals(OrderType.DELIVERY))
                    throw new IllegalStateException("Delivery orders continue in the Delivery tab.");
                n = OrderStatus.SERVED;
            }
            else if (s.equals(OrderStatus.SERVED))
                throw new IllegalStateException("A served order is paid in the Payment tab.");
            else throw new IllegalStateException("This order is " + s + ", nothing more to do.");
            controller.changeStatus(o.getId(), n);
            refresh();
            select(o.getId());
        }

        void cancel() {
            Order o = selected();
            if (confirm(this, "Cancel order #" + o.getId() + "?")) {
                controller.changeStatus(o.getId(), OrderStatus.CANCELLED);
                refresh();
                select(o.getId());
            }
        }

        void select(int orderId) {
            for (int i = 0; i < orderRows.getRowCount(); i++)
                if ((Integer) orderRows.getValueAt(i, 0) == orderId) {
                    int v = orderTable.convertRowIndexToView(i);
                    orderTable.setRowSelectionInterval(v, v);
                }
        }

        void showLines() {
            lineRows.setRowCount(0);
            int r = orderTable.getSelectedRow();
            if (r < 0) { info.setText(" "); return; }
            Order o = selected();
            int i = 1;
            for (OrderLine l : o.getLines())
                lineRows.addRow(new Object[]{i++, l.getItem().getname(), l.getQuantity(), l.getSubtotal()});
            info.setText("Order #" + o.getId() + " is " + o.getStatus() + " - total " + o.getTotal() + " DZD");
        }

        @Override void refresh() {
            int keep = -1;
            if (orderTable.getSelectedRow() >= 0) keep = selected().getId();
            orderRows.setRowCount(0);
            for (Order o : controller.orders())
                orderRows.addRow(new Object[]{o.getId(), o.getType(), o.getReferenceId(), o.getStatus(), o.getTotal()});
            if (keep >= 0) select(keep);
            showLines();
        }
    }

    @SuppressWarnings("serial")
    static class DeliveryScreen extends Screen {
        final DeliveryModel model;
        final DefaultTableModel deliveryRows = grid("Delivery", "Order", "Customer", "Address", "Delivery person", "Status");
        final DefaultTableModel personRows = grid("ID", "Name", "Phone", "Availability");
        final JTable deliveryTable = tableOf(deliveryRows, "deliveryTable");
        final JTable personTable = tableOf(personRows, "deliveryPeopleTable");
        final JTextField personId = field("dPersonId", 6);
        final JComboBox<DeliveryStatus> status = flat(new JComboBox<>(DeliveryStatus.values()));
        final JLabel info = new JLabel("Select a delivery to assign a person or update its status.");

        DeliveryScreen(DeliveryModel model) {
            this.model = model;
            status.setName("dStatus");
            JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                    card(scroll(deliveryTable)), card(scroll(personTable)));
            split.setResizeWeight(0.65);
            split.setBorder(null);
            split.setOpaque(false);
            split.setDividerSize(10);
            add(split, BorderLayout.CENTER);

            JPanel controls = new JPanel(new GridLayout(0, 1));
            controls.add(row(new JLabel("Delivery person ID"), personId,
                    button("Assign person", "dAssign", this::assign, this),
                    new JLabel("New status"), status,
                    button("Update status", "dUpdateStatus", this::updateStatus, this)));
            controls.add(row(info));
            add(card(controls), BorderLayout.SOUTH);
            refresh();
        }

        int selectedDeliveryId() {
            int r = deliveryTable.getSelectedRow();
            if (r < 0) throw new IllegalArgumentException("Select a delivery first.");
            return (Integer) deliveryRows.getValueAt(deliveryTable.convertRowIndexToModel(r), 0);
        }

        void assign() {
            int deliveryId = selectedDeliveryId();
            int id = num(personId.getText(), "Delivery person ID");
            if (!model.assignDeliveryPerson(deliveryId, id))
                throw new IllegalArgumentException("Assignment failed. Check the IDs, delivery status and person's availability.");
            info.setText("Delivery person assigned successfully.");
            refresh();
        }

        void updateStatus() {
            int deliveryId = selectedDeliveryId();
            DeliveryStatus newStatus = (DeliveryStatus) status.getSelectedItem();
            if (!model.changeDeliveryStatus(deliveryId, newStatus))
                throw new IllegalArgumentException("This status change is not allowed from the delivery's current status.");
            info.setText("Delivery status updated successfully.");
            refresh();
        }

        @Override void refresh() {
            deliveryRows.setRowCount(0);
            for (Delivery d : model.getAllDeliveries()) {
                String person = d.getDeliveryPerson() == null ? "Not assigned" : d.getDeliveryPerson().getName();
                deliveryRows.addRow(new Object[]{d.getDeliveryId(), d.getOrder().getId(),
                        d.getCustomer().getName(), d.getCustomer().getAddress(), person, d.getStatus()});
            }
            personRows.setRowCount(0);
            for (DeliveryPerson person : model.getAllDeliveryPeople())
                personRows.addRow(new Object[]{person.getId(), person.getName(), person.getPhone(),
                        person.isAvailable() ? "Available" : "Busy"});
        }
    }

    @SuppressWarnings("serial")
    static class PaymentScreen extends Screen {
        final PaymentModel model;
        final Function<Integer, String> namer;
        final DefaultTableModel rows = grid("Payment", "Order", "Client", "Method", "Amount (DZD)", "Status", "Date");
        final JTable table = tableOf(rows, "paymentTable");
        final JComboBox<Order> orders = flat(new JComboBox<>());
        final JLabel total = new JLabel("Total: -");
        final JLabel revenue = new JLabel("Revenue: 0 DZD");
        final JRadioButton cash = plainButton(new JRadioButton("Cash", true)), card = plainButton(new JRadioButton("Card"));
        final JLabel inputLabel = new JLabel("Cash given (DZD)");
        final JTextField input = field("pInput", 16);
        final JLabel receipt = new JLabel(" ");

        PaymentScreen(PaymentModel model, Function<Integer, String> namer) {
            this.model = model;
            this.namer = namer;
            orders.setName("pOrders");
            orders.setPreferredSize(new Dimension(320, 32));
            cash.setName("pCash"); card.setName("pCard");
            total.setName("pTotal"); revenue.setName("pRevenue"); receipt.setName("pReceipt");
            receipt.setPreferredSize(new Dimension(700, 24));
            orders.setRenderer(new DefaultListCellRenderer() {
                @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                    Order o = (Order) v;
                    String text = o == null ? "(no served order)" : "Order #" + o.getId() + " - " + who(o) + " - " + o.getTotal() + " DZD";
                    return super.getListCellRendererComponent(l, text, i, s, f);
                }
            });
            ButtonGroup g = new ButtonGroup();
            g.add(cash); g.add(card);
            cash.addActionListener(e -> inputLabel.setText("Cash given (DZD)"));
            card.addActionListener(e -> inputLabel.setText("Card number (16 digits)"));
            orders.addActionListener(e -> updateTotal());

            JPanel top = new JPanel(new GridLayout(0, 1));
            top.add(row(new JLabel("Served order:"), orders, total));
            top.add(row(new JLabel("Method:"), cash, card, inputLabel, input,
                    button("Pay", "pPay", this::pay, this)));
            top.add(row(receipt));
            add(card(top), BorderLayout.NORTH);
            add(scroll(table), BorderLayout.CENTER);
            revenue.setPreferredSize(new Dimension(260, 24)); revenue.setFont(font(Font.BOLD, 15f)); revenue.setForeground(GREEN);
            add(card(row(button("Refund selected", "pRefund", this::refund, this), revenue)), BorderLayout.SOUTH);

            model.addObserver(p -> refresh());   // Observer: the screen reacts to every payment change
            refresh();
        }

        String who(Order o) {
            return o.getType().equals(OrderType.DINE_IN) ? "Table " + o.getReferenceId() : namer.apply(o.getReferenceId());
        }

        String whoPaid(Payment p) {
            return p.getTableId() != 0 ? "Table " + p.getTableId() : namer.apply(p.getCustomerid());
        }

        void updateTotal() {
            Order o = (Order) orders.getSelectedItem();
            total.setText(o == null ? "Total: -" : "Total: " + o.getTotal() + " DZD");
        }

        void pay() {
            Order o = (Order) orders.getSelectedItem();
            if (o == null) throw new IllegalArgumentException("There is no served order to pay.");
            String text = input.getText().trim();
            PaymentStrategy s;
            if (cash.isSelected()) s = new CashPayment(num(text, "Cash given"));
            else s = new CardPayment(text);
            model.setStrategy(s);
            PaymentResult r = model.pay(o);
            if (!r.isSuccess()) throw new IllegalArgumentException(r.getMessage());
            Payment p = model.getLastPayment();
            String t = "Payment #" + p.getPaymentId() + " - " + whoPaid(p) + " - " + p.getAmount() + " DZD by "
                    + p.getMethod() + (r.getChange() > 0 ? " - change " + r.getChange() + " DZD" : "");
            receipt.setText(t);
            input.setText("");
            msg(this, "Payment accepted.\n" + t, false);
        }

        void refund() {
            int r = table.getSelectedRow();
            if (r < 0) throw new IllegalArgumentException("Select a payment in the list first.");
            int id = (Integer) rows.getValueAt(table.convertRowIndexToModel(r), 0);
            if (!confirm(this, "Refund payment #" + id + "?")) return;
            if (model.refund(id) == null) throw new IllegalArgumentException("This payment cannot be refunded.");
        }

        @Override void refresh() {
            Order keep = (Order) orders.getSelectedItem();
            orders.removeAllItems();
            List<Order> served = new ArrayList<>();
            for (Order o : model.getServedOrders()) served.add(o);
            for (Order o : served) orders.addItem(o);
            if (keep != null && served.contains(keep)) orders.setSelectedItem(keep);
            updateTotal();
            rows.setRowCount(0);
            for (Payment p : model.getAllPayments())
                rows.addRow(new Object[]{p.getPaymentId(), p.getOrderId(), whoPaid(p), p.getMethod(), p.getAmount(),
                        p.getStatus(), p.getDate().format(DateTimeFormatter.ofPattern("dd/MM HH:mm"))});
            revenue.setText("Revenue: " + model.totalRevenue() + " DZD");
        }
    }

    @SuppressWarnings("serial")
    static class ReportScreen extends Screen {
        final DefaultTableModel rows = grid("Indicator", "Value");

        ReportScreen() {
            setLayout(new BorderLayout(0, 12));
            setOpaque(false);
            add(scroll(tableOf(rows, "reports")), BorderLayout.CENTER);
            refresh();
        }

        @Override void refresh() {
            ReportManager manager = ReportManager.getInstance();
            manager.setStrategy(new DailyReportStrategy());
            ReportData data = manager.generateReport();
            rows.setRowCount(0);
            rows.addRow(new Object[]{"Revenue today", data.getChiffreAffairesTotal() + " DZD"});
            rows.addRow(new Object[]{"Paid orders today", data.getNombreCommandes()});
        }
    }

    static JFrame build(CustomerModel customerModel, TableModel tableModel, OrderController orderController,
                        PaymentModel paymentModel, DeliveryModel deliveryModel, Nav[] navOut) {
        theme();
        CustomerScreen customers = new CustomerScreen(customerModel);
        TableScreen tables = new TableScreen(tableModel);
        tableModel.addObserver((t, n, o) -> tables.refresh());
        orderController.register(order -> {
            if (order.getType().equals(OrderType.DINE_IN) && order.getStatus().equals(OrderStatus.PREPARING))
                tableModel.changeTableStatus(order.getReferenceId(), TableStatus.OCCUPIED);
        });
        paymentModel.addObserver(p -> {
            if (p.getStatus() == PaymentStatus.PAID && p.getTableId() != 0)
                tableModel.changeTableStatus(p.getTableId(), TableStatus.AVAILABLE);
        });

        OrderScreen orders = new OrderScreen(orderController, customerModel, tableModel);
        Function<Integer, String> namer = id -> {
            Customer c = customerModel.findCustomerById(id);
            return c == null ? "Customer #" + id : c.getName();
        };
        PaymentScreen payments = new PaymentScreen(paymentModel, namer);
        DeliveryScreen deliveries = new DeliveryScreen(deliveryModel);
        orderController.register(order -> {
            if (order.getType().equals(OrderType.DELIVERY) && order.getStatus().equals(OrderStatus.READY))
                deliveries.refresh();
        });


        String[] titles = {"Customers", "Tables", "Orders", "Payment", "Delivery", "Reports"};
        String[] subs = {"Guests and their contact details", "Floor plan and table status",
                "Take orders and follow them to the kitchen", "Cash and card payments",
                "Manage deliveries, assign delivery people and update delivery status",
                "Today's sales"};
        Screen[] screens = {customers, tables, orders, payments, deliveries, new ReportScreen()};
        CardLayout cards = new CardLayout();
        JPanel pages = new JPanel(cards);
        pages.setOpaque(false);
        JLabel title = new JLabel(), sub = new JLabel();
        title.setFont(font(Font.BOLD, 24f)); title.setForeground(TEXT);
        sub.setFont(font(Font.PLAIN, 13f)); sub.setForeground(MUTED);
        JPanel head = new JPanel(new GridLayout(2, 1, 0, 2));
        head.setOpaque(false);
        head.add(title); head.add(sub);

        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(SIDE);
        side.setBorder(new EmptyBorder(20, 14, 20, 14));
        JLabel brand = new JLabel("Happy Meal");
        brand.setFont(font(Font.BOLD, 24f)); brand.setForeground(new Color(0xFFC72C));
        JLabel tag = new JLabel("Restaurant management");
        tag.setFont(font(Font.PLAIN, 11.5f)); tag.setForeground(new Color(0xB9A998));
        side.add(brand); side.add(tag); side.add(Box.createVerticalStrut(28));

        JButton[] navButtons = new JButton[6];
        Nav nav = new Nav();
        for (int i = 0; i < 6; i++) {
            final int idx = i;
            pages.add(screens[i], titles[i]);
            JButton b = new JButton(titles[i]) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    if (nav.current == idx) { g2.setColor(ACCENT); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12); }
                    g2.dispose();
                    setForeground(nav.current == idx ? Color.WHITE : new Color(0xD8CBBB));
                    super.paintComponent(g);
                }
            };
            b.setName("nav" + titles[i]);
            b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false); b.setOpaque(false);
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setFont(font(Font.BOLD, 14f));
            b.setBorder(new EmptyBorder(11, 16, 11, 16));
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            b.addActionListener(e -> nav.select(idx));
            navButtons[i] = b;
            side.add(b); side.add(Box.createVerticalStrut(6));
        }
        side.add(Box.createVerticalGlue());
        JLabel foot = new JLabel("GL2 mini-project");
        foot.setFont(font(Font.PLAIN, 11f)); foot.setForeground(new Color(0x8F8070));
        side.add(foot);
        side.setPreferredSize(new Dimension(210, 0));

        nav.apply = i -> {
            cards.show(pages, titles[i]);
            title.setText(titles[i]); sub.setText(subs[i]);
            screens[i].refresh();
            side.repaint();
        };
        nav.select(0);
        if (navOut != null) navOut[0] = nav;

        JPanel main = new JPanel(new BorderLayout(0, 16));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(22, 26, 22, 26));
        main.add(head, BorderLayout.NORTH);
        main.add(pages, BorderLayout.CENTER);

        JFrame f = new JFrame("Happy Meal - Restaurant Management");
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.add(side, BorderLayout.WEST);
        f.add(main, BorderLayout.CENTER);
        f.setSize(1120, 700);
        f.setLocationRelativeTo(null);
        return f;
    }

    static class Nav {
        int current = -1;
        java.util.function.IntConsumer apply;
        void select(int i) { current = i; apply.accept(i); }
    }
    private static void loadSampleData(CustomerModel customerModel, TableModel tableModel) {

        /**Sample customers*/
        if (customerModel.getAllCustomers().isEmpty()) {
            customerModel.addCustomer(new Customer(1, "Ahmed Benali", "Algiers", "0550123456"));
            customerModel.addCustomer(new Customer(2, "Sara Mansouri", "Bab Ezzouar", "0661234567"));
            customerModel.addCustomer(new Customer(3, "Yacine Amrani", "Dar El Beida", "0770123456"));
        }

        /**Sample tables*/
        if (tableModel.getAllTables().isEmpty()) {
            tableModel.addTable(new Table(1, 2, "Near window"));
            tableModel.addTable(new Table(2, 4, "Main hall"));
            tableModel.addTable(new Table(3, 6, "Terrace"));
            tableModel.addTable(new Table(4, 4, "Main hall"));
        }
    }

    private static void loadOrderAndPaymentSamples(OrderController orders, PaymentModel payments) {
        List<MenuDish> dishes = orders.menuItems();

        if (dishes.size() < 3) {
            System.out.println("Not enough menu dishes to create sample orders.");
            return;
        }

        /**First sample order: Dine-in, paid in cash*/
        Order order1 = orders.create(OrderType.DINE_IN, 1, false);
        orders.addItem(order1.getId(), 1, 2);
        orders.addItem(order1.getId(), 3, 2);
        orders.changeStatus(order1.getId(), OrderStatus.PREPARING);
        orders.changeStatus(order1.getId(), OrderStatus.READY);
        orders.changeStatus(order1.getId(), OrderStatus.SERVED);

        payments.setStrategy(new CashPayment(5000));
        payments.pay(order1);

        /** Second sample order: Takeaway, paid by card*/
        Order order2 = orders.create(OrderType.TAKEAWAY, 1, false);
        orders.addItem(order2.getId(), 2, 1);
        orders.addItem(order2.getId(), 3, 1);
        orders.changeStatus(order2.getId(), OrderStatus.PREPARING);
        orders.changeStatus(order2.getId(), OrderStatus.READY);
        orders.changeStatus(order2.getId(), OrderStatus.SERVED);

        payments.setStrategy(new CardPayment("4532015112830366"));
        payments.pay(order2);

        /**Third sample order: Delivery, still in progress*/
        Order order3 = orders.create(OrderType.DELIVERY, 2, false);
        orders.addItem(order3.getId(), 1, 1);
        orders.addItem(order3.getId(), 2, 1);
        orders.changeStatus(order3.getId(), OrderStatus.PREPARING);
        orders.changeStatus(order3.getId(), OrderStatus.READY);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            /** Initialize the shared datastore and menu */
            Datastore.getInstance();

            /** Create the models */
            CustomerModel customers = new CustomerModel();
            TableModel tables = new TableModel();

            /** Load sample customers and tables */
            loadSampleData(customers, tables);

            /** Create controllers and other models */
            OrderController orders = new OrderController();
            PaymentModel payments = new PaymentModel();
            DeliveryModel deliveries = new DeliveryModel();

            /** Add sample delivery personnel */
            deliveries.addDeliveryPerson(new DeliveryPerson(1, "Karim", "0550123456"));
            deliveries.addDeliveryPerson(new DeliveryPerson(2, "Walid", "0661234567"));
            deliveries.addDeliveryPerson(new DeliveryPerson(3, "Samir", "0771234567"));

            orders.register(new DeliveryOrderObserver(deliveries, customers));

            /** Load sample orders and payments */
            loadOrderAndPaymentSamples(orders, payments);

            /** Launch the GUI */
            build(customers, tables, orders, payments, deliveries, null).setVisible(true);
        });
    }


}