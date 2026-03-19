import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

public class Main {
    private EmployeeManager manager = new EmployeeManager();

    private JFrame frame;
    private JTable employeeTable;
    private DefaultTableModel tableModel;
    private JTextField nameField;
    private JTextField ageField;
    private JTextField positionField;
    private JTextField salaryField;


    private JButton addButton;
    private JButton deleteButton;
    private JButton showButton;
    private JButton clearButton;
    private JButton saveButton;

    public Main() {
        loadFromFile();
        createWindow();
        setupWindowListener();
    }

    private void createWindow() {
        frame = new JFrame("Учёт сотрудников");
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setSize(800, 500);
        frame.setLayout(new BorderLayout(10, 10));

        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Данные сотрудника"));

        inputPanel.add(new JLabel("ФИО:"));
        nameField = new JTextField();
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("Возраст:"));
        ageField = new JTextField();
        inputPanel.add(ageField);

        inputPanel.add(new JLabel("Должность:"));
        positionField = new JTextField();
        inputPanel.add(positionField);

        inputPanel.add(new JLabel("Зарплата:"));
        salaryField = new JTextField();
        inputPanel.add(salaryField);

        inputPanel.add(new JLabel(""));
        inputPanel.add(new JLabel(""));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        buttonPanel.setBorder(BorderFactory.createTitledBorder("Действия"));

        addButton = new JButton("Добавить");
        addButton.addActionListener(e -> addEmployee());

        deleteButton = new JButton("Удалить");
        deleteButton.addActionListener(e -> deleteEmployee());

        showButton = new JButton("Показать всех");
        showButton.addActionListener(e -> showAll());

        clearButton = new JButton("Очистить поля");
        clearButton.addActionListener(e -> clearFields());

        saveButton = new JButton("Сохранить");
        saveButton.addActionListener(e -> saveToFile());

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(showButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(saveButton);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Список сотрудников"));

        String[] columns = {"ФИО", "Возраст", "Должность", "Зарплата"};
        tableModel = new DefaultTableModel(columns, 0);
        employeeTable = new JTable(tableModel);
        employeeTable.setFillsViewportHeight(true);
        employeeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(employeeTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(inputPanel, BorderLayout.WEST);
        topPanel.add(buttonPanel, BorderLayout.CENTER);

        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(tablePanel, BorderLayout.CENTER);

        frame.setVisible(true);
    }

    private void setupWindowListener() {
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int result = JOptionPane.showConfirmDialog(
                        frame,
                        "Сохранить изменения перед выходом?",
                        "Выход",
                        JOptionPane.YES_NO_CANCEL_OPTION
                );

                if (result == JOptionPane.YES_OPTION) {
                    saveToFile();
                    System.exit(0);
                } else if (result == JOptionPane.NO_OPTION) {
                    System.exit(0);
                }
            }
        });
    }

    private void addEmployee() {
        try {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Введите ФИО", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int age = Integer.parseInt(ageField.getText().trim());
            if (age <= 0 || age > 100) {
                JOptionPane.showMessageDialog(frame, "Возраст должен быть от 1 до 100", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String position = positionField.getText().trim();
            if (position.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Введите должность", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double salary = Double.parseDouble(salaryField.getText().trim());
            if (salary <= 0) {
                JOptionPane.showMessageDialog(frame, "Зарплата должна быть положительной", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Employee emp = new Employee(name, age, position, salary);
            manager.add(emp);

            JOptionPane.showMessageDialog(frame, "Сотрудник добавлен", "Успех", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            showAll();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(frame, "Ошибка ввода чисел", "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteEmployee() {
        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Введите ФИО для удаления ", "Ошибка", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int result = JOptionPane.showConfirmDialog(
                frame,
                "Удалить сотрудника '" + name + "'?",
                "Подтверждение удаления",
                JOptionPane.YES_NO_OPTION
        );

        if (result == JOptionPane.YES_OPTION) {
            if (manager.remove(name)) {
                JOptionPane.showMessageDialog(frame, "Сотрудник удалён ", "Успех", JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                showAll();
            } else {
                JOptionPane.showMessageDialog(frame, "Сотрудник не найден ", "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showAll() {
        tableModel.setRowCount(0);
        var list = manager.getAll();

        for (Employee e : list) {
            Object[] row = {
                    e.getName(),
                    e.getAge(),
                    e.getPosition(),
                    String.format("%.2f", e.getSalary())
            };
            tableModel.addRow(row);
        }
    }

    private void saveToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter("employees.txt"))) {
            var list = manager.getAll();
            for (Employee e : list) {
                writer.println(e.toFileString());
            }
            JOptionPane.showMessageDialog(frame, "Данные сохранены!", "Успех", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Ошибка сохранения: " + e.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadFromFile() {
        try (BufferedReader reader = new BufferedReader(new FileReader("employees.txt"))) {
            manager.clear();
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    manager.add(Employee.fromFileString(line));
                }
            }
        } catch (FileNotFoundException e) {
        } catch (IOException e) {
            System.out.println("Ошибка загрузки: " + e.getMessage());
        }
    }

    private void clearFields() {
        nameField.setText("");
        ageField.setText("");
        positionField.setText("");
        salaryField.setText("");
        employeeTable.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main());
    }
}