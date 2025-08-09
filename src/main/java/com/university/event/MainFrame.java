package com.university.event;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

import com.toedter.calendar.JDateChooser;
import com.university.event.persistence.RegistrationDAO;

public class MainFrame extends JFrame {
    private final EventManager mgr = EventManager.getInstance();

    private JTable eventTable;
    private DefaultTableModel tableModel;
    private JLabel lblName, lblDate, lblVenue, lblType, lblCapacity, lblFee;
    private JLabel statusBar;
    private final JButton btnUpdate = new JButton("Edit");
    private final JButton btnDelete = new JButton("Delete");
    private final JButton btnRegister = new JButton("Register");
    private final JButton btnView = new JButton("View");

    private final List<ServiceOption> availableServices = ServiceOption.getAvailableServices();


    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public MainFrame() {
        super("Campus Event Management System");
        initUI();
        loadEvents();
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void initUI() {
        // set system look & feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        setLayout(new BorderLayout(5,5));
        add(createMenuBar(), BorderLayout.NORTH);
        add(createToolBar(), BorderLayout.NORTH);
        add(createMainSplitPane(), BorderLayout.CENTER);
        add(createStatusBar(), BorderLayout.SOUTH);

        // allow ESC to exit
        getRootPane().registerKeyboardAction(e -> System.exit(0),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("File");
        file.setMnemonic(KeyEvent.VK_F);
        JMenuItem exit = new JMenuItem("Exit");
        exit.setMnemonic(KeyEvent.VK_X);
        exit.addActionListener(e -> System.exit(0));
        file.add(exit);
        bar.add(file);
        return bar;
    }

    private JToolBar createToolBar() {
        JToolBar tool = new JToolBar();
        tool.setFloatable(false);
        tool.setBorder(new EmptyBorder(5,5,5,5));

        JButton btnCreate = new JButton("New");
        btnCreate.setToolTipText("Create a new event");
        btnUpdate.setToolTipText("Edit selected event");
        btnDelete.setToolTipText("Delete selected event");
        btnRegister.setToolTipText("Register participant for selected event");
        btnView.setToolTipText("View participants of selected event");

        for (JButton b : List.of(btnCreate, btnUpdate, btnDelete, btnRegister, btnView)) {
            b.setFocusable(false);
            tool.add(b);
        }
        tool.addSeparator();

        // new
        btnCreate.addActionListener(e -> {
            showCreateOrUpdateDialog(-1);
            statusBar.setText("Created new event");
        });
        // update
        btnUpdate.addActionListener(e -> onEdit());
        // delete
        btnDelete.addActionListener(e -> onDelete());
        // register
        btnRegister.addActionListener(e -> {
            showRegisterDialog();
            statusBar.setText("Registration completed");
        });
        // view
        btnView.addActionListener(e -> showViewParticipantsDialog());

        // disable until selection
        btnUpdate.setEnabled(false);
        btnDelete.setEnabled(false);
        btnRegister.setEnabled(false);
        btnView.setEnabled(false);

        return tool;
    }

    private JSplitPane createMainSplitPane() {
        // Table (left)
        String[] cols = {"Name","Date","Venue","Type","Capacity","Base Fee"};
        tableModel = new DefaultTableModel(cols,0) {
            @Override public boolean isCellEditable(int r,int c){return false;}
        };
        eventTable = new JTable(tableModel);
        eventTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        eventTable.setToolTipText("Select an event to see details");
        eventTable.getSelectionModel().addListSelectionListener(onSelection());

        JScrollPane scroll = new JScrollPane(eventTable);
        scroll.setBorder(BorderFactory.createTitledBorder("Events"));

        // Detail (right)
        JPanel detail = new JPanel(new GridLayout(6,2,5,5));
        detail.setBorder(BorderFactory.createTitledBorder("Event Details"));
        lblName = new JLabel(); lblDate = new JLabel();
        lblVenue = new JLabel(); lblType = new JLabel();
        lblCapacity = new JLabel(); lblFee = new JLabel();

        detail.add(new JLabel("Name:"));      detail.add(lblName);
        detail.add(new JLabel("Date:"));      detail.add(lblDate);
        detail.add(new JLabel("Venue:"));     detail.add(lblVenue);
        detail.add(new JLabel("Type:"));      detail.add(lblType);
        detail.add(new JLabel("Capacity:"));  detail.add(lblCapacity);
        detail.add(new JLabel("Base Fee:"));  detail.add(lblFee);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scroll, detail);
        split.setDividerLocation(500);
        return split;
    }

    private JPanel createStatusBar() {
        statusBar = new JLabel("Ready");
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        return new JPanel(new BorderLayout()) {{ add(statusBar, BorderLayout.CENTER); }};
    }

    private ListSelectionListener onSelection() {
        return e -> {
            boolean sel = eventTable.getSelectedRow() >= 0;
            btnUpdate.setEnabled(sel);
            btnDelete.setEnabled(sel);
            btnRegister.setEnabled(sel);
            btnView.setEnabled(sel);
            updateDetailPanel(eventTable.getSelectedRow());
        };
    }

    private void loadEvents() {
        tableModel.setRowCount(0);
        for (Event e : mgr.getEvents()) {
            tableModel.addRow(new Object[]{
                e.getName(),
                e.getDate().format(DF),
                e.getVenue(),
                e.getType(),
                e.getCapacity(),
                String.format("RM%.2f", e.getBaseFee())
            });
        }
    }

    private void updateDetailPanel(int row) {
        if (row<0) {
            lblName.setText(""); lblDate.setText("");
            lblVenue.setText(""); lblType.setText("");
            lblCapacity.setText(""); lblFee.setText("");
            return;
        }
        Event ev = mgr.getEvents().get(row);
        lblName.setText(ev.getName());
        lblDate.setText(ev.getDate().format(DF));
        lblVenue.setText(ev.getVenue());
        lblType.setText(ev.getType().toString());
        lblCapacity.setText(String.valueOf(ev.getCapacity()));
        lblFee.setText(String.format("RM%.2f", ev.getBaseFee()));
    }

    private void onEdit() {
        int row = eventTable.getSelectedRow();
        if (row<0) return;
        showCreateOrUpdateDialog(row);
        statusBar.setText("Event edited");
    }

    private void onDelete() {
        int row = eventTable.getSelectedRow();
        if (row<0) return;
        if (JOptionPane.showConfirmDialog(this,
            "Confirm deletion?", "Warning", JOptionPane.YES_NO_OPTION)
            == JOptionPane.YES_OPTION) {
            mgr.removeEvent(row);
            loadEvents();
            statusBar.setText("Event deleted");
        }
    }

    private void showCreateOrUpdateDialog(int idx) {
        boolean isUpdate = idx>=0;
        Event original = isUpdate ? mgr.getEvents().get(idx) : null;
        JDialog dlg = new JDialog(this, isUpdate?"Edit Event":"New Event", true);
        dlg.setLayout(new GridLayout(7,2,5,5));
        dlg.setResizable(false);

        JTextField tfName = new JTextField(isUpdate?original.getName():"");
        JDateChooser dc = new JDateChooser(); dc.setDateFormatString("yyyy-MM-dd");
        if (isUpdate) dc.setDate(Date.from(original.getDate()
            .atStartOfDay(ZoneId.systemDefault()).toInstant()));
        JTextField tfVenue = new JTextField(isUpdate?original.getVenue():"");
        JComboBox<EventType> cbType = new JComboBox<>(EventType.values());
        if (isUpdate) cbType.setSelectedItem(original.getType());
        JTextField tfCap = new JTextField(isUpdate?""+original.getCapacity():"");
        JTextField tfFee = new JTextField(isUpdate?""+original.getBaseFee():"0.0");
        JButton ok = new JButton("Confirm");

        dlg.add(new JLabel("Name:"));      dlg.add(tfName);
        dlg.add(new JLabel("Date:"));      dlg.add(dc);
        dlg.add(new JLabel("Venue:"));     dlg.add(tfVenue);
        dlg.add(new JLabel("Type:"));      dlg.add(cbType);
        dlg.add(new JLabel("Capacity:"));  dlg.add(tfCap);
        dlg.add(new JLabel("Base Fee:"));  dlg.add(tfFee);
        dlg.add(new JLabel());             dlg.add(ok);

        ok.addActionListener(e-> {
            try {
                Date d = dc.getDate();
                if (d==null) throw new IllegalArgumentException("Please pick a date");
                LocalDate ld = d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                Event ev = new Event.Builder(
                    tfName.getText(), ld,
                    tfVenue.getText(),
                    (EventType)cbType.getSelectedItem(),
                    Integer.parseInt(tfCap.getText())
                ).baseFee(Double.parseDouble(tfFee.getText())).build();
                if (isUpdate) mgr.updateEvent(idx, ev);
                else           mgr.addEvent(ev);
                loadEvents();
                dlg.dispose();
                statusBar.setText(isUpdate?"Event updated":"Event created");
            } catch(Exception ex){
                JOptionPane.showMessageDialog(dlg,
                    "Invalid input: "+ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dlg.pack();
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private void showRegisterDialog() {
        int sel = eventTable.getSelectedRow();
        if (sel<0) { JOptionPane.showMessageDialog(this,"Select an event first."); return; }
        Event ev = mgr.getEvents().get(sel);

        JDialog dlg = new JDialog(this, "Register for "+ev.getName(), true);
        dlg.setLayout(new GridLayout(availableServices.size()+4,2,5,5));

        JTextField pid = new JTextField(), name = new JTextField();
        JComboBox<Participant.Role> cbRole = new JComboBox<>(Participant.Role.values());

        dlg.add(new JLabel("Participant ID:")); dlg.add(pid);
        dlg.add(new JLabel("Participant Name:")); dlg.add(name);
        dlg.add(new JLabel("Role:")); dlg.add(cbRole);

        List<JCheckBox> boxes = availableServices.stream().map(s-> {
            JCheckBox cb = new JCheckBox(s.getDescription()+" (RM"+s.getFee()+")");
            dlg.add(cb); dlg.add(new JLabel());
            return cb;
        }).collect(Collectors.toList());

        JButton ok = new JButton("Confirm");
        dlg.add(new JLabel()); dlg.add(ok);

        ok.addActionListener(e->{
            try {
                Participant p = new Participant(pid.getText().trim(),
                                                name.getText().trim(),
                                                (Participant.Role)cbRole.getSelectedItem());
                List<ServiceOption> chosen = boxes.stream()
                    .filter(JCheckBox::isSelected)
                    .map(cb-> availableServices.stream()
                         .filter(s->cb.getText().startsWith(s.getDescription()))
                         .findFirst().orElse(null))
                    .collect(Collectors.toList());
                Registration reg = new Registration(p, ev, chosen);
                Bill bill = mgr.register(reg);

                // receipt
                StringBuilder r = new StringBuilder("Receipt\n\n");
                Map<String,Double> br = bill.getBreakdown();
                r.append(String.format("%-25s: RM%.2f\n","Base Fee",br.get("Base Fee")))
                 .append(String.format("%-25s: RM%.2f\n","Services Total",br.get("Services Total")))
                 .append(String.format("%-25s: RM%.2f\n","Total Before Discount",bill.getTotalBeforeDiscount()))
                 .append(String.format("%-25s: RM%.2f\n","Discount Amount",bill.getDiscountAmount()))
                 .append(String.format("%-25s: RM%.2f\n","Net Payable",bill.getNetPayable()));

                JOptionPane.showMessageDialog(dlg,r.toString(),"Receipt",JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
                statusBar.setText("Registration done");
            } catch(Exception ex){
                JOptionPane.showMessageDialog(dlg,"Registration failed: "+ex.getMessage(),
                                              "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dlg.pack();
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private void showViewParticipantsDialog() {
        int sel = eventTable.getSelectedRow();
        if (sel<0) { JOptionPane.showMessageDialog(this,"Select an event first."); return; }
        Event ev = mgr.getEvents().get(sel);

        List<Registration> regs;
        try {
            regs = new RegistrationDAO().findAll().stream()
                .filter(r->r.getEvent().getName().equals(ev.getName())
                         && r.getEvent().getDate().equals(ev.getDate()))
                .collect(Collectors.toList());
        } catch(SQLException ex){
            JOptionPane.showMessageDialog(this,
                "Failed to load participants: "+ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String[] cols = {"ID","Name","Role","Services","Time","Status"};
        DefaultTableModel m = new DefaultTableModel(cols,0);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        regs.forEach(r->{
            String svc = r.getServices().stream()
                         .map(ServiceOption::getDescription)
                         .collect(Collectors.joining(", "));
            m.addRow(new Object[]{
                r.getParticipant().getId(),
                r.getParticipant().getName(),
                r.getParticipant().getRole(),
                svc.isEmpty()?"-":svc,
                r.getTimestamp().format(dtf),
                r.getStatus()
            });
        });

        JTable table = new JTable(m);
        table.setPreferredScrollableViewportSize(new Dimension(600,300));
        JOptionPane.showMessageDialog(this,new JScrollPane(table),
            "Participants for "+ev.getName(), JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}











