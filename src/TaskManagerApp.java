import com.toedter.calendar.JDateChooser;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TaskManagerApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TaskManagerApp::createUI);
    }

    private static DefaultTableModel model;
    private static JTable table;
    private static JFrame frame;
    private static JScrollPane scrollPane;

    final static Color navy = new Color(0, 38, 77);
    final static Color white = Color.white;

    static void initializeTable(){
        String[] columns = {"Completed Tasks", "Task", "Due Date"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        scrollPane = new JScrollPane(table);

        try{
            BufferedReader reader = new BufferedReader(new FileReader("tasks.csv"));
            String line;
            while((line = reader.readLine()) != null){
                String  [] data;
                data = line.split(",");

                if (data[0].equals("false"))
                    data[0] = "Incomplete";
                else
                    data[0] = "Completed";
                model.addRow( data );
            }
        }catch (FileNotFoundException e){
            JOptionPane.showMessageDialog(frame,"Could Not Find Tasks File!!!");
        }catch (IOException e){
            JOptionPane.showMessageDialog(frame,"Could Not Read File!!!");
        }
    }

    private static void createUI() {
        frame = new JFrame("Tusky-To");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 500);
        frame.setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(white);
        mainPanel.setLayout(null);

        JLabel taskLabel = new JLabel("Task Title:");
        taskLabel.setBounds(30, 30, 80, 25);
        mainPanel.add(taskLabel);

        JTextField taskField = new JTextField();
        taskField.setBounds(120, 30, 200, 25);
        mainPanel.add(taskField);

        JLabel dateLabel = new JLabel("Due Date:");
        dateLabel.setBounds(30, 70, 80, 25);
        mainPanel.add(dateLabel);

        JDateChooser dateChooser = new JDateChooser();
        dateChooser.setDateFormatString("dd MMM yyyy");
        dateChooser.setBounds(120, 70, 200, 25);
        mainPanel.add(dateChooser);

        JButton addButton = new JButton("Add Task");
        addButton.setBounds(120, 110, 100, 30);
        mainPanel.add(addButton);

        JButton delButton = new JButton("Delete Task");
        delButton.setBounds(230, 110, 120, 30);
        mainPanel.add(delButton);

        styleButton(navy,white,addButton);
        styleButton(navy,white,delButton);

        initializeTable();

        scrollPane.setBounds(30, 160, 520, 250);
        mainPanel.add(scrollPane);

        frame.setLayout(null);
        mainPanel.setBounds(0, 0, 600, 450);
        frame.add(mainPanel);

        addButton.addActionListener(e -> {
            String task = taskField.getText();
            Date dueDate = dateChooser.getDate();

            if (task.trim().isEmpty() || dueDate == null) {
                JOptionPane.showMessageDialog(frame, "Task and Date cannot be empty!");
                return;
            }

            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH);
            String formattedDate = sdf.format(dueDate);

            model.addRow(new Object[]{"Incomplete", task, formattedDate});

            try (FileWriter fw = new FileWriter("tasks.csv", true)) {
                fw.append("false").append(",").append(task).append(",").append(formattedDate).append("\n");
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
        try (FileWriter fw = new FileWriter("tasks.csv")) {
            for (int i = 0; i < model.getRowCount(); i++) {
                String task = (String) model.getValueAt(i, 1);
                String date = (String) model.getValueAt(i, 2);
                String status = model.getValueAt(i, 0).equals("Completed") ? "true" : "false";
                fw.append(status).append(",").append(task).append(",").append(date).append("\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void styleButton(Color navy, Color white,JButton b){
        b.setFont(new Font("Arial",Font.BOLD,13));
        b.setBackground(navy);
        b.setForeground(white);
    }
}
