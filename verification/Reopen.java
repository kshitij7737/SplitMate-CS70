import java.awt.Window;
import javax.swing.JLabel;
import java.lang.reflect.Field;

/** Checks that a fresh application process opens the previously saved ledger. */
public class Reopen {
    public static void main(String[] args) throws Exception {
        Main.main(new String[0]);
        for (int i = 0; i < 100; i++) {
            Thread.sleep(100);
            for (Window window : Window.getWindows()) {
                if (window instanceof SplitMateApp app && app.isShowing()) {
                    Field field = SplitMateApp.class.getDeclaredField("headerTotal");
                    field.setAccessible(true);
                    String header = ((JLabel)field.get(app)).getText();
                    if (!header.contains("4 members") || !header.contains("2,800.00"))
                        throw new AssertionError(header);
                    System.out.println("M09 relaunched Main: " + header);
                    System.exit(0);
                }
            }
        }
        throw new AssertionError("Saved group window did not open");
    }
}
