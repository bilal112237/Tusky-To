import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.EventListener;

public class Main {
    public static void main(String[] args) {
            //Same Dimensions of Panels and Frame
            int frameH=620,panelmainwid=1080-250,panelnavwid=250;
            String addTask="+ Add Task", delTask="- Delete Task";
            final String[] taskName = new String[1];

            JLabel l1= new JLabel("This is the label inside the Main Panel.");
            l1.setBounds(50,50,150,30);
            l1.setFont(new Font("Arial",Font.BOLD,14));

            JLabel l2 = new JLabel("Task Manager");
            l2.setBounds(50,50,100,30);
            l2.setForeground(new Color(255,255,255));

            JLabel task = new JLabel(taskName[0]);
            task.setBounds(50,50,100,30);
            task.setForeground(new Color(255,255,255));

            JTextField taskField = new JTextField();
            taskField.setBounds(0,0,50,30);

            //Buttons
            JButton addButton=new JButton(addTask);
            addButton.setBackground(new Color(140, 76, 65));
            addButton.setForeground(new Color(255, 255, 255));
            addButton.setFocusable(false);
            addButton.addActionListener(e -> taskName[0] =taskField.getText());
            task.setText(taskName[0]);

            JButton delButton=new JButton(delTask);
            delButton.setBackground(new Color(140, 76, 65));
            delButton.setForeground(new Color(255, 255, 255));
            delButton.setFocusable(false);

            //Creating Main Panel Object
            JPanel mainPanel= new JPanel();
            mainPanel.setBackground(new Color(225, 211, 211));
            mainPanel.setBounds(250,0,panelmainwid,frameH);

            //Creating Navigation Panel Object
            JPanel navPanel= new JPanel();
            navPanel.setBackground(new Color(136, 114, 105));
            navPanel.setBounds(0,0,panelnavwid,frameH);
            navPanel.setLayout(new BorderLayout());

            //Creating Sub Upper Panel Objects in Nav Panels
            JPanel subUpPan = new JPanel();
            subUpPan.setBackground(new Color(86, 103, 255));

            //Creating Sub Middle Panel Objects in Nav Panels
            JPanel subPanMid = new JPanel();
            subPanMid.setBackground(new Color(113, 135, 135));
            subPanMid.setLayout(new BorderLayout());

            //Creating Sub-sub Panel Object in Sub-Mid Nav Panel
            JPanel sub_P1 = new JPanel();
            sub_P1.setBackground(new Color(2, 61, 61));
            sub_P1.setLayout(new FlowLayout());

            //Creating Sub-sub Panel Object in Sub-Mid Nav Panel
            JPanel sub_P2 = new JPanel();
            sub_P2.setBackground(new Color(97, 102, 103));
            sub_P2.setLayout(new FlowLayout());

            //Creating Sub-sub Panel Object in Sub-Mid Nav Panel
            JPanel sub_P3 = new JPanel();
            sub_P3.setBackground(new Color(031, 185, 235));
            sub_P3.setLayout(new GridLayout(2,2,10,5));

            //Creating Sub Bottom Panel Objects in Nav Panels
            JPanel subPanBot= new JPanel();
            subPanBot.setBackground(new Color(139, 190, 90));

            JFrame f= new JFrame("Task Manager App");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setLayout(null);
            f.setSize(panelmainwid+panelnavwid,frameH);
            f.setVisible(true);

            //Adding Objects inside the Frame & Panels
            f.add(navPanel);
            f.add(mainPanel);
            mainPanel.add(l1);

            //Sub-sub Panel
            sub_P3.add(new JLabel("Task Name:"));
            sub_P3.add(taskField);

            //Sub Panel Mid
            subUpPan.add(l2);
            //Sub Panel Mid
            subPanMid.add(sub_P1,BorderLayout.NORTH);
            subPanMid.add(sub_P2,BorderLayout.CENTER);
            subPanMid.add(sub_P3,BorderLayout.SOUTH);
            //Sub Panel Bottom
            subPanBot.add(addButton);
            subPanBot.add(delButton);
            //Nav Panel
            navPanel.add(subUpPan,BorderLayout.NORTH);
            navPanel.add(subPanMid,BorderLayout.CENTER);
            navPanel.add(subPanBot,BorderLayout.SOUTH);
//            navPanel.add(l2, BorderLayout.NORTH);
//            navPanel.add(subPanel1,BorderLayout.CENTER);
//            navPanel.add(subPanBot,BorderLayout.SOUTH);


    }

}