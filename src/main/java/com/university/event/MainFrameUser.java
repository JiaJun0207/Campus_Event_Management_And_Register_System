package com.university.event;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import com.university.event.persistence.RegistrationDAO;

public class MainFrameUser extends JFrame {
    private final EventManager eventManager = EventManager.getInstance();
    private final RegistrationService regService = new RegistrationService(new RegistrationDAO());
    private final RegistrationDAO regDao = new RegistrationDAO();

    private final List<ServiceOption> availableServices = ServiceOption.getAvailableServices();


    private final JTextField txtId = new JTextField(10);
    private final JTextField txtName = new JTextField(15);
    private String currentUserId = "";
    private List<Registration> currentRegs = List.of();

    // 表格模型，重写 isCellEditable 禁止编辑
    private final DefaultTableModel modelEvents = new DefaultTableModel(
        new String[]{"Name","Date","Venue","Type","Fee"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblEvents = new JTable(modelEvents);

    private final DefaultTableModel modelRegs = new DefaultTableModel(
        new String[]{"Event","Date","Services","Time","Net Payable","Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblRegs = new JTable(modelRegs);

    // buttons as fields
    private JButton btnReg;
    private JButton btnPay;
    private JButton btnCancel;

    private final JLabel statusBar = new JLabel("Ready");

    public MainFrameUser() {
        super("Participant Portal");
        // Nimbus L&F
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {}

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);

        buildUI();
        loadEvents();
        setVisible(true);
    }

    private void buildUI() {
        setLayout(new BorderLayout(5,5));

        JPanel pnlUser = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        pnlUser.add(new JLabel("ID:")); pnlUser.add(txtId);
        pnlUser.add(new JLabel("Name:")); pnlUser.add(txtName);
        JButton btnConfirm = new JButton("Confirm User");
        btnConfirm.setToolTipText("Set current participant");
        btnConfirm.addActionListener(e -> onConfirmUser());
        pnlUser.add(btnConfirm);
        add(pnlUser, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Available Events", createAvailablePanel());
        tabs.addTab("My Registrations", createMyRegsPanel());
        tabs.addChangeListener(e -> { if (tabs.getSelectedIndex() == 1) loadRegistrations(); });
        add(tabs, BorderLayout.CENTER);

        statusBar.setBorder(BorderFactory.createEmptyBorder(4,8,4,8));
        add(statusBar, BorderLayout.SOUTH);
    }

    private JPanel createAvailablePanel() {
        JPanel pnl = new JPanel(new BorderLayout(5,5));
        JTableHeader header = tblEvents.getTableHeader();
        header.setFont(header.getFont().deriveFont(Font.BOLD));
        tblEvents.setRowHeight(24);
        pnl.add(new JScrollPane(tblEvents), BorderLayout.CENTER);

        btnReg = new JButton("Register");
        btnReg.setToolTipText("Register selected event");
        btnReg.setEnabled(false);
        btnReg.addActionListener(e -> showRegisterDialog());
        pnl.add(btnReg, BorderLayout.SOUTH);

        tblEvents.getSelectionModel().addListSelectionListener(e ->
            btnReg.setEnabled(tblEvents.getSelectedRow() >= 0 && !currentUserId.isEmpty())
        );
        return pnl;
    }

    private JPanel createMyRegsPanel() {
        JPanel pnl = new JPanel(new BorderLayout(5,5));
        JTableHeader header = tblRegs.getTableHeader();
        header.setFont(header.getFont().deriveFont(Font.BOLD));
        tblRegs.setRowHeight(24);
        pnl.add(new JScrollPane(tblRegs), BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,5));
        btnPay = new JButton("View Bill / Pay");
        btnCancel = new JButton("Cancel Registration");
        btnPay.setToolTipText("View or pay bill");
        btnCancel.setToolTipText("Cancel registration");
        btnPay.setEnabled(false);
        btnCancel.setEnabled(false);
        btnPay.addActionListener(e -> onPay());
        btnCancel.addActionListener(e -> onCancel());
        btns.add(btnPay); btns.add(btnCancel);
        pnl.add(btns, BorderLayout.SOUTH);

        tblRegs.getSelectionModel().addListSelectionListener(e -> {
            int row = tblRegs.getSelectedRow();
            if (row < 0) {
                btnPay.setEnabled(false);
                btnCancel.setEnabled(false);
            } else {
                String status = (String) modelRegs.getValueAt(row, 5);
                btnPay.setEnabled(!"Cancelled".equals(status));
                btnCancel.setEnabled(!"Cancelled".equals(status));
            }
        });
        return pnl;
    }

    private void onConfirmUser() {
        String pid = txtId.getText().trim();
        String name = txtName.getText().trim();
        if (pid.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this,
              "Please enter both ID and Name.",
              "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        currentUserId = pid;
        btnReg.setEnabled(tblEvents.getSelectedRow() >= 0);
        loadRegistrations();
        statusBar.setText("User confirmed: " + name + " (" + pid + ")");
    }

    private void loadEvents() {
        modelEvents.setRowCount(0);
        DateTimeFormatter df = DateTimeFormatter.ISO_DATE;
        for (Event e : eventManager.getEvents()) {
            modelEvents.addRow(new Object[]{
                e.getName(),
                e.getDate().format(df),
                e.getVenue(),
                e.getType(),
                String.format("RM%.2f", e.getBaseFee())
            });
        }
    }

    private void loadRegistrations() {
        modelRegs.setRowCount(0);
        if (currentUserId.isEmpty()) { currentRegs = List.of(); return; }
        try {
            currentRegs = regDao.findAll().stream()
                .filter(r -> r.getParticipant().getId().equals(currentUserId))
                .collect(Collectors.toList());
        } catch (SQLException ex) {
            currentRegs = List.of(); 
        }
        DateTimeFormatter dF = DateTimeFormatter.ISO_DATE;
        DateTimeFormatter tF = DateTimeFormatter.ISO_TIME;
        for (Registration r : currentRegs) {
            Bill b = FeeCalculator.calculate(r);
            String svc = r.getServices().stream()
                          .map(ServiceOption::getDescription)
                          .collect(Collectors.joining(", "));
            modelRegs.addRow(new Object[]{
                r.getEvent().getName(),
                r.getEvent().getDate().format(dF),
                svc.isEmpty() ? "-" : svc,
                r.getTimestamp().toLocalTime().format(tF),
                String.format("RM%.2f", b.getNetPayable()),
                r.getStatus()
            });
        }
        statusBar.setText("Loaded " + currentRegs.size() + " registrations");
    }

    private void showRegisterDialog() {
        int sel = tblEvents.getSelectedRow();
        Event ev = eventManager.getEvents().get(sel);
        JDialog dlg = new JDialog(this, "Register for " + ev.getName(), true);
        dlg.setLayout(new GridLayout(availableServices.size()+4, 2, 5, 5));

        JTextField tfPid  = new JTextField(currentUserId);
        JTextField tfName = new JTextField(txtName.getText());
        JComboBox<Participant.Role> cbRole = new JComboBox<>(Participant.Role.values());

        dlg.add(new JLabel("Participant ID:"));   dlg.add(tfPid);
        dlg.add(new JLabel("Participant Name:")); dlg.add(tfName);
        dlg.add(new JLabel("Role:"));             dlg.add(cbRole);

        List<JCheckBox> boxes = availableServices.stream().map(s -> {
            JCheckBox cb = new JCheckBox(s.getDescription() + " (RM" + s.getFee() + ")");
            dlg.add(cb); dlg.add(new JLabel());
            return cb;
        }).collect(Collectors.toList());

        JButton btnOk = new JButton("Confirm");
        dlg.add(new JLabel()); dlg.add(btnOk);
        btnOk.addActionListener(ev2 -> {
            try {
                String pid = tfPid.getText().trim();
                String name = tfName.getText().trim();
                Participant.Role roleSel = (Participant.Role) cbRole.getSelectedItem();
                if (pid.isEmpty() || name.isEmpty()) {
                    JOptionPane.showMessageDialog(dlg, "ID and Name required."); return;
                }
                List<ServiceOption> chosen = boxes.stream()
                    .filter(JCheckBox::isSelected)
                    .map(cb -> availableServices.stream()
                        .filter(s -> cb.getText().startsWith(s.getDescription()))
                        .findFirst().orElse(null))
                    .collect(Collectors.toList());
                Participant p = new Participant(pid, name, roleSel);
                Registration reg = new Registration(p, ev, chosen);
                Bill bill = regService.register(reg);

                Map<String,Double> br = bill.getBreakdown();
                StringBuilder receipt = new StringBuilder("Registration Receipt\n\n")
                    .append(String.format("%-25s: RM%.2f\n","Base Fee",br.get("Base Fee")))
                    .append(String.format("%-25s: RM%.2f\n","Services Total",br.get("Services Total")))
                    .append(String.format("%-25s: RM%.2f\n","Total Before Discount",br.get("Total Before Discount")))
                    .append(String.format("%-25s: RM%.2f\n","Discount Amount",br.get("Discount Amount")))
                    .append(String.format("%-25s: RM%.2f\n","Net Payable",bill.getNetPayable()));

                JOptionPane.showMessageDialog(dlg,receipt.toString(),"Receipt",JOptionPane.INFORMATION_MESSAGE);
                statusBar.setText("Registered for " + ev.getName());
                loadRegistrations();
                dlg.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Registration failed: " + ex.getMessage());
            }
        });

        dlg.pack(); dlg.setLocationRelativeTo(this); dlg.setVisible(true);
    }

    private void onPay() {
        int idx = tblRegs.getSelectedRow();
        Registration r = currentRegs.get(idx);
        Bill b = FeeCalculator.calculate(r);
        Map<String, Double> br = b.getBreakdown();
        StringBuilder sb = new StringBuilder("Bill for " + r.getEvent().getName() + ":\n\n")
            .append(String.format("%-25s: RM%.2f\n","Base Fee",br.get("Base Fee")))
            .append(String.format("%-25s: RM%.2f\n","Services Total",br.get("Services Total")))
            .append(String.format("%-25s: RM%.2f\n","Total Before Discount",br.get("Total Before Discount")))
            .append(String.format("%-25s: RM%.2f\n","Discount Amount",br.get("Discount Amount")))
            .append(String.format("%-25s: RM%.2f\n","Net Payable",b.getNetPayable()));
        JOptionPane.showMessageDialog(this,sb.toString(),"Bill / Pay",JOptionPane.INFORMATION_MESSAGE);
        statusBar.setText("Viewed bill for " + r.getEvent().getName());
    }

    private void onCancel() {
        int idx = tblRegs.getSelectedRow();
        Registration r = currentRegs.get(idx);
        if ("Cancelled".equals(r.getStatus())) {
            JOptionPane.showMessageDialog(this,"Already cancelled.","Info",JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (JOptionPane.showConfirmDialog(this,"Confirm cancel?","Cancel",JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
            return;
        try {
            regDao.updateStatusById(r.getId(), "Cancelled");
            statusBar.setText("Cancelled registration for " + r.getEvent().getName());
            loadRegistrations();
        } catch (SQLException ex) {
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainFrameUser::new);
    }
}















