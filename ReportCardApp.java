import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.Border;

public class ReportCardApp extends JFrame implements ActionListener {
    private static final String FILE_NAME = "students.txt";
    private String[] subjects = {"Mathematics", "Computer Science", "Physics", "English", "Data Structures"};

    private Color navyColor = new Color(27, 54, 93);
    private Color creamColor = new Color(253, 251, 247);
    private Color altRowColor = new Color(243, 239, 230);
    private Color goldColor = new Color(197, 160, 89);
    private Color passGreen = new Color(22, 128, 60);
    private Color failRed = new Color(185, 28, 28);

    private ArrayList<Student> list;
    private boolean isRefreshing = false;

    private JComboBox<String> studentCombo;
    private JTextField searchField;
    private JButton searchBtn;

    private JTextField rollField;
    private JTextField nameField;
    private JTextField semField;
    private JTextField[] markFields;
    private JLabel[] statusLabels;

    private JLabel totalLabel;
    private JLabel percentLabel;
    private JLabel gradeLabel;
    private JLabel resultLabel;

    private JButton clearBtn;
    private JButton addBtn;
    private JButton updateBtn;
    private JButton deleteBtn;

    public ReportCardApp() {
        setTitle("Student Result Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(740, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // top control bar with dropdown and roll no search
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        topBar.setBackground(altRowColor);
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, goldColor));

        JLabel selectLbl = new JLabel("Select Student:");
        selectLbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        selectLbl.setForeground(navyColor);
        studentCombo = new JComboBox<String>();
        studentCombo.setPreferredSize(new Dimension(200, 26));
        studentCombo.setBackground(Color.WHITE);
        studentCombo.addActionListener(this);

        JLabel searchLbl = new JLabel("Roll No:");
        searchLbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        searchLbl.setForeground(navyColor);
        searchField = new JTextField(10);
        searchBtn = createStyledButton("Search");
        searchBtn.addActionListener(this);

        topBar.add(selectLbl);
        topBar.add(studentCombo);
        topBar.add(searchLbl);
        topBar.add(searchField);
        topBar.add(searchBtn);
        add(topBar, BorderLayout.NORTH);

        // outer padding around the printed report card
        JPanel outerPanel = new JPanel(new BorderLayout());
        outerPanel.setBackground(new Color(232, 228, 218));
        outerPanel.setBorder(BorderFactory.createEmptyBorder(14, 18, 10, 18));

        // double-line certificate border (navy + gold)
        Border outerLine = BorderFactory.createLineBorder(navyColor, 3);
        Border gap = BorderFactory.createEmptyBorder(3, 3, 3, 3);
        Border innerLine = BorderFactory.createLineBorder(goldColor, 2);
        Border cardBorder = BorderFactory.createCompoundBorder(outerLine, BorderFactory.createCompoundBorder(gap, innerLine));

        JPanel cardPanel = new JPanel(new BorderLayout());
        cardPanel.setBackground(creamColor);
        cardPanel.setBorder(cardBorder);

