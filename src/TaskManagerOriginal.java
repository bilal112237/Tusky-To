import com.toedter.calendar.JDateChooser;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.io.*;
import java.sql.Time;
import java.text.SimpleDateFormat;
import java.time.LocalTime;
import java.util.Date;
import java.util.Locale;

public class TaskManagerOriginal {

    static TaskManagerOriginal app = new TaskManagerOriginal();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TaskManagerOriginal::createUI);
    }

    private static DefaultTableModel model;
    private static JTable table;
    private static JFrame frame;
    private static JScrollPane scrollPane;
    final static boolean[] alarmSet = {false};
    final static LocalTime[] alarmTime = {null};
    final static Timer[] alarmTimer = {null};


    //Initializing Table & Table Designing
    static void initializeTable(){
        String[] columns = {"Tasks Status", "Task Title", "Due Date", "Due Time"};
        model = new DefaultTableModel(columns, 0) {
            @Override
             public Class<?> getColumnClass(int columnIndex){
                if (columnIndex == 0) return Boolean.class;
                return String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column){
                return column == 0; // Only checkbox column editable
            }

        };

        table = new JTable(model);
        table.getModel().addTableModelListener(e -> {
            int row = e.getFirstRow();
            int col = e.getColumn();

            // Check if checkbox column (column 0) was changed
            if (col == 0) {
                saveAllTasks(); // save entire table to CSV again
            }
        });

        scrollPane = new JScrollPane(table);

        //Table styling
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setBackground(Color.WHITE);

        // Load and scale the icons
        ImageIcon checkIcon = new ImageIcon(app.getClass().getResource("/resources/images/tusky-check.png"));
        ImageIcon uncheckIcon = new ImageIcon(app.getClass().getResource("/resources/images/tusky-uncheck.png"));

        Image checkedImg = checkIcon.getImage().getScaledInstance(18, 18, Image.SCALE_SMOOTH);
        Image uncheckedImg = uncheckIcon.getImage().getScaledInstance(18, 18, Image.SCALE_SMOOTH);

        ImageIcon finalCheckedIcon = new ImageIcon(checkedImg);
        ImageIcon finalUncheckedIcon = new ImageIcon(uncheckedImg);

        table.setDefaultRenderer(Boolean.class, new TableCellRenderer() {
            JCheckBox checkbox = new JCheckBox();

            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {

                boolean checked = Boolean.TRUE.equals(value);
                checkbox.setSelected(checked);

                // Set flat checkbox look
                checkbox.setHorizontalAlignment(SwingConstants.CENTER);
                checkbox.setOpaque(true);
                checkbox.setBorderPainted(false);
                checkbox.setContentAreaFilled(false);

                // Set custom icons
                checkbox.setIcon(finalUncheckedIcon);
                checkbox.setSelectedIcon(finalCheckedIcon);
                checkbox.setBackground(Color.WHITE);

                return checkbox;
            }
        });

        // FIX flicker when clicking checkbox
        JCheckBox editCheckbox = new JCheckBox();
        editCheckbox.setHorizontalAlignment(SwingConstants.CENTER);
        editCheckbox.setOpaque(false);
        editCheckbox.setBorderPainted(false);
        editCheckbox.setContentAreaFilled(false);
        editCheckbox.setIcon(finalUncheckedIcon);
        editCheckbox.setSelectedIcon(finalCheckedIcon);

        table.getColumnModel().getColumn(0).setCellEditor(new DefaultCellEditor(editCheckbox));

        // Customize the table header
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(0, 38, 77)); // Navy background
        header.setForeground(Color.WHITE);          // White text
        header.setFont(new Font("Segoe UI", Font.BOLD, 14)); // Modern font
        header.setPreferredSize(new Dimension(100, 30)); // Optional: increase height

        // Reading File
        try{
            BufferedReader reader = new BufferedReader(new FileReader("tasks.csv"));
            String line;
            while((line = reader.readLine()) != null){
                String  [] data = new String [4];
                data = line.split(","); // Stores the values after separating them from the commas
                boolean isCompleted = data[0].equalsIgnoreCase("true");
                model.addRow(new Object[]{ isCompleted, data[1], data[2] ,data[3]});
            }
        }catch (FileNotFoundException e){
            JOptionPane.showMessageDialog(frame,"Could Not Find Tasks File!!!","FILE NOT FOUND",JOptionPane.WARNING_MESSAGE);
        }catch (IOException e){
            JOptionPane.showMessageDialog(frame,"Could Not Read File!!!","FILE NOT FOUND",JOptionPane.WARNING_MESSAGE);
        }

    }

    private static void createUI() {
        frame = new JFrame("Tusky-To");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 500);
        frame.setMinimumSize(new Dimension(500, 400));
        frame.setLocationRelativeTo(null);

        //Import initializers
        ImageIcon tuskyIcon = new ImageIcon(app.getClass().getResource("/resources/images/Group-8.png"));

        Color navy = new Color(0, 38, 77);
        Color white = Color.WHITE;

        Font font = new Font("Segoe UI", Font.PLAIN, 14);
        Font buttonFont = new Font("Segoe UI", Font.BOLD, 14);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(white);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.weightx = 1;

        JLabel taskLabel = new JLabel("Task Title:");
        taskLabel.setFont(font);
        taskLabel.setForeground(navy);
        gbc.gridx = 0;
        gbc.gridy = 0;
        mainPanel.add(taskLabel, gbc);

        JTextField taskField = new JTextField();
        taskField.setFont(font);
        taskField.setBorder(BorderFactory.createLineBorder(navy, 1));
        gbc.gridx = 1;
        gbc.gridy = 0;
        mainPanel.add(taskField, gbc);

        JLabel dateLabel = new JLabel("Due Date:");
        dateLabel.setFont(font);
        dateLabel.setForeground(navy);
        gbc.gridx = 0;
        gbc.gridy = 1;
        mainPanel.add(dateLabel, gbc);

        ImageIcon Icon = new ImageIcon(app.getClass().getResource("/resources/images/calendar.png"));
        Image scaledImg = Icon.getImage().getScaledInstance(19,19,Image.SCALE_SMOOTH);
        ImageIcon calendar = new ImageIcon(scaledImg);

        JDateChooser dateChooser = new JDateChooser();
        dateChooser.setIcon(calendar);
        dateChooser.setBorder(BorderFactory.createLineBorder(navy));
        dateChooser.setDateFormatString("dd MMM yyyy");
        dateChooser.setFont(font);
        gbc.gridx = 1;
        gbc.gridy = 1;
        mainPanel.add(dateChooser, gbc);

        JLabel timeLabel = new JLabel("Due Time:");
        timeLabel.setFont(font);
        timeLabel.setForeground(navy);
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(timeLabel, gbc);

        JSpinner timeSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor timeEditor = new JSpinner.DateEditor(timeSpinner, "hh:mm a");
        timeSpinner.setBorder(BorderFactory.createLineBorder(navy));
        timeSpinner.setEditor(timeEditor);
        gbc.gridx = 1;
        gbc.gridy = 2;
        timeSpinner.setFont(font);
        mainPanel.add(timeSpinner, gbc);

        JButton addButton = new JButton("Add Task");
        JButton delButton = new JButton("Delete Task");

        styleButton(addButton, navy, white, buttonFont);
        styleButton(delButton, navy, white, buttonFont);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setBackground(white);
        buttonPanel.add(addButton);
        buttonPanel.add(delButton);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        mainPanel.add(buttonPanel, gbc);

        initializeTable();

        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setGridColor(navy);
        table.setRowHeight(23);
        table.setBackground(Color.WHITE);

        Image scaledImage = tuskyIcon.getImage().getScaledInstance(32,32, Image.SCALE_SMOOTH);
        frame.setIconImage(scaledImage);

        frame.setLayout(new BorderLayout());
        frame.add(mainPanel, BorderLayout.NORTH);
        frame.add(scrollPane, BorderLayout.CENTER);

        addButton.addActionListener(e -> {
            String task = taskField.getText();
            Date dueDate = dateChooser.getDate();
            String dueTime = new SimpleDateFormat("hh:mm a").format((Date) timeSpinner.getValue());

            if (task.trim().isEmpty() || dueDate == null) {
                JOptionPane.showMessageDialog(frame, "Task and Date cannot be empty!");
                return;
            }
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH);
            String formattedDate = sdf.format(dueDate);

            model.addRow(new Object[]{ false, task, formattedDate,dueTime });

            try (FileWriter fw = new FileWriter("resources/tasks.csv", true)) {
                fw.append("false").append(",").append(task).append(",").append(formattedDate).append(",").append(dueTime).append("\n");
            } catch (IOException ex) {
                ex.printStackTrace();
            }

            taskField.setText("");
            dateChooser.setDate(null);
        });


        delButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();

            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(frame, "Please select a task to delete.");
                return;
            }

            model.removeRow(selectedRow);
            saveAllTasks();
        });
        frame.setVisible(true);
    }

    private static void saveAllTasks() {
        try  {
            FileWriter fw = new FileWriter("tasks.csv");
            for (int i = 0; i < model.getRowCount(); i++) {
                String task = (String) model.getValueAt(i, 1);
                String date = (String) model.getValueAt(i, 2);
                String time = (String) model.getValueAt(i, 3);
                boolean isComplete = (Boolean)model.getValueAt(i, 0);
                String status = (isComplete)? "true":"false";
                fw.append(status).append(",").append(task).append(",").append(date).append(",").append(time).append("\n");
            }
            fw.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void styleButton(JButton button, Color bg, Color fg, Font font) {
        button.setFocusable(false);
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFont(font);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
    }
}
