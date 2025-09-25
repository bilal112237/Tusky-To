import com.toedter.calendar.JDateChooser;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TaskManager {

    private static JFrame frame = new JFrame("Tusky-To");
    private static JTable table;
    private static DefaultTableModel model;
    private static JScrollPane scrollpane;

    static void initializeTable(){
        String[] columns = {"Completed Tasks", "Task", "Due Date"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        scrollpane = new JScrollPane(table);

        try{
            BufferedReader reader = new BufferedReader(new FileReader("tasks.csv"));
            String line;
            while((line = reader.readLine()) != null){
                String  [] data;
                 data = line.split(","); // Stores the values after separating them from the commas

//                if (data[0].equals("false"))
//                    data[0] = "Incomplete";
//                else
//                    data[0] = "Completed";
                model.addRow( data );
            }
        }catch (FileNotFoundException e){
            JOptionPane.showMessageDialog(frame,"Could Not Find Tasks File!!!");
        }catch (IOException e){
            JOptionPane.showMessageDialog(frame,"Could Not Read File!!!");
        }
    }

    public static void main(String[] args) {
        frame.setSize(600, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel mainPanel = new JPanel(new GridLayout(0, 2));
        JTextField taskField = new JTextField();
        JDateChooser dateChooser = new JDateChooser();
        dateChooser.setDateFormatString("dd MMM yyyy");

        JButton addButton = new JButton("Add Task");
        JButton delButton = new JButton("Delete Task");

        // Load image with high-quality scaling
        ImageIcon originalIcon = new ImageIcon("Group-8.png");
        Image scaledImage = originalIcon.getImage().getScaledInstance(
                32, 32, Image.SCALE_SMOOTH);  // Or SCALE_AREA_AVERAGING

        frame.setIconImage(scaledImage);

        initializeTable(); //Initializing the table (Loading all the previous tasks from the csv file)

        mainPanel.add(new JLabel("Task Title:"));
        mainPanel.add(taskField);
        mainPanel.add(new JLabel("Due Date:"));
        mainPanel.add(dateChooser);
        mainPanel.add(addButton);
        mainPanel.add(delButton);

        frame.add(mainPanel, BorderLayout.NORTH);
        frame.add(scrollpane, BorderLayout.CENTER);

        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String task = taskField.getText();

                if (task.trim().isEmpty()) {
                    taskField.setBackground(Color.PINK);
                    JOptionPane.showMessageDialog(frame, "Task cannot be empty!");
                    return;
                }

                Date dueDate = dateChooser.getDate();

                if (task.isEmpty() || (dueDate==null)) {
                    dateChooser.setBackground(Color.PINK);
                    JOptionPane.showMessageDialog(frame, "The task and date cannot be left empty!");
                    return;
                }

                // Format the date
                SimpleDateFormat sdf = new SimpleDateFormat("dd MM yyyy", Locale.ENGLISH);
                String formattedDate = sdf.format(dueDate);

                // Add to CSV File
                try (FileWriter fw = new FileWriter("tasks.csv", true)) {
                    fw.append("Incomplete" + "," + task + "," + formattedDate + "\n");
                } catch (IOException ex) {
                    ex.printStackTrace();
                    return;
                }
                // Add to table
                model.addRow(new String[]{"Incomplete",task, formattedDate});

                taskField.setText("");
                dateChooser.setDate(null);

                taskField.setBackground(new Color(255,255,255));
                taskField.requestFocusInWindow();  // Move cursor back to task field
            }
        });

        delButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int selectedRow = table.getSelectedRow();

//                System.out.println("Delete Task Action Error checking:" + selectedRow);

                if (selectedRow == -1 ){
                    JOptionPane.showMessageDialog(frame, "Select A Task To Delete! ");
                    return;
                }

                model.removeRow(selectedRow);

                // Rewrite the entire CSV file without the deleted task
                try (FileWriter fw = new FileWriter("tasks.csv")) {
                    for (int i = 0; i < model.getRowCount(); i++) {
                        String task = (String) model.getValueAt(i, 0);
                        String date = (String) model.getValueAt(i, 1);
                        fw.append(task).append(",").append(date).append("\n");
                    }
                    JOptionPane.showMessageDialog(frame ,"The Selected Task is Deleted Successfully! ");
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
        });
        frame.setVisible(true);
    }
}
