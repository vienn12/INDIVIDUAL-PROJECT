package IndividualProject;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import static javax.swing.WindowConstants.EXIT_ON_CLOSE;

public class FootballFieldManagement extends JFrame {  // đổi tên class

    enum FieldType {
        FIVE_A_SIDE, SEVEN_A_SIDE
    }

    static class Pitch {

        private String id;
        private String name;
        private FieldType type;
        private boolean available;

        public Pitch(String id, String name, FieldType type, boolean available) {
            this.id = id;
            this.name = name;
            this.type = type;
            this.available = available;
        }

        public String getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public FieldType getType() {
            return type;
        }

        public boolean isAvailable() {
            return available;
        }

        public void setName(String name) {
            this.name = name;
        }

        public void setType(FieldType type) {
            this.type = type;
        }

        public void setAvailable(boolean available) {
            this.available = available;
        }

        public int getBasePricePerHour() {
            return (type == FieldType.FIVE_A_SIDE) ? 120_000 : 180_000;
        }
    }

    private final java.util.List<Pitch> pitches = new ArrayList<>();

    private JTextField txtId, txtName, txtSearchId, txtUpdateId, txtCalcId, txtHours;
    private JRadioButton rFive, rSeven, rFiveUpd, rSevenUpd;
    private JCheckBox chkAvailable, chkAvailableUpd, chkDrink, chkReferee;
    private JTable table;
    private DefaultTableModel tableModel;
    private final NumberFormat vnd = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

