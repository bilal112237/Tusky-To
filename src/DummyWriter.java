import java.io.FileWriter;
import java.io.IOException;

public class DummyWriter {

    public static void main(String[] args) {
        try {
            FileWriter fw = new FileWriter("tasks.csv");
            for (int i=0;i<10;i++){
                fw.write("false,Task " + (i+1) + "," + "20 June 2025,08:50PM\n");
            }
            fw.close();

        } catch (IOException e) {
            System.out.println("Error occured while writing to file!");
        }
    }

}