        // header + student info inside top of card
        JPanel cardTop = new JPanel(new BorderLayout());
        cardTop.setBackground(creamColor);

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        headerPanel.setBackground(navyColor);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, goldColor),
                BorderFactory.createEmptyBorder(14, 12, 14, 12)
        ));

        JLabel collegeLabel = new JLabel("ST. XAVIER'S INSTITUTE OF TECHNOLOGY", SwingConstants.CENTER);
        collegeLabel.setFont(new Font("Serif", Font.BOLD, 20));
        collegeLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("OFFICIAL STUDENT REPORT CARD", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        subtitleLabel.setForeground(goldColor);

        headerPanel.add(collegeLabel);
        headerPanel.add(subtitleLabel);

        // student info section
        JPanel infoPanel = new JPanel(new GridLayout(2, 2, 18, 10));
        infoPanel.setBackground(creamColor);
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, goldColor),
                BorderFactory.createEmptyBorder(14, 20, 14, 20)
        ));

        rollField = new JTextField();
        nameField = new JTextField();
        semField = new JTextField();

        infoPanel.add(makeInfoCell("Roll No:", rollField));
        infoPanel.add(makeInfoCell("Student Name:", nameField));
        infoPanel.add(makeInfoCell("Semester / Branch:", semField));

        JPanel sessionCell = new JPanel(new BorderLayout(8, 0));
        sessionCell.setBackground(creamColor);
        JLabel sessionKey = new JLabel("Academic Session:");
        sessionKey.setFont(new Font("SansSerif", Font.BOLD, 12));
        sessionKey.setForeground(navyColor);
        sessionKey.setPreferredSize(new Dimension(120, 26));
        JLabel sessionVal = new JLabel("2025 - 2026 (Regular)");
        sessionVal.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sessionCell.add(sessionKey, BorderLayout.WEST);
        sessionCell.add(sessionVal, BorderLayout.CENTER);
        infoPanel.add(sessionCell);

        cardTop.add(headerPanel, BorderLayout.NORTH);
        cardTop.add(infoPanel, BorderLayout.CENTER);
        cardPanel.add(cardTop, BorderLayout.NORTH);

        // marks table
        JPanel tableWrapper = new JPanel(new BorderLayout());
        tableWrapper.setBackground(creamColor);
        tableWrapper.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JPanel marksGrid = new JPanel(new GridLayout(6, 4, 0, 0));
        marksGrid.setBackground(creamColor);
        marksGrid.setBorder(BorderFactory.createLineBorder(navyColor, 1));

        String[] headers = {"Subject Name", "Max Marks", "Marks Obtained", "Status"};
        for (int i = 0; i < headers.length; i++) {
            JLabel h = new JLabel(headers[i], SwingConstants.CENTER);
            h.setFont(new Font("SansSerif", Font.BOLD, 13));
            h.setForeground(Color.WHITE);
            h.setOpaque(true);
            h.setBackground(navyColor);
            h.setBorder(BorderFactory.createLineBorder(goldColor, 1));
            marksGrid.add(h);
        }

        markFields = new JTextField[5];
        statusLabels = new JLabel[5];
        Font rowFont = new Font("SansSerif", Font.PLAIN, 13);

        for (int i = 0; i < 5; i++) {
            Color rowBg = (i % 2 == 0) ? creamColor : altRowColor;
            Border cellBorder = BorderFactory.createLineBorder(new Color(205, 198, 182), 1);

            JLabel subLbl = new JLabel("  " + subjects[i]);
            subLbl.setFont(rowFont);
            subLbl.setOpaque(true);
            subLbl.setBackground(rowBg);
            subLbl.setBorder(cellBorder);
            marksGrid.add(subLbl);

            JLabel maxLbl = new JLabel("100", SwingConstants.CENTER);
            maxLbl.setFont(rowFont);
            maxLbl.setOpaque(true);
            maxLbl.setBackground(rowBg);
            maxLbl.setBorder(cellBorder);
            marksGrid.add(maxLbl);

            markFields[i] = new JTextField();
            markFields[i].setHorizontalAlignment(SwingConstants.CENTER);
            markFields[i].setFont(rowFont);
            markFields[i].setBackground(rowBg);
            markFields[i].setBorder(cellBorder);
            marksGrid.add(markFields[i]);

            statusLabels[i] = new JLabel("-", SwingConstants.CENTER);
            statusLabels[i].setFont(new Font("SansSerif", Font.BOLD, 12));
            statusLabels[i].setOpaque(true);
            statusLabels[i].setBackground(rowBg);
            statusLabels[i].setBorder(cellBorder);
            marksGrid.add(statusLabels[i]);
        }

        tableWrapper.add(marksGrid, BorderLayout.CENTER);
        cardPanel.add(tableWrapper, BorderLayout.CENTER);

        // summary footer + signature line
        JPanel footerContainer = new JPanel(new BorderLayout(0, 10));
        footerContainer.setBackground(creamColor);
        footerContainer.setBorder(BorderFactory.createEmptyBorder(0, 20, 14, 20));

        JPanel summaryBox = new JPanel(new GridLayout(2, 2, 16, 8));
        summaryBox.setBackground(altRowColor);
        summaryBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(goldColor, 1),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));

        Font sumFont = new Font("SansSerif", Font.BOLD, 13);
        totalLabel = new JLabel("Total Marks: - / 500");
        totalLabel.setFont(sumFont);
        totalLabel.setForeground(navyColor);

        percentLabel = new JLabel("Percentage: -");
        percentLabel.setFont(sumFont);
        percentLabel.setForeground(navyColor);

        gradeLabel = new JLabel("Grade: -");
        gradeLabel.setFont(sumFont);
        gradeLabel.setForeground(navyColor);

        resultLabel = new JLabel("Final Result: -");
        resultLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        resultLabel.setForeground(navyColor);

        summaryBox.add(totalLabel);
        summaryBox.add(percentLabel);
        summaryBox.add(gradeLabel);
        summaryBox.add(resultLabel);

        JPanel sigPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 2));
        sigPanel.setBackground(creamColor);
        JPanel sigBlock = new JPanel(new GridLayout(2, 1, 0, 2));
        sigBlock.setBackground(creamColor);
        JLabel sigLine = new JLabel("____________________________", SwingConstants.CENTER);
        sigLine.setForeground(navyColor);
        JLabel sigText = new JLabel("Controller of Examinations", SwingConstants.CENTER);
        sigText.setFont(new Font("Serif", Font.ITALIC, 12));
        sigText.setForeground(navyColor);
        sigBlock.add(sigLine);
        sigBlock.add(sigText);
        sigPanel.add(sigBlock);

        footerContainer.add(summaryBox, BorderLayout.CENTER);
        footerContainer.add(sigPanel, BorderLayout.SOUTH);
        cardPanel.add(footerContainer, BorderLayout.SOUTH);

        outerPanel.add(cardPanel, BorderLayout.CENTER);
        add(outerPanel, BorderLayout.CENTER);

        // bottom buttons
        JPanel controlBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 10));
        controlBar.setBackground(altRowColor);
        controlBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, goldColor));

        clearBtn = createStyledButton("Clear / New");
        addBtn = createStyledButton("Add Student");
        updateBtn = createStyledButton("Update");
        deleteBtn = createStyledButton("Delete");

        clearBtn.addActionListener(this);
        addBtn.addActionListener(this);
        updateBtn.addActionListener(this);
        deleteBtn.addActionListener(this);

        controlBar.add(clearBtn);
        controlBar.add(addBtn);
        controlBar.add(updateBtn);
        controlBar.add(deleteBtn);
        add(controlBar, BorderLayout.SOUTH);

        // load existing file or create 4 sample students on first run
        File dataFile = new File(FILE_NAME);
        if (!dataFile.exists()) {
            list = new ArrayList<Student>();
            addSampleStudents();
            saveAllStudents();
        } else {
            loadStudents();
        }

        if (!list.isEmpty()) {
            refreshDropdown(list.get(0).getRollNo());
            displayStudent(list.get(0));
        } else {
            refreshDropdown(null);
            clearFields();
        }

        setVisible(true);
    }

    private JPanel makeInfoCell(String labelText, JTextField field) {
        JPanel cell = new JPanel(new BorderLayout(8, 0));
        cell.setBackground(creamColor);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(navyColor);
        lbl.setPreferredSize(new Dimension(120, 26));
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 175, 165), 1),
                BorderFactory.createEmptyBorder(2, 6, 2, 6)
        ));
        cell.add(lbl, BorderLayout.WEST);
        cell.add(field, BorderLayout.CENTER);
        return cell;
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(navyColor);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(goldColor, 1),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));
        return btn;
    }

    private void addSampleStudents() {
        list.add(new Student("101", "Aarav Sharma", "Sem 3 - CSE", new int[]{92, 95, 89, 91, 94}));
        list.add(new Student("102", "Priya Patel", "Sem 3 - CSE", new int[]{84, 88, 79, 86, 82}));
        list.add(new Student("103", "Rohan Verma", "Sem 3 - IT", new int[]{72, 68, 75, 70, 66}));
        list.add(new Student("104", "Kabir Mehta", "Sem 3 - CSE", new int[]{65, 32, 70, 58, 60}));
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == studentCombo) {
            if (isRefreshing) {
                return;
            }
            int index = studentCombo.getSelectedIndex();
            if (index >= 0 && index < list.size()) {
                displayStudent(list.get(index));
            }
        } else if (e.getSource() == searchBtn) {
            handleSearch();
        } else if (e.getSource() == clearBtn) {
            clearFields();
        } else if (e.getSource() == addBtn) {
            handleAdd();
        } else if (e.getSource() == updateBtn) {
            handleUpdate();
        } else if (e.getSource() == deleteBtn) {
            handleDelete();
        }
    }

    private void refreshDropdown(String selectRoll) {
        isRefreshing = true;
        studentCombo.removeAllItems();
        int selectedIndex = -1;
        for (int i = 0; i < list.size(); i++) {
            Student s = list.get(i);
            studentCombo.addItem(s.getRollNo() + " - " + s.getName());
            if (selectRoll != null && s.getRollNo().equalsIgnoreCase(selectRoll)) {
                selectedIndex = i;
            }
        }
        studentCombo.setSelectedIndex(selectedIndex);
        isRefreshing = false;
    }

    private Student readStudentFromFields() {
        String roll = rollField.getText().trim();
        String name = nameField.getText().trim();
        String sem = semField.getText().trim();

        if (roll.isEmpty() || name.isEmpty() || sem.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in Roll No, Student Name, and Semester / Branch.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        if (roll.contains(",") || name.contains(",") || sem.contains(",")) {
            JOptionPane.showMessageDialog(this, "Commas are not allowed in text fields.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        int[] marks = new int[5];
        for (int i = 0; i < 5; i++) {
            String text = markFields[i].getText().trim();
            if (text.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter marks for " + subjects[i] + ".", "Input Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }
            try {
                int m = Integer.parseInt(text);
                if (m < 0 || m > 100) {
                    JOptionPane.showMessageDialog(this, "Marks for " + subjects[i] + " must be between 0 and 100.", "Invalid Marks", JOptionPane.ERROR_MESSAGE);
                    return null;
                }
                marks[i] = m;
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid number for " + subjects[i] + ".", "Invalid Marks", JOptionPane.ERROR_MESSAGE);
                return null;
            }
        }

        return new Student(roll, name, sem, marks);
    }

    private void displayStudent(Student s) {
        rollField.setText(s.getRollNo());
        nameField.setText(s.getName());
        semField.setText(s.getSemester());

        int[] marks = s.getMarks();
        for (int i = 0; i < 5; i++) {
            markFields[i].setText(String.valueOf(marks[i]));
            if (marks[i] >= 40) {
                statusLabels[i].setText("PASS");
                statusLabels[i].setForeground(passGreen);
            } else {
                statusLabels[i].setText("FAIL");
                statusLabels[i].setForeground(failRed);
            }
        }

        totalLabel.setText("Total Marks: " + s.getTotal() + " / 500");
        percentLabel.setText("Percentage: " + String.format("%.2f", s.getPercentage()) + "%");
        gradeLabel.setText("Grade: " + s.getGrade());
        resultLabel.setText("Final Result: " + s.getResult());

        if (s.getResult().equals("PASS")) {
            resultLabel.setForeground(passGreen);
        } else {
            resultLabel.setForeground(failRed);
        }
    }

    private void clearFields() {
        rollField.setText("");
        nameField.setText("");
        semField.setText("");
        searchField.setText("");
        for (int i = 0; i < 5; i++) {
            markFields[i].setText("");
            statusLabels[i].setText("-");
            statusLabels[i].setForeground(navyColor);
        }
        totalLabel.setText("Total Marks: - / 500");
        percentLabel.setText("Percentage: -");
        gradeLabel.setText("Grade: -");
        resultLabel.setText("Final Result: -");
        resultLabel.setForeground(navyColor);

        isRefreshing = true;
        studentCombo.setSelectedIndex(-1);
        isRefreshing = false;

        rollField.requestFocus();
    }

    private void loadStudents() {
        list = new ArrayList<Student>();
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return;
        }

        try {
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    Student s = Student.fromFileLine(line);
                    if (s != null) {
                        list.add(s);
                    }
                }
            }
            reader.close();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading file: " + ex.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveAllStudents() {
        try {
            PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME));
            for (int i = 0; i < list.size(); i++) {
                writer.println(list.get(i).toFileLine());
            }
            writer.close();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error saving file: " + ex.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleSearch() {
        String roll = searchField.getText().trim();
        if (roll.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Roll No to search.", "Search Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        for (int i = 0; i < list.size(); i++) {
            Student s = list.get(i);
            if (s.getRollNo().equalsIgnoreCase(roll)) {
                refreshDropdown(s.getRollNo());
                displayStudent(s);
                return;
            }
        }

        JOptionPane.showMessageDialog(this, "No student found with Roll No: " + roll, "Not Found", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleAdd() {
        Student s = readStudentFromFields();
        if (s == null) {
            return;
        }

        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getRollNo().equalsIgnoreCase(s.getRollNo())) {
                JOptionPane.showMessageDialog(this, "Roll No " + s.getRollNo() + " already exists. Use Update to modify.", "Duplicate Roll No", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        list.add(s);
        saveAllStudents();
        refreshDropdown(s.getRollNo());
        displayStudent(s);
        JOptionPane.showMessageDialog(this, "Student added and report card saved!", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleUpdate() {
        Student updated = readStudentFromFields();
        if (updated == null) {
            return;
        }

        int foundIndex = -1;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getRollNo().equalsIgnoreCase(updated.getRollNo())) {
                foundIndex = i;
                break;
            }
        }

        if (foundIndex == -1) {
            JOptionPane.showMessageDialog(this, "Roll No " + updated.getRollNo() + " not found. Click Add Student for new records.", "Not Found", JOptionPane.ERROR_MESSAGE);
            return;
        }

        list.set(foundIndex, updated);
        saveAllStudents();
        refreshDropdown(updated.getRollNo());
        displayStudent(updated);
        JOptionPane.showMessageDialog(this, "Student record updated!", "Updated", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleDelete() {
        String roll = rollField.getText().trim();
        if (roll.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select or enter a Roll No to delete.", "Delete Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int foundIndex = -1;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getRollNo().equalsIgnoreCase(roll)) {
                foundIndex = i;
                break;
            }
        }

        if (foundIndex == -1) {
            JOptionPane.showMessageDialog(this, "No student found with Roll No: " + roll, "Not Found", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Delete record for " + list.get(foundIndex).getName() + " (Roll No: " + roll + ")?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            list.remove(foundIndex);
            saveAllStudents();
            if (!list.isEmpty()) {
                refreshDropdown(list.get(0).getRollNo());
                displayStudent(list.get(0));
            } else {
                refreshDropdown(null);
                clearFields();
            }
            JOptionPane.showMessageDialog(this, "Student record deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public static void main(String[] args) {
        new ReportCardApp();
    }
}
