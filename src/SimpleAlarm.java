import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class SimpleAlarm {

    public static void main(String[] args) {
        // Create the main window
        JFrame frame = new JFrame("Simple Alarm");
        frame.setSize(350, 200);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        // Create components
        JLabel timeLabel = new JLabel("Current Time: ");
        JLabel alarmLabel = new JLabel("Alarm Time: Not Set");
        JLabel statusLabel = new JLabel("Status: Ready");

        JTextField hourField = new JTextField("12", 2);
        JTextField minuteField = new JTextField("00", 2);

        JButton setButton = new JButton("Set Alarm");
        JButton stopButton = new JButton("Stop Alarm");

        // Add components to panel
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(0, 2, 5, 5));

        panel.add(new JLabel("Set Alarm Time:"));
        panel.add(new JLabel()); // empty space

        panel.add(new JLabel("Hour (0-23):"));
        panel.add(hourField);

        panel.add(new JLabel("Minute (0-59):"));
        panel.add(minuteField);

        panel.add(setButton);
        panel.add(stopButton);

        panel.add(timeLabel);
        panel.add(alarmLabel);

        frame.add(panel, BorderLayout.CENTER);
        frame.add(statusLabel, BorderLayout.SOUTH);

        // Timer to update current time display
        Timer clockTimer = new Timer(1000, e -> {
            timeLabel.setText("Current Time: " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        });
        clockTimer.start();

        // Alarm variables
        final boolean[] alarmSet = {false};
        final LocalTime[] alarmTime = {null};
        final Timer[] alarmTimer = {null};

        // Set Alarm Button
        setButton.addActionListener(e -> {
            try {
                int hour = Integer.parseInt(hourField.getText());
                int minute = Integer.parseInt(minuteField.getText());

                if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
                    statusLabel.setText("Status: Invalid time! Use 0-23 hours, 0-59 minutes");
                    return;
                }

                alarmTime[0] = LocalTime.of(hour, minute);
                alarmLabel.setText("Alarm Time: " + alarmTime[0].format(DateTimeFormatter.ofPattern("HH:mm")));
                statusLabel.setText("Status: Alarm set for " + alarmTime[0]);
                alarmSet[0] = true;

                // Create alarm timer
                if (alarmTimer[0] != null) {
                    alarmTimer[0].stop();
                }

                alarmTimer[0] = new Timer(1000, ev -> {
                    if (LocalTime.now().isAfter(alarmTime[0]) && alarmSet[0]) {
                        alarmSet[0] = false;
                        Toolkit.getDefaultToolkit().beep(); // Make sound

                        // Flash the window
                        Timer flashTimer = new Timer(500, flashEv -> {
                            frame.getContentPane().setBackground(
                                    frame.getContentPane().getBackground() == Color.RED ? Color.WHITE : Color.RED);
                        });
                        Timer flash = new Timer(500, flashEv -> {
                            frame.getContentPane().setForeground(
                                    frame.getContentPane().getForeground() == Color.WHITE ? Color.BLACK : Color.WHITE);
                        });

                        flashTimer.start();

                        // Show message
                        JOptionPane.showMessageDialog(frame,
                                "YOUR PROCRASTINATION LED YOU TO AN INCOMPLETE TASK!\n" +
                                        "The time you set has arrived!",
                                "ALARM", JOptionPane.WARNING_MESSAGE);

                        flashTimer.stop();

                        frame.getContentPane().setBackground(Color.WHITE);
                        statusLabel.setText("Status: Alarm triggered!");
                    }
                });
                alarmTimer[0].start();

            } catch (NumberFormatException ex) {
                statusLabel.setText("Status: Please enter numbers only");
            }
        });

        // Stop Alarm Button
        stopButton.addActionListener(e -> {
            alarmSet[0] = false;
            if (alarmTimer[0] != null) {
                alarmTimer[0].stop();
            }
            statusLabel.setText("Status: Alarm stopped");
            frame.getContentPane().setBackground(Color.WHITE);
        });

        frame.setVisible(true);
    }
}