package medical;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {

    MedicineDAO dao = new MedicineDAO();

    // Table
    String[] cols = {"ID", "Name", "Company", "Category", "Qty", "Price (₹)", "Expiry"};
    DefaultTableModel model = new DefaultTableModel(cols, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    JTable table = new JTable(model);

    // Inline form fields
    JTextField fName     = field("Medicine Name");
    JTextField fCompany  = field("Company");
    JTextField fCategory = field("Category");
    JTextField fQty      = field("Qty");
    JTextField fPrice    = field("Price");
    JTextField fExpiry   = field("YYYY-MM-DD");

    // Track selected row for edit
    int editingId = -1;
    JLabel statusLabel = new JLabel(" ");

    public MainFrame() {
        setTitle("Medical Store Stock Management");
        setSize(950, 560);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));

        // ── Header ────────────────────────────────────────────────────────────
        JLabel header = new JLabel("  💊 Medical Store Stock Management", JLabel.LEFT);
        header.setFont(new Font("Segoe UI", Font.BOLD, 18));
        header.setOpaque(true);
        header.setBackground(new Color(0, 102, 153));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 50));
        add(header, BorderLayout.NORTH);

        // ── Left: Data Entry Form ─────────────────────────────────────────────
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(new Color(235, 245, 255));
        form.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));
        form.setPreferredSize(new Dimension(200, 0));

        JLabel formTitle = new JLabel("Entry Form");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formTitle.setForeground(new Color(0, 80, 130));
        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(formTitle);
        form.add(Box.createVerticalStrut(10));
        addField(form, "Medicine Name", fName);
        addField(form, "Company",       fCompany);
        addField(form, "Category",      fCategory);
        addField(form, "Quantity",      fQty);
        addField(form, "Price (₹)",     fPrice);
        addField(form, "Expiry Date",   fExpiry);
        form.add(Box.createVerticalStrut(12));

        JButton btnAdd    = mkBtn("➕ Add",    new Color(34, 139, 34));
        JButton btnUpdate = mkBtn("💾 Update", new Color(200, 130, 0));
        JButton btnClear  = mkBtn("✖ Clear",   new Color(100, 100, 100));

        btnAdd.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnUpdate.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnClear.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(btnAdd);    form.add(Box.createVerticalStrut(6));
        form.add(btnUpdate); form.add(Box.createVerticalStrut(6));
        form.add(btnClear);

        // ── Right: Table + action buttons ────────────────────────────────────
        styleTable();

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        topBar.setBackground(Color.WHITE);
        JButton btnDelete = mkBtn("🗑 Delete", new Color(180, 40, 40));
        JButton btnSell   = mkBtn("💊 Sell",   new Color(100, 50, 160));
        JButton btnLoad   = mkBtn("🔄 Refresh",new Color(0, 153, 153));
        topBar.add(btnDelete); topBar.add(btnSell); topBar.add(btnLoad);
        topBar.add(Box.createHorizontalStrut(10));
        topBar.add(statusLabel);

        JPanel right = new JPanel(new BorderLayout());
        right.add(topBar, BorderLayout.NORTH);
        right.add(new JScrollPane(table), BorderLayout.CENTER);

        add(form, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);

        // ── Button actions ────────────────────────────────────────────────────

        // Select row → fill form
        table.getSelectionModel().addListSelectionListener(e -> {
            if (table.getSelectedRow() < 0) return;
            int row = table.getSelectedRow();
            editingId = (int) model.getValueAt(row, 0);
            fName.setText(model.getValueAt(row, 1).toString());
            fCompany.setText(model.getValueAt(row, 2).toString());
            fCategory.setText(model.getValueAt(row, 3).toString());
            fQty.setText(model.getValueAt(row, 4).toString());
            fPrice.setText(model.getValueAt(row, 5).toString());
            fExpiry.setText(model.getValueAt(row, 6).toString());
            status("Row loaded. Edit fields and click Update.");
        });

        btnAdd.addActionListener(e -> run(() -> {
            dao.add(buildMedicine(-1));
            clearForm(); loadAll(); status("✅ Medicine added!");
        }));

        btnUpdate.addActionListener(e -> run(() -> {
            if (editingId < 0) { status("⚠ Select a row to update."); return; }
            dao.update(buildMedicine(editingId));
            clearForm(); loadAll(); status("✅ Medicine updated!");
        }));

        btnClear.addActionListener(e -> { clearForm(); status("Form cleared."); });

        btnDelete.addActionListener(e -> run(() -> {
            if (editingId < 0) { status("⚠ Select a row to delete."); return; }
            int ok = JOptionPane.showConfirmDialog(this, "Delete this medicine?");
            if (ok != 0) return;
            dao.delete(editingId); clearForm(); loadAll(); status("🗑 Deleted.");
        }));

        btnSell.addActionListener(e -> run(() -> {
            if (editingId < 0) { status("⚠ Select a row to sell."); return; }
            int row = table.getSelectedRow();
            String name = model.getValueAt(row, 1).toString();
            int stock   = Integer.parseInt(model.getValueAt(row, 4).toString());
            double price = Double.parseDouble(model.getValueAt(row, 5).toString());
            String input = JOptionPane.showInputDialog(this,
                "Selling: " + name + "\nIn stock: " + stock + "\nEnter quantity:");
            if (input == null) return;
            int qty = Integer.parseInt(input.trim());
            if (qty <= 0 || qty > stock) { status("⚠ Invalid quantity!"); return; }
            dao.sell(editingId, name, qty, qty * price);
            loadAll(); status(String.format("💊 Sold %d x %s | Total: ₹%.2f", qty, name, qty * price));
        }));

        btnLoad.addActionListener(e -> run(() -> { loadAll(); status("🔄 Refreshed."); }));

        try { loadAll(); } catch (Exception e) { status("⚠ Could not load data: " + e.getMessage()); }
        setVisible(true);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    void loadAll() throws Exception { load(dao.getAll()); }

    void load(List<Medicine> list) {
        model.setRowCount(0);
        for (Medicine m : list)
            model.addRow(new Object[]{ m.id, m.name, m.company, m.category,
                m.quantity, String.format("%.2f", m.price), m.expiry });
    }

    Medicine buildMedicine(int id) {
        return new Medicine(id, fName.getText().trim(), fCompany.getText().trim(),
            fCategory.getText().trim(), Integer.parseInt(fQty.getText().trim()),
            Double.parseDouble(fPrice.getText().trim()), fExpiry.getText().trim());
    }

    void clearForm() {
        editingId = -1;
        fName.setText(""); fCompany.setText(""); fCategory.setText("");
        fQty.setText(""); fPrice.setText(""); fExpiry.setText("");
        table.clearSelection();
    }

    void addField(JPanel p, String label, JTextField f) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lbl); p.add(f); p.add(Box.createVerticalStrut(6));
    }

    static JTextField field(String hint) {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setToolTipText(hint);
        return f;
    }

    JButton mkBtn(String text, Color color) {
        JButton b = new JButton(text);
        b.setBackground(color); b.setForeground(Color.WHITE);
        b.setOpaque(true); b.setContentAreaFilled(true); b.setBorderPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        return b;
    }

    void styleTable() {
        table.setRowHeight(26);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setSelectionBackground(new Color(173, 216, 230));
        table.setGridColor(Color.LIGHT_GRAY);
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
                l.setBackground(new Color(0, 102, 153)); l.setForeground(Color.WHITE);
                l.setFont(new Font("Segoe UI", Font.BOLD, 13)); l.setOpaque(true); return l;
            }
        });
    }

    void status(String msg) { statusLabel.setText(msg); }

    void run(ThrowingRunnable r) {
        try { r.run(); }
        catch (Exception e) { JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
    }

    interface ThrowingRunnable { void run() throws Exception; }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainFrame::new);
    }
}