    public FootballFieldManagement() {
        super("Football Field Management");  // title GUI
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1050, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Table
        tableModel = new DefaultTableModel(new Object[]{"ID", "Name", "Type", "Available", "Price/hr (VND)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(22);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        add(left, BorderLayout.WEST);

        left.add(buildAddPanel());
        left.add(Box.createVerticalStrut(8));
        left.add(buildUpdatePanel());
        left.add(Box.createVerticalStrut(8));
        left.add(buildSearchDeletePanel());
        left.add(Box.createVerticalStrut(8));
        left.add(buildCalcExportPanel());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnShowAll = new JButton("Show All");
        btnShowAll.addActionListener(this::onShowAll);
        bottom.add(btnShowAll);
        add(bottom, BorderLayout.SOUTH);

        refreshTable();
    }

    private JPanel buildAddPanel() {
        JPanel p = sectionPanel("Add Pitch");
        p.setLayout(new GridBagLayout());
        GridBagConstraints c = gbc();

        txtId = new JTextField(10);
        txtName = new JTextField(12);
        rFive = new JRadioButton("5-a-side", true);
        rSeven = new JRadioButton("7-a-side");
        ButtonGroup g = new ButtonGroup();
        g.add(rFive);
        g.add(rSeven);
        chkAvailable = new JCheckBox("Available", true);

        addRow(p, c, 0, new JLabel("ID:"), txtId);
        addRow(p, c, 1, new JLabel("Name:"), txtName);

        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        typePanel.add(rFive);
        typePanel.add(rSeven);
        addRow(p, c, 2, new JLabel("Type:"), typePanel);

        addRow(p, c, 3, new JLabel("Status:"), chkAvailable);

        JButton btnAdd = new JButton("Add");
        btnAdd.addActionListener(this::onAdd);
        c.gridx = 1;
        c.gridy = 4;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.WEST;
        p.add(btnAdd, c);

        return p;
    }

    private JPanel buildUpdatePanel() {
        JPanel p = sectionPanel("Update Pitch by ID");
        p.setLayout(new GridBagLayout());
        GridBagConstraints c = gbc();

        txtUpdateId = new JTextField(10);
        JTextField txtUpdName = new JTextField(12);
        rFiveUpd = new JRadioButton("5-a-side", true);
        rSevenUpd = new JRadioButton("7-a-side");
        ButtonGroup g = new ButtonGroup();
        g.add(rFiveUpd);
        g.add(rSevenUpd);
        chkAvailableUpd = new JCheckBox("Available", true);

        addRow(p, c, 0, new JLabel("ID to Update:"), txtUpdateId);
        addRow(p, c, 1, new JLabel("New Name:"), txtUpdName);

        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        typePanel.add(rFiveUpd);
        typePanel.add(rSevenUpd);
        addRow(p, c, 2, new JLabel("New Type:"), typePanel);

        addRow(p, c, 3, new JLabel("New Status:"), chkAvailableUpd);

        JButton btnUpd = new JButton("Update");
        btnUpd.addActionListener(e -> onUpdate(txtUpdName.getText().trim()));
        c.gridx = 1;
        c.gridy = 4;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.WEST;
        p.add(btnUpd, c);

        return p;
    }

    private JPanel buildSearchDeletePanel() {
        JPanel p = sectionPanel("Search & Delete");
        p.setLayout(new GridBagLayout());
        GridBagConstraints c = gbc();

        txtSearchId = new JTextField(10);

        JButton btnSearch = new JButton("Search by ID");
        btnSearch.addActionListener(this::onSearch);

        JButton btnDelete = new JButton("Delete by ID");
        btnDelete.addActionListener(this::onDelete);

        addRow(p, c, 0, new JLabel("Enter ID:"), txtSearchId);

        c.gridx = 1;
        c.gridy = 1;
        c.gridwidth = 1;
        c.anchor = GridBagConstraints.WEST;
        p.add(btnSearch, c);

        c.gridx = 2;
        c.gridy = 1;
        p.add(btnDelete, c);

        return p;
    }

    private JPanel buildCalcExportPanel() {
        JPanel p = sectionPanel("Billing & Export");
        p.setLayout(new GridBagLayout());
        GridBagConstraints c = gbc();

        txtCalcId = new JTextField(10);
        txtHours = new JTextField(5);
        chkDrink = new JCheckBox("Drink (+50,000)");
        chkReferee = new JCheckBox("Referee (+100,000)");

        addRow(p, c, 0, new JLabel("Pitch ID:"), txtCalcId);
        addRow(p, c, 1, new JLabel("Hours:"), txtHours);

        JPanel sv = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        sv.add(chkDrink);
        sv.add(chkReferee);
        addRow(p, c, 2, new JLabel("Services:"), sv);

        JButton btnCalc = new JButton("Calculate Price");
        btnCalc.addActionListener(this::onCalculate);
        c.gridx = 1;
        c.gridy = 3;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.WEST;
        p.add(btnCalc, c);

        JButton btnExport = new JButton("Export CSV");
        btnExport.addActionListener(this::onExport);
        c.gridx = 1;
        c.gridy = 4;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.WEST;
        p.add(btnExport, c);

        return p;
    }

    private void onAdd(ActionEvent e) {
        String id = txtId.getText().trim();
        String name = txtName.getText().trim();
        if (id.isEmpty() || name.isEmpty()) {
            warn("Please fill ID and Name.");
            return;
        }
        if (findById(id) != null) {
            warn("ID already exists.");
            return;
        }
        FieldType type = rFive.isSelected() ? FieldType.FIVE_A_SIDE : FieldType.SEVEN_A_SIDE;
        boolean available = chkAvailable.isSelected();

        pitches.add(new Pitch(id, name, type, available));
        info("Pitch added.");
        clearAddForm();
        refreshTable();
    }

    private void onUpdate(String newName) {
        String id = txtUpdateId.getText().trim();
        if (id.isEmpty()) {
            warn("Please enter ID to update.");
            return;
        }
        Pitch p = findById(id);
        if (p == null) {
            warn("Not found ID: " + id);
            return;
        }

        if (!newName.isEmpty()) {
            p.setName(newName);
        }
        p.setType(rFiveUpd.isSelected() ? FieldType.FIVE_A_SIDE : FieldType.SEVEN_A_SIDE);
        p.setAvailable(chkAvailableUpd.isSelected());

        info("Pitch updated.");
        refreshTable();
    }

    private void onSearch(ActionEvent e) {
        String id = txtSearchId.getText().trim();
        if (id.isEmpty()) {
            warn("Enter ID to search.");
            return;
        }
        Pitch p = findById(id);
        if (p == null) {
            warn("Not found.");
            return;
        }
        String details = "ID: " + p.getId() + "\n"
                + "Name: " + p.getName() + "\n"
                + "Type: " + (p.getType() == FieldType.FIVE_A_SIDE ? "5-a-side" : "7-a-side") + "\n"
                + "Available: " + (p.isAvailable() ? "Yes" : "No") + "\n"
                + "Price per hour: " + vnd.format(p.getBasePricePerHour());
        JOptionPane.showMessageDialog(this, details, "Pitch Details", JOptionPane.INFORMATION_MESSAGE);

        selectRowById(id);
    }

    private void onDelete(ActionEvent e) {
        String id = txtSearchId.getText().trim();
        if (id.isEmpty()) {
            warn("Enter ID to delete.");
            return;
        }
        Pitch p = findById(id);
        if (p == null) {
            warn("Not found.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete pitch " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            pitches.remove(p);
            info("Deleted.");
            refreshTable();
        }
    }

    private void onCalculate(ActionEvent e) {
        String id = txtCalcId.getText().trim();
        if (id.isEmpty()) {
            warn("Enter Pitch ID.");
            return;
        }
        Pitch p = findById(id);
        if (p == null) {
            warn("Not found.");
            return;
        }

        int hours;
        try {
            hours = Integer.parseInt(txtHours.getText().trim());
            if (hours <= 0) {
                throw new NumberFormatException();
            }
        } catch (Exception ex) {
            warn("Hours must be a positive integer.");
            return;
        }

        int base = p.getBasePricePerHour() * hours;
        int services = 0;
        if (chkDrink.isSelected()) {
            services += 50_000;
        }
        if (chkReferee.isSelected()) {
            services += 100_000;
        }

        int total = base + services;

        String msg = "Pitch: " + p.getName() + " (" + (p.getType() == FieldType.FIVE_A_SIDE ? "5-a-side" : "7-a-side") + ")\n"
                + "Hours: " + hours + "\n"
                + "Base: " + vnd.format(base) + "\n"
                + "Services: " + vnd.format(services) + "\n"
                + "-------------------------\n"
                + "TOTAL: " + vnd.format(total);
        JOptionPane.showMessageDialog(this, msg, "Billing", JOptionPane.INFORMATION_MESSAGE);
    }

    private void onExport(ActionEvent e) {
        if (pitches.isEmpty()) {
            warn("No data to export.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export as CSV");
        chooser.setSelectedFile(new java.io.File("pitches.csv"));
        int res = chooser.showSaveDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            try (PrintWriter pw = new PrintWriter(new FileWriter(chooser.getSelectedFile(), false))) {
                pw.println("ID,Name,Type,Available,PricePerHour");
                for (Pitch p : pitches) {
                    pw.printf("%s,%s,%s,%s,%d%n",
                            escapeCsv(p.getId()),
                            escapeCsv(p.getName()),
                            p.getType() == FieldType.FIVE_A_SIDE ? "5-a-side" : "7-a-side",
                            p.isAvailable() ? "Yes" : "No",
                            p.getBasePricePerHour()
                    );
                }
                info("Exported: " + chooser.getSelectedFile().getAbsolutePath());
            } catch (Exception ex) {
                error("Export failed: " + ex.getMessage());
            }
        }
    }

    private void onShowAll(ActionEvent e) {
        refreshTable();
        info("Refreshed.");
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Pitch p : pitches) {
            tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getName(),
                    p.getType() == FieldType.FIVE_A_SIDE ? "5-a-side" : "7-a-side",
                    p.isAvailable() ? "Yes" : "No",
                    vnd.format(p.getBasePricePerHour())
            });
        }
    }

