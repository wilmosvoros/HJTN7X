///
///
/// Ne vegye kérem ezt figyelembe, csak a tesztelést egyszerűsítettem vele
///
///

package UI;

import Decorator.BaseRental;
import Decorator.ChildSeatDecorator;
import Decorator.FullInsuranceDecorator;
import Decorator.GpsDecorator;
import Decorator.RentalOption;
import Exception.DuplicateLicensePlateException;
import Exception.VehicleNotFoundException;
import Service.FleetService;
import Strategy.LongTermPricingStrategy;
import Strategy.StandardPricingStrategy;
import Vehicle_P.Bus;
import Vehicle_P.Car;
import Vehicle_P.EquipmentLevel;
import Vehicle_P.Truck;
import Vehicle_P.Vehicle;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.List;

public class FleetGui extends JFrame {
    // Modern színpaletta
    private static final Color BG_COLOR = new Color(244, 246, 249);
    private static final Color HEADER_BG = new Color(30, 41, 59);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(226, 232, 240);
    private static final Color PRIMARY_COLOR = new Color(37, 99, 235);
    private static final Color SUCCESS_COLOR = new Color(16, 185, 129);
    private static final Color DANGER_COLOR = new Color(239, 68, 68);
    private static final Color SECONDARY_COLOR = new Color(71, 85, 105);
    private static final Color ROW_ALT_COLOR = new Color(248, 250, 252);
    private static final Color SELECTION_BG = new Color(219, 234, 254);
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);

    private static final Font BASE_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font BOLD_FONT = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 20);

    private final FleetService fleetService;
    private final DefaultTableModel tableModel;
    private final JTable vehicleTable;
    private final JTextField searchField;
    private final JComboBox<String> typeFilterComboBox;
    private final JComboBox<String> sortComboBox;
    private final JComboBox<String> strategyComboBox;
    private final JLabel statusLabel;

    public FleetGui(FleetService fleetService) {
        this.fleetService = fleetService;
        applySystemLookAndFeel();

        setTitle("Járműflotta Kezelő");
        setSize(1080, 640);
        setMinimumSize(new Dimension(920, 520));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        getContentPane().setBackground(BG_COLOR);
        setLayout(new BorderLayout());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveData(false);
                dispose();
                System.exit(0);
            }
        });

        // --- 1. FELSŐ SÁV (Fejléc + Kereső/Szűrő kártya) ---
        JPanel topWrapper = new JPanel(new BorderLayout());
        topWrapper.setBackground(BG_COLOR);

        // Sötét fejléc banner
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(HEADER_BG);
        headerPanel.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel titleLabel = new JLabel("Járműflotta Kezelő");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("OOP Flottanyilvántartó & Bérleti Díj Kalkulátor");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(148, 163, 184));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setOpaque(false);
        titleBox.add(titleLabel);
        titleBox.add(subtitleLabel);
        headerPanel.add(titleBox, BorderLayout.WEST);

        statusLabel = new JLabel("Találatok: 0 / 0");
        statusLabel.setFont(BOLD_FONT);
        statusLabel.setForeground(new Color(191, 219, 254));
        headerPanel.add(statusLabel, BorderLayout.EAST);

        topWrapper.add(headerPanel, BorderLayout.NORTH);

        // Eszköztár kártya (2 sor: Keresés/Típus + Rendezés/Díjszabás)
        JPanel toolbarCard = new JPanel(new GridLayout(2, 1, 0, 4));
        toolbarCard.setBackground(CARD_BG);
        toolbarCard.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDER_COLOR),
                new EmptyBorder(8, 16, 8, 16)
        ));

        // 1. sor: Kereső és típusszűrő
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        searchRow.setOpaque(false);

        JLabel searchLabel = new JLabel("Keresés:");
        searchLabel.setFont(BOLD_FONT);
        searchLabel.setForeground(TEXT_DARK);
        searchRow.add(searchLabel);

        searchField = new JTextField(22);
        searchField.setFont(BASE_FONT);
        searchField.setToolTipText("Keresés rendszám, márka, évjárat vagy felszereltség alapján");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { refreshTable(); }
            @Override
            public void removeUpdate(DocumentEvent e) { refreshTable(); }
            @Override
            public void changedUpdate(DocumentEvent e) { refreshTable(); }
        });
        searchRow.add(searchField);

        JLabel typeLabel = new JLabel("Típus:");
        typeLabel.setFont(BOLD_FONT);
        typeLabel.setForeground(TEXT_DARK);
        searchRow.add(typeLabel);

        typeFilterComboBox = new JComboBox<>(new String[]{"Összes", "Személyautó", "Busz", "Teherautó"});
        typeFilterComboBox.setFont(BASE_FONT);
        typeFilterComboBox.addActionListener(e -> refreshTable());
        searchRow.add(typeFilterComboBox);

        JButton clearSearchBtn = createStyledButton("Szűrő törlése", SECONDARY_COLOR);
        clearSearchBtn.addActionListener(e -> {
            searchField.setText("");
            typeFilterComboBox.setSelectedIndex(0);
        });
        searchRow.add(clearSearchBtn);

        // 2. sor: Rendezés és díjszabás stratégia
        JPanel controlRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        controlRow.setOpaque(false);

        JLabel sortLabel = new JLabel("Rendezés:");
        sortLabel.setFont(BOLD_FONT);
        sortLabel.setForeground(TEXT_DARK);
        controlRow.add(sortLabel);

        sortComboBox = new JComboBox<>(new String[]{
                "Rendszám szerint",
                "Évjárat szerint (legújabb elöl)",
                "Effektív napi díj szerint"
        });
        sortComboBox.setFont(BASE_FONT);
        sortComboBox.addActionListener(e -> refreshTable());
        controlRow.add(sortComboBox);

        JLabel strategyLabel = new JLabel("Díjszabás:");
        strategyLabel.setFont(BOLD_FONT);
        strategyLabel.setForeground(TEXT_DARK);
        controlRow.add(strategyLabel);

        strategyComboBox = new JComboBox<>(new String[]{
                "Normál díjszabás",
                "Hosszú távú bérlés (7+ nap: -20%)"
        });
        strategyComboBox.setFont(BASE_FONT);
        strategyComboBox.addActionListener(e -> updateStrategy());
        controlRow.add(strategyComboBox);

        toolbarCard.add(searchRow);
        toolbarCard.add(controlRow);
        topWrapper.add(toolbarCard, BorderLayout.SOUTH);

        add(topWrapper, BorderLayout.NORTH);

        // --- 2. KÖZÉPSŐ TÁBLÁZAT ---
        String[] columns = {"Típus", "Rendszám", "Márka", "Évjárat", "Felszereltség", "Napi díj (Ft)", "Részletek"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        vehicleTable = new JTable(tableModel);
        styleTable(vehicleTable);

        // Dupla kattintás egy sorra -> gyors szerkesztés
        vehicleTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && vehicleTable.getSelectedRow() != -1) {
                    openEditVehicleDialog();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(vehicleTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        scrollPane.getViewport().setBackground(Color.WHITE);

        JPanel tableWrapper = new JPanel(new BorderLayout());
        tableWrapper.setBackground(BG_COLOR);
        tableWrapper.setBorder(new EmptyBorder(14, 18, 10, 18));
        tableWrapper.add(scrollPane, BorderLayout.CENTER);
        add(tableWrapper, BorderLayout.CENTER);

        // --- 3. ALSÓ GOMBSOR ---
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(CARD_BG);
        bottomPanel.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 0, 0, 0, BORDER_COLOR),
                new EmptyBorder(10, 18, 10, 18)
        ));

        JPanel leftButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftButtons.setOpaque(false);

        JButton addButton = createStyledButton("+ Új jármű", PRIMARY_COLOR);
        JButton editButton = createStyledButton("Szerkesztés", SECONDARY_COLOR);
        JButton removeButton = createStyledButton("Törlés", DANGER_COLOR);
        JButton calcButton = createStyledButton("Bérleti díj & Extrák", PRIMARY_COLOR);

        addButton.addActionListener(e -> openAddVehicleDialog());
        editButton.addActionListener(e -> openEditVehicleDialog());
        removeButton.addActionListener(e -> removeSelectedVehicle());
        calcButton.addActionListener(e -> calculateSelectedRental());

        leftButtons.add(addButton);
        leftButtons.add(editButton);
        leftButtons.add(removeButton);
        leftButtons.add(calcButton);

        JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightButtons.setOpaque(false);

        JButton sampleButton = createStyledButton("Mintaadatok", SECONDARY_COLOR);
        JButton saveButton = createStyledButton("Mentés", SUCCESS_COLOR);

        sampleButton.addActionListener(e -> loadSampleData());
        saveButton.addActionListener(e -> saveData(true));

        rightButtons.add(sampleButton);
        rightButtons.add(saveButton);

        bottomPanel.add(leftButtons, BorderLayout.WEST);
        bottomPanel.add(rightButtons, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        loadInitialData();
        refreshTable();
    }

    private void applySystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }

    private void styleTable(JTable table) {
        table.setFont(BASE_FONT);
        table.setForeground(TEXT_DARK);
        table.setRowHeight(32);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER_COLOR);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(SELECTION_BG);
        table.setSelectionForeground(TEXT_DARK);
        table.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = table.getTableHeader();
        header.setFont(BOLD_FONT);
        header.setBackground(new Color(241, 245, 249));
        header.setForeground(TEXT_DARK);
        header.setPreferredSize(new Dimension(header.getWidth(), 36));
        header.setBorder(new MatteBorder(0, 0, 1, 0, BORDER_COLOR));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT_COLOR);
                }
                if (column == 1) {
                    setFont(BOLD_FONT);
                } else {
                    setFont(BASE_FONT);
                }
                setHorizontalAlignment(column == 3 || column == 5 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                return c;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        // Oszlopszélességek finomhangolása
        table.getColumnModel().getColumn(0).setPreferredWidth(100);
        table.getColumnModel().getColumn(1).setPreferredWidth(95);
        table.getColumnModel().getColumn(2).setPreferredWidth(185);
        table.getColumnModel().getColumn(3).setPreferredWidth(70);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
        table.getColumnModel().getColumn(5).setPreferredWidth(105);
        table.getColumnModel().getColumn(6).setPreferredWidth(190);
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = getModel().isPressed() ? bgColor.darker()
                        : getModel().isRollover() ? bgColor.brighter() : bgColor;
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(BOLD_FONT);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(8, 16, 8, 16));
        return button;
    }

    private void loadInitialData() {
        try {
            fleetService.loadFleet();
        } catch (IOException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    "Nem sikerült betölteni a meglévő adatokat: " + ex.getMessage(),
                    "Figyelmeztetés", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void updateStrategy() {
        if (strategyComboBox.getSelectedIndex() == 0) {
            fleetService.setPricingStrategy(new StandardPricingStrategy());
        } else {
            fleetService.setPricingStrategy(new LongTermPricingStrategy());
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);

        List<Vehicle> sorted = switch (sortComboBox.getSelectedIndex()) {
            case 1 -> fleetService.getSortedByYearDescending();
            case 2 -> fleetService.getSortedByDailyRate();
            default -> fleetService.getSortedByLicensePlate();
        };

        String typeCode = switch (typeFilterComboBox.getSelectedIndex()) {
            case 1 -> "CAR";
            case 2 -> "BUS";
            case 3 -> "TRUCK";
            default -> "ALL";
        };

        List<Vehicle> filtered = fleetService.searchVehicles(searchField.getText(), typeCode, sorted);

        for (Vehicle v : filtered) {
            tableModel.addRow(new Object[]{
                    getVehicleTypeName(v),
                    v.getLicensePlate(),
                    v.getBrand(),
                    v.getYear(),
                    v.getEquipmentLevel().getDisplayName(),
                    String.format("%,.0f", v.calculateDailyRate()),
                    getVehicleDetails(v)
            });
        }

        statusLabel.setText("Találatok: " + filtered.size() + " / " + sorted.size());
    }

    private String getVehicleTypeName(Vehicle v) {
        if (v instanceof Car) return "Személyautó";
        if (v instanceof Bus) return "Busz";
        if (v instanceof Truck) return "Teherautó";
        return v.getClass().getSimpleName();
    }

    private String getVehicleDetails(Vehicle v) {
        if (v instanceof Car car) {
            return car.getPassengerCapacity() + " fő, " + (car.isAutomatic() ? "automata" : "manuális");
        } else if (v instanceof Bus bus) {
            return bus.getPassengerCapacity() + " fő, " + (bus.hasAirConditioning() ? "klímás" : "klíma nélkül");
        } else if (v instanceof Truck truck) {
            return String.format("Max %,.0f kg", truck.getMaxLoadKg());
        }
        return "";
    }

    private void openAddVehicleDialog() {
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Személyautó (Car)", "Busz (Bus)", "Teherautó (Truck)"});
        JTextField plateField = new JTextField();
        JTextField brandField = new JTextField();
        JTextField yearField = new JTextField("2024");
        JTextField rateField = new JTextField("15000");
        JComboBox<EquipmentLevel> levelBox = new JComboBox<>(EquipmentLevel.values());

        JLabel extra1Label = new JLabel("Férőhelyek száma (1-9):");
        JTextField extra1Field = new JTextField("5");
        JCheckBox extra2Check = new JCheckBox("Automata váltó");

        typeBox.addActionListener(e -> {
            int idx = typeBox.getSelectedIndex();
            if (idx == 0) {
                extra1Label.setText("Férőhelyek száma (1-9):");
                extra1Field.setText("5");
                extra2Check.setText("Automata váltó");
                extra2Check.setVisible(true);
            } else if (idx == 1) {
                extra1Label.setText("Férőhelyek száma (10-100):");
                extra1Field.setText("45");
                extra2Check.setText("Klímás");
                extra2Check.setVisible(true);
            } else {
                extra1Label.setText("Max. terhelhetőség (kg):");
                extra1Field.setText("10000");
                extra2Check.setVisible(false);
            }
        });

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.setBorder(new EmptyBorder(6, 6, 6, 6));
        panel.add(new JLabel("Típus:"));
        panel.add(typeBox);
        panel.add(new JLabel("Rendszám:"));
        panel.add(plateField);
        panel.add(new JLabel("Márka:"));
        panel.add(brandField);
        panel.add(new JLabel("Évjárat:"));
        panel.add(yearField);
        panel.add(new JLabel("Alap napi díj (Ft):"));
        panel.add(rateField);
        panel.add(new JLabel("Felszereltség:"));
        panel.add(levelBox);
        panel.add(extra1Label);
        panel.add(extra1Field);
        panel.add(new JLabel("Opció:"));
        panel.add(extra2Check);

        int result = JOptionPane.showConfirmDialog(this, panel, "Új jármű felvétele",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String plate = plateField.getText();
                String brand = brandField.getText();
                int year = Integer.parseInt(yearField.getText().trim());
                double baseRate = Double.parseDouble(rateField.getText().trim().replace(",", "."));
                EquipmentLevel level = (EquipmentLevel) levelBox.getSelectedItem();

                Vehicle vehicle = switch (typeBox.getSelectedIndex()) {
                    case 0 -> new Car(plate, brand, year, baseRate, level,
                            Integer.parseInt(extra1Field.getText().trim()), extra2Check.isSelected());
                    case 1 -> new Bus(plate, brand, year, baseRate, level,
                            Integer.parseInt(extra1Field.getText().trim()), extra2Check.isSelected());
                    default -> new Truck(plate, brand, year, baseRate, level,
                            Double.parseDouble(extra1Field.getText().trim().replace(",", ".")));
                };

                fleetService.addVehicle(vehicle);
                refreshTable();
            } catch (DuplicateLicensePlateException | IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Hiba", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openEditVehicleDialog() {
        int selectedRow = vehicleTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Válassz ki egy járművet a táblázatból!");
            return;
        }

        String plate = (String) tableModel.getValueAt(selectedRow, 1);
        try {
            Vehicle vehicle = fleetService.findByLicensePlate(plate);

            JTextField rateField = new JTextField(String.format("%.0f", vehicle.getBaseDailyRate()));
            JComboBox<EquipmentLevel> levelBox = new JComboBox<>(EquipmentLevel.values());
            levelBox.setSelectedItem(vehicle.getEquipmentLevel());

            JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
            panel.setBorder(new EmptyBorder(6, 6, 6, 6));
            panel.add(new JLabel("Rendszám:"));
            panel.add(new JLabel(vehicle.getLicensePlate()));
            panel.add(new JLabel("Márka:"));
            panel.add(new JLabel(vehicle.getBrand()));
            panel.add(new JLabel("Új alap napi díj (Ft):"));
            panel.add(rateField);
            panel.add(new JLabel("Új felszereltség:"));
            panel.add(levelBox);

            int result = JOptionPane.showConfirmDialog(this, panel, "Jármű szerkesztése",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (result == JOptionPane.OK_OPTION) {
                double newRate = Double.parseDouble(rateField.getText().trim().replace(",", "."));
                EquipmentLevel newLevel = (EquipmentLevel) levelBox.getSelectedItem();

                fleetService.updateVehicle(plate, newRate, newLevel);
                refreshTable();
            }
        } catch (VehicleNotFoundException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Hiba", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removeSelectedVehicle() {
        int selectedRow = vehicleTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Válassz ki egy járművet a táblázatból!");
            return;
        }
        String plate = (String) tableModel.getValueAt(selectedRow, 1);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Biztosan törlöd ezt a járművet? (" + plate + ")",
                "Törlés megerősítése", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                fleetService.removeVehicle(plate);
                refreshTable();
            } catch (VehicleNotFoundException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Hiba", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void calculateSelectedRental() {
        int selectedRow = vehicleTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Válassz ki egy járművet a táblázatból!");
            return;
        }

        String plate = (String) tableModel.getValueAt(selectedRow, 1);

        JTextField daysField = new JTextField("5");
        JCheckBox gpsCheck = new JCheckBox("GPS navigáció (+2 000 Ft/nap)");
        JCheckBox seatCheck = new JCheckBox("Gyerekülés (+1 500 Ft/nap)");
        JCheckBox insuranceCheck = new JCheckBox("Teljes körű biztosítás (+5 000 Ft/nap)");

        JPanel panel = new JPanel(new GridLayout(0, 1, 6, 6));
        panel.setBorder(new EmptyBorder(6, 6, 6, 6));
        panel.add(new JLabel("Bérlés időtartama (nap):"));
        panel.add(daysField);
        panel.add(new JLabel("Választható extrák:"));
        panel.add(gpsCheck);
        panel.add(seatCheck);
        panel.add(insuranceCheck);

        int result = JOptionPane.showConfirmDialog(this, panel, "Bérleti díj kalkuláció - " + plate,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                int days = Integer.parseInt(daysField.getText().trim());
                Vehicle vehicle = fleetService.findByLicensePlate(plate);

                RentalOption rental = new BaseRental(vehicle, days, fleetService.getPricingStrategy());
                if (gpsCheck.isSelected()) {
                    rental = new GpsDecorator(rental);
                }
                if (seatCheck.isSelected()) {
                    rental = new ChildSeatDecorator(rental);
                }
                if (insuranceCheck.isSelected()) {
                    rental = new FullInsuranceDecorator(rental);
                }

                double finalCost = Vehicle.roundPrice(rental.getCost());
                String msg = String.format("%s%n%nVégösszeg: %,.0f Ft",
                        rental.getDescription(), finalCost);
                JOptionPane.showMessageDialog(this, msg, "Bérleti díj összegzés", JOptionPane.INFORMATION_MESSAGE);
            } catch (VehicleNotFoundException | IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Hiba", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadSampleData() {
        Vehicle[] samples = {
                new Car("ABC-123", "Toyota Corolla", 2022, 12000, EquipmentLevel.COMFORT, 5, true),
                new Bus("BUS-500", "Mercedes Tourismo", 2020, 45000, EquipmentLevel.PREMIUM, 50, true),
                new Truck("TRK-999", "Volvo FH", 2021, 30000, EquipmentLevel.BASIC, 12000)
        };
        int added = 0;
        for (Vehicle v : samples) {
            try {
                fleetService.addVehicle(v);
                added++;
            } catch (DuplicateLicensePlateException ignored) {
            }
        }
        refreshTable();
        JOptionPane.showMessageDialog(this, added + " db minta jármű betöltve.");
    }

    private void saveData(boolean showConfirmation) {
        try {
            fleetService.saveFleet();
            if (showConfirmation) {
                JOptionPane.showMessageDialog(this, "Adatok sikeresen elmentve.");
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Hiba a mentés során: " + ex.getMessage(),
                    "Hiba", JOptionPane.ERROR_MESSAGE);
        }
    }
}