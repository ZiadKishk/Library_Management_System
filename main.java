import javax.swing.SwingUtilities;

public class main {
    public static void main(String[] args) {
        // Run the GUI creation on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            // 1. Initialize the Database Manager (Creates the 'library_db.sqlite' file)
            DatabaseManager dbManager = new DatabaseManager();

            // 2. Initialize the Library Management System with the database connection
            LibraryManagementSystem lms = new LibraryManagementSystem(dbManager);

            // 3. Launch the GUI
            new LibraryGUI(lms);
        });
    }
}