    private void selectRowById(String id) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            if (String.valueOf(tableModel.getValueAt(i, 0)).equalsIgnoreCase(id)) {
                table.setRowSelectionInterval(i, i);
                table.scrollRectToVisible(table.getCellRect(i, 0, true));
                break;
            }
        }
    }

    private Pitch findById(String id) {
        for (Pitch p : pitches) {
            if (p.getId().equalsIgnoreCase(id)) {
                return p;
            }
        }
        return null;
    }

    private void clearAddForm() {
        txtId.setText("");
        txtName.setText("");
        rFive.setSelected(true);
        chkAvailable.setSelected(true);
    }

    private static GridBagConstraints gbc() {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        return c;
    }

    private static void addRow(JPanel p, GridBagConstraints c, int row, JComponent left, JComponent right) {
        c.gridx = 0;
        c.gridy = row;
        c.gridwidth = 1;
        p.add(left, c);
        c.gridx = 1;
        c.gridy = row;
        p.add(right, c);
    }

    private static JPanel sectionPanel(String title) {
        JPanel panel = new JPanel();
        panel.setBorder(new TitledBorder(title));
        return panel;
    }

    private static void info(String msg) {
        JOptionPane.showMessageDialog(null, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    private static void warn(String msg) {
        JOptionPane.showMessageDialog(null, msg, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    private static void error(String msg) {
        JOptionPane.showMessageDialog(null, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private static String escapeCsv(String s) {
        if (s == null) {
            return "";
        }
        boolean needQuotes = s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r");
        String r = s.replace("\"", "\"\"");
        return needQuotes ? "\"" + r + "\"" : r;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FootballFieldManagement().setVisible(true));
    }
}
