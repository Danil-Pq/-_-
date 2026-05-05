import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

class Expense {
    String category;
    double amount;
    String description;
    Date date;
    
    public Expense(String category, double amount, String description) {
        this.category = category;
        this.amount = amount;
        this.description = description;
        this.date = new Date();
    }
}

public class MoneyTrackGUI extends JFrame {
    private List<Expense> expenses = new ArrayList<>();
    private JPanel cardsPanel;
    private CardLayout cardLayout;
    private JTable historyTable;
    private DefaultTableModel tableModel;
    private JLabel totalLabel;
    private ChartPanel statsChartPanel;
    private JPanel mainPanel;
    private JPanel headerPanel;
    private JPanel navPanel;
    private JPanel addPanel;
    private JPanel historyPanel;
    private JPanel statsPanel;
    private JButton themeToggleBtn;
    private JLabel budgetStatusLabel;
    private JProgressBar budgetProgressBar;
    private double monthlyBudget = 0;
    private JTextField budgetField;
    
    private javax.swing.Timer reminderTimer;
    private boolean isDarkTheme = false;  // Светлая тема по умолчанию (чёрный текст)
    
    private String[] categories = {"Еда", "Транспорт", "Развлечения", "ЖКХ", "Здоровье", "Другое"};
    private Color[] categoryColors = {
        new Color(255, 99, 132), new Color(54, 162, 235), new Color(255, 206, 86),
        new Color(75, 192, 192), new Color(153, 102, 255), new Color(255, 159, 64)
    };
    
    // Цвета для тёмной темы
    private final Color DARK_BG = new Color(18, 18, 18);
    private final Color DARK_SECONDARY = new Color(30, 30, 35);
    private final Color DARK_INPUT = new Color(60, 60, 65);
    private final Color DARK_TEXT = Color.WHITE;
    private final Color DARK_BORDER = new Color(50, 50, 55);
    private final Color DARK_TABLE_HEADER = new Color(40, 40, 45);
    
    // Цвета для светлой темы (ВСЁ ЧЁРНОЕ НА БЕЛОМ)
    private final Color LIGHT_BG = new Color(245, 245, 250);
    private final Color LIGHT_SECONDARY = Color.WHITE;
    private final Color LIGHT_INPUT = Color.WHITE;
    private final Color LIGHT_TEXT = Color.BLACK;      // ЧЁРНЫЙ текст
    private final Color LIGHT_BORDER = new Color(200, 200, 210);
    private final Color LIGHT_TABLE_HEADER = new Color(230, 230, 235);
    
    private JComboBox<String> categoryCombo;
    private JTextField amountField;
    private JTextField descField;
    
    public MoneyTrackGUI() {
        setTitle("MoneyTrack Premium - Учёт расходов");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 850);
        setLocationRelativeTo(null);
        
        mainPanel = new JPanel(new BorderLayout());
        setContentPane(mainPanel);
        
