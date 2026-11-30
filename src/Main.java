import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Starts the program. Loads the saved group, or asks for a group name the first time.
 *
 * @author Kshitij Taluja
 */
public class Main {

    private static final String DATA_FILE = "splitmate_data.txt";

    public static void main(String[] args) {
        useNimbusLook();
        // Swing windows should be created on the Swing thread
        SwingUtilities.invokeLater(args.length == 1 && "--demo".equals(args[0]) ? Demo::open : Main::start);
    }

    private static void start() {
        FileManager fileManager = new FileManager(DATA_FILE);
        Group group = null;

        try {
            group = fileManager.load();
        } catch (IOException ex) {
            // Move the damaged file to a backup with the date and time in its name,
            // so nothing gets overwritten and the data can still be fixed by hand
            DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
            String stamp = LocalDateTime.now().format(format);
            File backup = new File("splitmate_data_damaged_" + stamp + ".txt");
            try {
                Files.move(fileManager.getFile().toPath(), backup.toPath());
            } catch (IOException moveError) {
                // If the file can't be moved, close instead of risking overwriting it
                JOptionPane.showMessageDialog(null, ex.getMessage() + "\n\nThe file could not be "
                        + "backed up, so SplitMate will close without changing it.",
                        "SplitMate", JOptionPane.ERROR_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(null, ex.getMessage() + "\n\nIt has been kept as "
                    + backup.getName() + ". SplitMate will start with a new group.",
                    "SplitMate", JOptionPane.WARNING_MESSAGE);
        }

        if (group == null) {
            group = askForGroupName();
            if (group == null) {
                return;   // the user pressed Cancel
            }
            try {
                fileManager.save(group);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(null,
                        "Could not create the save file: " + ex.getMessage(),
                        "SplitMate", JOptionPane.ERROR_MESSAGE);
            }
        }

        new SplitMateApp(group, fileManager);
    }

    // Keeps asking until the name is valid or the user cancels
    private static Group askForGroupName() {
        while (true) {
            String name = JOptionPane.showInputDialog(null,
                    "Name your group (for example: Room 204 or Goa Trip):",
                    "Welcome to SplitMate", JOptionPane.QUESTION_MESSAGE);
            if (name == null) {
                return null;
            }
            try {
                return new Group(name);
            } catch (InvalidEntryException ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage(), "SplitMate",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Nimbus is one of the styles built into Swing. It looks cleaner than the default one.
    private static void useNimbusLook() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if (info.getName().equals("Nimbus")) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (Exception ex) {
            // if Nimbus isn't there, the app just uses the default look
        }
    }
}
