package com.edaizpechi.ui;

import com.edaizpechi.model.Employee;
import com.edaizpechi.service.EmployeeService;
import com.edaizpechi.ui.components.StyledButton;

import javax.swing.*;
import java.awt.*;

/**
 * Окно входа в систему
 */
public class LoginWindow extends JDialog {
    private final EmployeeService employeeService;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private Employee loggedInEmployee = null;
    
    public LoginWindow(EmployeeService employeeService) {
        this.employeeService = employeeService;
        
        setTitle("Вход в систему - ЕДА ИЗ ПЕЧИ");
        setModal(true);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(500, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        
        initializeComponents();
    }
    
    private void initializeComponents() {
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                // Градиентный фон
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(41, 128, 185),
                    0, getHeight(), new Color(142, 68, 173)
                );
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new GridBagLayout());
        
        JPanel loginPanel = new JPanel();
        loginPanel.setLayout(new BoxLayout(loginPanel, BoxLayout.Y_AXIS));
        loginPanel.setBackground(Color.WHITE);
        loginPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));
        
        // Иконка
        JLabel iconLabel = new JLabel(AppIcon.createImageIcon(80));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Заголовок
        JLabel titleLabel = new JLabel("ЕДА ИЗ ПЕЧИ");
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        titleLabel.setForeground(new Color(41, 128, 185));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitleLabel = new JLabel("Вход в систему");
        subtitleLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(127, 140, 141));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Поля ввода
        JPanel fieldsPanel = new JPanel(new GridLayout(2, 1, 10, 15));
        fieldsPanel.setOpaque(false);
        fieldsPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        usernameField = new JTextField();
        usernameField.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        
        passwordField = new JPasswordField();
        passwordField.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        
        JPanel usernamePanel = new JPanel(new BorderLayout(5, 5));
        usernamePanel.setOpaque(false);
        JLabel usernameLabel = new JLabel("👤 Логин:");
        usernameLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        usernamePanel.add(usernameLabel, BorderLayout.NORTH);
        usernamePanel.add(usernameField, BorderLayout.CENTER);
        
        JPanel passwordPanel = new JPanel(new BorderLayout(5, 5));
        passwordPanel.setOpaque(false);
        JLabel passwordLabel = new JLabel("🔒 Пароль:");
        passwordLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        passwordPanel.add(passwordLabel, BorderLayout.NORTH);
        passwordPanel.add(passwordField, BorderLayout.CENTER);
        
        fieldsPanel.add(usernamePanel);
        fieldsPanel.add(passwordPanel);
        
        // Кнопка входа
        StyledButton loginButton = StyledButton.createSuccessButton("🔓 Войти");
        loginButton.setPreferredSize(new Dimension(200, 45));
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.addActionListener(e -> login());
        
        // Подсказка
        JLabel hintLabel = new JLabel("<html><center>По умолчанию:<br>admin / admin</center></html>");
        hintLabel.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 11));
        hintLabel.setForeground(new Color(149, 165, 166));
        hintLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Сборка панели
        loginPanel.add(iconLabel);
        loginPanel.add(Box.createVerticalStrut(15));
        loginPanel.add(titleLabel);
        loginPanel.add(Box.createVerticalStrut(5));
        loginPanel.add(subtitleLabel);
        loginPanel.add(fieldsPanel);
        loginPanel.add(loginButton);
        loginPanel.add(Box.createVerticalStrut(15));
        loginPanel.add(hintLabel);
        
        // Оборачиваем в ScrollPane на случай маленького экрана
        JScrollPane scrollPane = new JScrollPane(loginPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        
        mainPanel.add(scrollPane);
        add(mainPanel);
        
        // Enter для входа
        passwordField.addActionListener(e -> login());
    }
    
    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Введите логин и пароль!", 
                "Ошибка", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Проверка учетных данных
        Employee employee = employeeService.authenticate(username, password);
        
        if (employee != null) {
            loggedInEmployee = employee;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, 
                "Неверный логин или пароль!", 
                "Ошибка входа", 
                JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            passwordField.requestFocus();
        }
    }
    
    public Employee getLoggedInEmployee() {
        return loggedInEmployee;
    }
}