        loadData();
        createAllComponents();
        applyTheme();
        startReminder();
        setVisible(true);
        showWelcomeMessage();
    }
    
    private void startReminder() {
        reminderTimer = new javax.swing.Timer(3600000, e -> {
            if (!expenses.isEmpty()) {
                double todayTotal = getTodayTotal();
                if (todayTotal > 0) {
                    showTrayNotification("Напоминание", 
                        String.format("Сегодня вы потратили %,.2f руб", todayTotal));
                }
            }
        });
        reminderTimer.start();
    }
    
    private double getTodayTotal() {
        Date today = new Date();
        double total = 0;
        for (Expense e : expenses) {
            if (isSameDay(e.date, today)) total += e.amount;
        }
        return total;
    }
    
    private boolean isSameDay(Date d1, Date d2) {
        return String.format("%td.%tm.%ty", d1, d1, d1)
            .equals(String.format("%td.%tm.%ty", d2, d2, d2));
    }
    
    private void showTrayNotification(String title, String message) {
        if (SystemTray.isSupported()) {
            try {
                SystemTray tray = SystemTray.getSystemTray();
                Image image = Toolkit.getDefaultToolkit().createImage("");
                TrayIcon trayIcon = new TrayIcon(image, "MoneyTrack");
                tray.add(trayIcon);
                trayIcon.displayMessage(title, message, TrayIcon.MessageType.INFO);
                tray.remove(trayIcon);
            } catch (Exception e) {}
        }
    }
    
    private void showWelcomeMessage() {
        JOptionPane.showMessageDialog(this,
            "Добро пожаловать в MoneyTrack Premium!\n\n" +
            "Новые возможности:\n" +
            "• Бюджет на месяц с визуальным прогрессом\n" +
            "• Экспорт отчётов в CSV\n" +
            "• Ежедневные напоминания\n" +
            "• Советы по экономии\n" +
            "• Тёмная/светлая тема",
            "Добро пожаловать", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void createAllComponents() {
        headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        cardLayout = new CardLayout();
        cardsPanel = new JPanel(cardLayout);
        
        addPanel = createAddExpensePanel();
        historyPanel = createHistoryPanel();
        statsPanel = createStatsPanel();
        
        cardsPanel.add(addPanel, "add");
        cardsPanel.add(historyPanel, "history");
        cardsPanel.add(statsPanel, "stats");
        
        mainPanel.add(cardsPanel, BorderLayout.CENTER);
        
        navPanel = createNavPanel();
        mainPanel.add(navPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setPreferredSize(new Dimension(1200, 90));
        header.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        
        JPanel leftPanel = new JPanel(new GridLayout(2, 1));
        leftPanel.setOpaque(false);
        
        JLabel title = new JLabel("MoneyTrack Premium");
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(Color.BLACK);  // ЧЁРНЫЙ текст
        
        JLabel subtitle = new JLabel("Умный учёт финансов | Аналитика | Отчёты | Советы");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitle.setForeground(Color.DARK_GRAY);
        
        leftPanel.add(title);
        leftPanel.add(subtitle);
        header.add(leftPanel, BorderLayout.WEST);
        
        JPanel centerPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        centerPanel.setOpaque(false);
        centerPanel.setPreferredSize(new Dimension(300, 70));
        
        JLabel budgetLabel = new JLabel("Бюджет на месяц");
        budgetLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        budgetLabel.setForeground(Color.DARK_GRAY);
        
        budgetProgressBar = new JProgressBar(0, 100);
        budgetProgressBar.setStringPainted(true);
        budgetProgressBar.setForeground(new Color(0, 200, 100));
        
        budgetStatusLabel = new JLabel("Бюджет не установлен");
        budgetStatusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        budgetStatusLabel.setForeground(Color.DARK_GRAY);
        
        centerPanel.add(budgetLabel);
        centerPanel.add(budgetProgressBar);
        centerPanel.add(budgetStatusLabel);
        header.add(centerPanel, BorderLayout.CENTER);
        
        themeToggleBtn = new JButton("Тёмная тема");
        themeToggleBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        themeToggleBtn.setBackground(Color.LIGHT_GRAY);
        themeToggleBtn.setForeground(Color.BLACK);  // ЧЁРНЫЙ текст
        themeToggleBtn.setFocusPainted(false);
        themeToggleBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        themeToggleBtn.addActionListener(e -> toggleTheme());
        
        JPanel rightPanel = new JPanel();
        rightPanel.setOpaque(false);
        rightPanel.add(themeToggleBtn);
        header.add(rightPanel, BorderLayout.EAST);
        
        return header;
    }
    
    private JPanel createNavPanel() {
        JPanel nav = new JPanel(new GridLayout(1, 4, 15, 15));
        nav.setBorder(BorderFactory.createEmptyBorder(15, 30, 25, 30));
        
        JButton addBtn = createNavButton("ДОБАВИТЬ", new Color(0, 200, 100), Color.BLACK);
        JButton historyBtn = createNavButton("ИСТОРИЯ", new Color(0, 150, 200), Color.BLACK);
        JButton statsBtn = createNavButton("СТАТИСТИКА", new Color(155, 89, 182), Color.BLACK);
        JButton budgetBtn = createNavButton("БЮДЖЕТ", new Color(255, 140, 0), Color.BLACK);
        
        addBtn.addActionListener(e -> cardLayout.show(cardsPanel, "add"));
        historyBtn.addActionListener(e -> {
            updateHistoryTable();
            cardLayout.show(cardsPanel, "history");
        });
        statsBtn.addActionListener(e -> {
            updateStatsChart();
            cardLayout.show(cardsPanel, "stats");
        });
        budgetBtn.addActionListener(e -> showBudgetDialog());
        
        nav.add(addBtn);
        nav.add(historyBtn);
        nav.add(statsBtn);
        nav.add(budgetBtn);
        
        return nav;
    }
    
    private JButton createNavButton(String text, Color bgColor, Color textColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bgColor);
        btn.setForeground(textColor);  // ЧЁРНЫЙ текст
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
    
    private void showBudgetDialog() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        JLabel label = new JLabel("Месячный бюджет (руб):");
        label.setForeground(Color.BLACK);
        panel.add(label);
        budgetField = new JTextField(String.valueOf(monthlyBudget > 0 ? monthlyBudget : ""));
        panel.add(budgetField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, 
            "Установить бюджет", JOptionPane.OK_CANCEL_OPTION);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                monthlyBudget = Double.parseDouble(budgetField.getText());
                updateBudgetDisplay();
                saveData();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Введите корректную сумму!");
            }
        }
    }
    
    private void updateBudgetDisplay() {
        if (monthlyBudget > 0) {
            double total = getCurrentMonthTotal();
            int percent = (int) ((total / monthlyBudget) * 100);
            budgetProgressBar.setValue(Math.min(percent, 100));
            budgetProgressBar.setString(String.format("%.0f / %.0f руб (%.0f%%)", total, monthlyBudget, percent));
            
            if (total > monthlyBudget) {
                budgetProgressBar.setForeground(new Color(255, 80, 80));
                budgetStatusLabel.setText("ПРЕВЫШЕНИЕ БЮДЖЕТА!");
                budgetStatusLabel.setForeground(new Color(255, 80, 80));
            } else {
                budgetProgressBar.setForeground(new Color(0, 200, 100));
                budgetStatusLabel.setText(String.format("Осталось: %,.2f руб", monthlyBudget - total));
                budgetStatusLabel.setForeground(new Color(0, 150, 75));
            }
        } else {
            budgetProgressBar.setValue(0);
            budgetProgressBar.setString("Бюджет не установлен");
            budgetStatusLabel.setText("Нажмите 'Бюджет' для настройки");
            budgetStatusLabel.setForeground(Color.DARK_GRAY);
        }
    }
    
    private double getCurrentMonthTotal() {
        Date now = new Date();
        double total = 0;
        for (Expense e : expenses) {
            if (e.date.getMonth() == now.getMonth() && e.date.getYear() == now.getYear()) {
                total += e.amount;
            }
        }
        return total;
    }
    
    private JPanel createAddExpensePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(50, 80, 50, 80));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JLabel title = new JLabel("НОВЫЙ РАСХОД");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.BLACK);  // ЧЁРНЫЙ текст
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);
        
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        JLabel catLabel = new JLabel("КАТЕГОРИЯ:");
        catLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        catLabel.setForeground(Color.BLACK);  // ЧЁРНЫЙ текст
        panel.add(catLabel, gbc);
        
        categoryCombo = new JComboBox<>(categories);
        categoryCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        categoryCombo.setBackground(Color.WHITE);
        categoryCombo.setForeground(Color.BLACK);
        gbc.gridx = 1;
        panel.add(categoryCombo, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel amountLabel = new JLabel("СУММА (РУБ):");
        amountLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        amountLabel.setForeground(Color.BLACK);  // ЧЁРНЫЙ текст
        panel.add(amountLabel, gbc);
        
        amountField = new JTextField();
        amountField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        amountField.setBackground(Color.WHITE);
        amountField.setForeground(Color.BLACK);
        gbc.gridx = 1;
        panel.add(amountField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 3;
        JLabel descLabel = new JLabel("ОПИСАНИЕ:");
        descLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        descLabel.setForeground(Color.BLACK);  // ЧЁРНЫЙ текст
        panel.add(descLabel, gbc);
        
        descField = new JTextField();
        descField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descField.setBackground(Color.WHITE);
        descField.setForeground(Color.BLACK);
        gbc.gridx = 1;
        panel.add(descField, gbc);
        
        // Быстрые суммы
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JPanel quickPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        quickPanel.setOpaque(false);
        
        int[] quickAmounts = {100, 500, 1000, 2000, 5000};
        Color[] btnColors = {
            new Color(255, 100, 100), new Color(255, 165, 0),
            new Color(0, 150, 200), new Color(100, 200, 100),
            new Color(180, 100, 200)
        };
        
        for (int i = 0; i < quickAmounts.length; i++) {
            int amt = quickAmounts[i];
            JButton quickBtn = new JButton(String.format("%d руб", amt));
            quickBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
            quickBtn.setBackground(btnColors[i]);
            quickBtn.setForeground(Color.BLACK);  // ЧЁРНЫЙ текст
            quickBtn.setFocusPainted(false);
            quickBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY, 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
            ));
            quickBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            quickBtn.addActionListener(e -> amountField.setText(String.valueOf(amt)));
            quickPanel.add(quickBtn);
        }
        panel.add(quickPanel, gbc);
        
        // Совет дня
        gbc.gridy = 5;
        JPanel tipPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        tipPanel.setOpaque(false);
        String[] tips = {
            "Совет: Откладывайте 10% от каждой суммы!",
            "Совет: Сравнивайте цены перед покупкой",
            "Совет: Используйте кэшбек карты",
            "Совет: Планируйте крупные покупки заранее"
        };
        JLabel tipLabel = new JLabel(tips[new Random().nextInt(tips.length)]);
        tipLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        tipLabel.setForeground(Color.DARK_GRAY);
        tipPanel.add(tipLabel);
        panel.add(tipPanel, gbc);
        
        // Кнопка сохранения
        gbc.gridy = 6;
        JButton submitBtn = new JButton("СОХРАНИТЬ РАСХОД");
        submitBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        submitBtn.setBackground(new Color(0, 200, 100));
        submitBtn.setForeground(Color.BLACK);  // ЧЁРНЫЙ текст
        submitBtn.setFocusPainted(false);
        submitBtn.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        submitBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        submitBtn.addActionListener(e -> addExpense());
        panel.add(submitBtn, gbc);
        
        return panel;
    }
    
    private void addExpense() {
        try {
            String category = (String) categoryCombo.getSelectedItem();
            double amount = Double.parseDouble(amountField.getText());
            String description = descField.getText();
            if (description.isEmpty()) description = "Без описания";
            
            expenses.add(new Expense(category, amount, description));
            amountField.setText("");
            descField.setText("");
            
            updateBudgetDisplay();
            saveData();
            
            JOptionPane.showMessageDialog(this, 
                "Расход добавлен!\n\nКатегория: " + category + 
                "\nСумма: " + String.format("%,.2f", amount) + " руб", 
                "Успех", JOptionPane.INFORMATION_MESSAGE);
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, 
                "Ошибка!\nВведите корректную сумму (цифрами)", 
                "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        String[] columns = {"Дата", "Категория", "Сумма", "Описание"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        historyTable = new JTable(tableModel);
        historyTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        historyTable.setRowHeight(40);
        historyTable.setForeground(Color.BLACK);  // ЧЁРНЫЙ текст
        historyTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        historyTable.getTableHeader().setForeground(Color.BLACK);
        
        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 180)));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(15, 10, 10, 10));
        bottomPanel.setOpaque(false);
        
        totalLabel = new JLabel("Всего потрачено: 0 руб");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        totalLabel.setForeground(new Color(0, 150, 75));  // Зелёный для суммы
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton exportBtn = new JButton("Экспорт CSV");
        exportBtn.setBackground(new Color(0, 150, 200));
        exportBtn.setForeground(Color.BLACK);  // ЧЁРНЫЙ текст
        exportBtn.setFocusPainted(false);
        exportBtn.addActionListener(e -> exportToCSV());
        
        JButton clearBtn = new JButton("Очистить всё");
        clearBtn.setBackground(new Color(255, 100, 100));
        clearBtn.setForeground(Color.BLACK);  // ЧЁРНЫЙ текст
        clearBtn.setFocusPainted(false);
        clearBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Вы уверены? Вся история будет удалена!", 
                "Подтверждение", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                expenses.clear();
                updateHistoryTable();
                updateStatsChart();
                updateBudgetDisplay();
                saveData();
            }
        });
        
        buttonPanel.add(exportBtn);
        buttonPanel.add(clearBtn);
        
        bottomPanel.add(totalLabel, BorderLayout.WEST);
        bottomPanel.add(buttonPanel, BorderLayout.EAST);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void exportToCSV() {
        try {
            String filename = "MoneyTrack_export_" + 
                LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".csv";
            PrintWriter writer = new PrintWriter(new File(filename));
            writer.println("Дата,Категория,Сумма,Описание");
            for (Expense e : expenses) {
                writer.printf("%s,%s,%.2f,%s%n",
                    String.format("%td.%tm.%ty", e.date, e.date, e.date),
                    e.category, e.amount, e.description);
            }
            writer.close();
            JOptionPane.showMessageDialog(this, 
                "Отчёт экспортирован!\nФайл: " + filename, 
                "Экспорт", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Ошибка при экспорте!");
        }
    }
    
    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel title = new JLabel("Статистика расходов", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.BLACK);  // ЧЁРНЫЙ текст
        panel.add(title, BorderLayout.NORTH);
        
        statsChartPanel = new ChartPanel();
        panel.add(statsChartPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void updateHistoryTable() {
        tableModel.setRowCount(0);
        double total = 0;
        for (Expense e : expenses) {
            tableModel.addRow(new Object[]{
                String.format("%td.%tm.%ty", e.date, e.date, e.date),
                e.category,
                String.format("%,.2f руб", e.amount),
                e.description
            });
            total += e.amount;
        }
        totalLabel.setText(String.format("Всего потрачено: %,.2f руб", total));
    }
    
    private void updateStatsChart() {
        Map<String, Double> categoryTotals = new HashMap<>();
        double total = 0;
        for (Expense e : expenses) {
            categoryTotals.put(e.category, categoryTotals.getOrDefault(e.category, 0.0) + e.amount);
            total += e.amount;
        }
        
        List<String> labels = new ArrayList<>();
        List<Double> values = new ArrayList<>();
        List<Color> colorsList = new ArrayList<>();
        
        for (int i = 0; i < categories.length; i++) {
            double amount = categoryTotals.getOrDefault(categories[i], 0.0);
            if (amount > 0) {
                labels.add(categories[i]);
                values.add(amount);
                colorsList.add(categoryColors[i % categoryColors.length]);
            }
        }
        
        statsChartPanel.setData(labels, values, colorsList, total);
        statsChartPanel.repaint();
    }
    
    private void toggleTheme() {
        isDarkTheme = !isDarkTheme;
        applyTheme();
    }
    
    private void applyTheme() {
        Color bg, secondary, input, text, border, tableHeader;
        
        if (isDarkTheme) {
            bg = DARK_BG;
            secondary = DARK_SECONDARY;
            input = DARK_INPUT;
            text = DARK_TEXT;
            border = DARK_BORDER;
            tableHeader = DARK_TABLE_HEADER;
            themeToggleBtn.setText("Светлая тема");
            themeToggleBtn.setBackground(new Color(60, 60, 65));
            themeToggleBtn.setForeground(Color.WHITE);
        } else {
            bg = LIGHT_BG;
            secondary = LIGHT_SECONDARY;
            input = LIGHT_INPUT;
            text = LIGHT_TEXT;
            border = LIGHT_BORDER;
            tableHeader = LIGHT_TABLE_HEADER;
            themeToggleBtn.setText("Тёмная тема");
            themeToggleBtn.setBackground(Color.LIGHT_GRAY);
            themeToggleBtn.setForeground(Color.BLACK);
        }
        
        mainPanel.setBackground(bg);
        cardsPanel.setBackground(bg);
        headerPanel.setBackground(new Color(240, 240, 245));
        navPanel.setBackground(bg);
        
        if (addPanel != null) {
            addPanel.setBackground(bg);
            categoryCombo.setBackground(input);
            categoryCombo.setForeground(text);
            amountField.setBackground(input);
            amountField.setForeground(text);
            descField.setBackground(input);
            descField.setForeground(text);
        }
        
        if (historyPanel != null) {
            historyPanel.setBackground(bg);
            historyTable.setBackground(secondary);
            historyTable.setForeground(text);
            historyTable.setGridColor(border);
            historyTable.getTableHeader().setBackground(tableHeader);
            historyTable.getTableHeader().setForeground(text);
        }
        
        if (statsPanel != null) {
            statsPanel.setBackground(bg);
            statsChartPanel.setBackground(bg);
            statsChartPanel.repaint();
        }
        
        SwingUtilities.updateComponentTreeUI(mainPanel);
    }
    
    private void saveData() {
        try {
            ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("moneyTrack.dat"));
            oos.writeObject(expenses);
            oos.writeDouble(monthlyBudget);
            oos.close();
        } catch (IOException e) {}
    }
    
    private void loadData() {
        try {
            ObjectInputStream ois = new ObjectInputStream(new FileInputStream("moneyTrack.dat"));
            expenses = (List<Expense>) ois.readObject();
            monthlyBudget = ois.readDouble();
            ois.close();
            updateBudgetDisplay();
        } catch (IOException | ClassNotFoundException e) {}
    }
    
    class ChartPanel extends JPanel {
        private List<String> labels = new ArrayList<>();
        private List<Double> values = new ArrayList<>();
        private List<Color> colors = new ArrayList<>();
        private double total = 0;
        
        public void setData(List<String> labels, List<Double> values, List<Color> colors, double total) {
            this.labels = labels;
            this.values = values;
            this.colors = colors;
            this.total = total;
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int width = getWidth();
            int height = getHeight();
            
            if (values.isEmpty()) {
                g2d.setColor(Color.DARK_GRAY);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 18));
                String msg = "Нет данных для отображения";
                FontMetrics fm = g2d.getFontMetrics();
                int x = (width - fm.stringWidth(msg)) / 2;
                int y = height / 2;
                g2d.drawString(msg, x, y);
                return;
            }
            
            int chartSize = Math.min(width - 320, height - 100);
            int chartX = 50;
            int chartY = 50;
            
            g2d.setColor(new Color(0, 0, 0, 30));
            g2d.fillOval(chartX + 5, chartY + 5, chartSize, chartSize);
            
            double startAngle = 0;
            for (int i = 0; i < values.size(); i++) {
                double angle = 360.0 * (values.get(i) / total);
                g2d.setColor(colors.get(i));
                g2d.fillArc(chartX, chartY, chartSize, chartSize, (int) startAngle, (int) angle);
                startAngle += angle;
            }
            
            int legendX = chartX + chartSize + 40;
            int legendY = chartY;
            
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 18));
            g2d.drawString("Категории:", legendX, legendY);
            
            int itemY = legendY + 35;
            for (int i = 0; i < labels.size(); i++) {
                g2d.setColor(colors.get(i));
                g2d.fillRoundRect(legendX, itemY - 18, 18, 18, 4, 4);
                g2d.setColor(Color.BLACK);
                g2d.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                double percent = (values.get(i) / total) * 100;
                g2d.drawString(String.format("%s: %,.0f руб (%.1f%%)", labels.get(i), values.get(i), percent), legendX + 30, itemY);
                itemY += 30;
            }
            
            g2d.setColor(new Color(0, 150, 75));
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g2d.drawString(String.format("ИТОГО: %,.2f руб", total), legendX, itemY + 25);
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {}
            new MoneyTrackGUI();
        });
    }
}