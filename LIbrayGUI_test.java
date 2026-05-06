//import javax.swing.*;
//import java.awt.*;
//import java.awt.event.ActionEvent;
//import java.sql.SQLException;
//import java.time.LocalDate;
//
//public class LibraryGUI extends JFrame {
//    private LibraryManagementSystem lms;
//    private JTextArea outputArea;
//    private JTextField bookIdField, bookTitleField, bookAuthorField, bookYearField, bookGenreField;
//    private JTextField memberIdRegField, memberNameField, memberEmailField;
//    private JTextField borrowBookIdField, borrowMemberIdField;
//    private JTextField returnBookIdField, returnMemberIdField;
//    private JTextField payMemberIdField, payAmountField;
//    private JLabel currentFinesLabel; // NEW: Label to display current fines due
//
//    public LibraryGUI(LibraryManagementSystem lms) {
//        super("Library Management System");
//        this.lms = lms;
//        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//        setSize(800, 600);
//        setLayout(new BorderLayout());
//
//        JTabbedPane tabbedPane = new JTabbedPane();
//        tabbedPane.addTab("Book Mgmt", createBookManagementPanel());
//        tabbedPane.addTab("Member Mgmt", createMemberRegistrationPanel());
//        tabbedPane.addTab("Borrow/Return", createBorrowReturnPanel());
//        tabbedPane.addTab("Billing", createBillingPanel());
//        tabbedPane.addTab("Reports", createReportPanel());
//
//        add(tabbedPane, BorderLayout.CENTER);
//
//        outputArea = new JTextArea(10, 50);
//        outputArea.setEditable(false);
//        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
//        outputArea.setBorder(BorderFactory.createTitledBorder("System Output/Status"));
//        add(new JScrollPane(outputArea), BorderLayout.SOUTH);
//
//        log("Library System GUI Initialized. Ready for operations.");
//        setVisible(true);
//    }
//
//    private void log(String message) {
//        outputArea.append(message + "\n\n");
//        outputArea.setCaretPosition(outputArea.getDocument().getLength());
//    }
//
//    private JPanel createBookManagementPanel() {
//        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
//
//        bookIdField = new JTextField(10);
//        bookTitleField = new JTextField(10);
//        bookAuthorField = new JTextField(10);
//        bookYearField = new JTextField(10);
//        bookGenreField = new JTextField(10);
//        JButton addButton = new JButton("Add Book");
//
//        panel.add(new JLabel("Book ID:"));
//        panel.add(bookIdField);
//        panel.add(new JLabel("Title:"));
//        panel.add(bookTitleField);
//        panel.add(new JLabel("Author:"));
//        panel.add(bookAuthorField);
//        panel.add(new JLabel("Publication Year:"));
//        panel.add(bookYearField);
//        panel.add(new JLabel("Genre:"));
//        panel.add(bookGenreField);
//        panel.add(new JLabel(""));
//        panel.add(addButton);
//
//        addButton.addActionListener(this::addBookAction);
//        return panel;
//    }
//
//    private void addBookAction(ActionEvent e) {
//        try {
//            String bookId = bookIdField.getText();
//            String title = bookTitleField.getText();
//            String author = bookAuthorField.getText();
//            String year = bookYearField.getText();
//            String genre = bookGenreField.getText();
//
//            if (bookId.isEmpty() || title.isEmpty()) {
//                log("Error: Book ID and Title are required.");
//                return;
//            }
//
//            String result = lms.addBook(bookId, title, author, year, genre);
//            log("Book Addition Result:\n" + result);
//
//            bookIdField.setText("");
//            bookTitleField.setText("");
//            bookAuthorField.setText("");
//            bookYearField.setText("");
//            bookGenreField.setText("");
//
//        } catch (Exception ex) {
//            log("An error occurred during book addition: " + ex.getMessage());
//        }
//    }
//
//    private JPanel createMemberRegistrationPanel() {
//        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
//
//        memberIdRegField = new JTextField(10);
//        memberNameField = new JTextField(10);
//        memberEmailField = new JTextField(10);
//        JButton registerButton = new JButton("Register Member");
//
//        panel.add(new JLabel("Member ID:"));
//        panel.add(memberIdRegField);
//        panel.add(new JLabel("Name:"));
//        panel.add(memberNameField);
//        panel.add(new JLabel("Email:"));
//        panel.add(memberEmailField);
//        panel.add(new JLabel(""));
//        panel.add(registerButton);
//
//        registerButton.addActionListener(this::registerMemberAction);
//        return panel;
//    }
//
//    private void registerMemberAction(ActionEvent e) {
//        String memberId = memberIdRegField.getText();
//        String name = memberNameField.getText();
//        String email = memberEmailField.getText();
//        LocalDate membershipDate = LocalDate.now();
//
//        if (memberId.isEmpty() || name.isEmpty()) {
//            log("Error: Member ID and Name are required.");
//            return;
//        }
//
//        String result = lms.registerMember(memberId, name, email, membershipDate);
//        log("Member Registration Result:\n" + result);
//
//        memberIdRegField.setText("");
//        memberNameField.setText("");
//        memberEmailField.setText("");
//    }
//
//    private JPanel createBorrowReturnPanel() {
//        JPanel panel = new JPanel(new GridLayout(2, 1));
//
//        // Sub-panel for Borrow
//        JPanel borrowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
//        borrowPanel.setBorder(BorderFactory.createTitledBorder("Lend Book"));
//        borrowBookIdField = new JTextField(10);
//        borrowMemberIdField = new JTextField(10);
//        JButton borrowButton = new JButton("Lend Book");
//
//        borrowPanel.add(new JLabel("Book ID:"));
//        borrowPanel.add(borrowBookIdField);
//        borrowPanel.add(new JLabel("Member ID:"));
//        borrowPanel.add(borrowMemberIdField);
//        borrowPanel.add(borrowButton);
//
//        // Sub-panel for Return
//        JPanel returnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
//        returnPanel.setBorder(BorderFactory.createTitledBorder("Return Book"));
//        returnBookIdField = new JTextField(10);
//        returnMemberIdField = new JTextField(10);
//        JButton returnButton = new JButton("Return Book");
//
//        returnPanel.add(new JLabel("Book ID:"));
//        returnPanel.add(returnBookIdField);
//        returnPanel.add(new JLabel("Member ID:"));
//        returnPanel.add(returnMemberIdField);
//        returnPanel.add(returnButton);
//
//        panel.add(borrowPanel);
//        panel.add(returnPanel);
//
//        borrowButton.addActionListener(this::lendBookAction);
//        returnButton.addActionListener(this::returnBookAction);
//        return panel;
//    }
//
//    private void lendBookAction(ActionEvent e) {
//        String bookId = borrowBookIdField.getText();
//        String memberId = borrowMemberIdField.getText();
//
//        if (bookId.isEmpty() || memberId.isEmpty()) {
//            log("Error: Both Book ID and Member ID are required for lending.");
//            return;
//        }
//
//        String result = lms.lendBook(bookId, memberId);
//        log("Lending Result:\n" + result);
//        borrowBookIdField.setText("");
//        borrowMemberIdField.setText("");
//    }
//
//    private void returnBookAction(ActionEvent e) {
//        String bookId = returnBookIdField.getText();
//        String memberId = returnMemberIdField.getText();
//
//        if (bookId.isEmpty() || memberId.isEmpty()) {
//            log("Error: Both Book ID and Member ID are required for returning.");
//            return;
//        }
//
//        String result = lms.returnBook(bookId, memberId);
//        log("Return Result:\n" + result);
//        returnBookIdField.setText("");
//        returnMemberIdField.setText("");
//    }
//
//    private JPanel createBillingPanel() {
//        // Updated layout to use GridLayout for better alignment
//        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
//        panel.setBorder(BorderFactory.createTitledBorder("Fine Payment"));
//
//        payMemberIdField = new JTextField(10);
//        payAmountField = new JTextField(10);
//        currentFinesLabel = new JLabel("---"); // Initialize the new label
//
//        JButton checkFinesButton = new JButton("Check Fines Due");
//        JButton payButton = new JButton("Record Payment");
//
//        // Row 1: Member ID Input
//        panel.add(new JLabel("Member ID:"));
//        panel.add(payMemberIdField);
//
//        // Row 2: Check Fines Button
//        panel.add(new JLabel("")); // Spacer
//        panel.add(checkFinesButton);
//
//        // Row 3: Amount Due Display (Requested addition)
//        panel.add(new JLabel("Current Fines Due ($):"));
//        panel.add(currentFinesLabel);
//
//        // Row 4: Amount to Pay Input
//        panel.add(new JLabel("Amount to Pay ($):"));
//        panel.add(payAmountField);
//
//        // Row 5: Pay Button
//        panel.add(new JLabel("")); // Spacer
//        panel.add(payButton);
//
//        checkFinesButton.addActionListener(this::checkFinesAction); // NEW action listener
//        payButton.addActionListener(this::payFineAction);
//
//        return panel;
//    }
//
//    // NEW: Action to check and display current fines
//    private void checkFinesAction(ActionEvent e) {
//        String memberId = payMemberIdField.getText();
//
//        if (memberId.isEmpty()) {
//            log("Error: Member ID is required to check fines.");
//            currentFinesLabel.setText("---");
//            return;
//        }
//
//        try {
//            Member member = lms.findMemberById(memberId);
//            if (member == null) {
//                log("Error: Member not found with ID: " + memberId);
//                currentFinesLabel.setText("MEMBER NOT FOUND");
//            } else {
//                double fines = member.getFines();
//                currentFinesLabel.setText(String.format("$%.2f", fines));
//                log(String.format("Fines for member %s (%s): $%.2f", member.getName(), memberId, fines));
//            }
//        } catch (Exception ex) {
//            log("An error occurred while checking fines: " + ex.getMessage());
//            currentFinesLabel.setText("ERROR");
//        }
//    }
//
//    private void payFineAction(ActionEvent e) {
//        String memberId = payMemberIdField.getText();
//        String amountStr = payAmountField.getText();
//
//        if (memberId.isEmpty() || amountStr.isEmpty()) {
//            log("Error: Member ID and Payment Amount are required.");
//            return;
//        }
//
//        try {
//            double amount = Double.parseDouble(amountStr);
//            Member member = lms.findMemberById(memberId); // Use LMS method to fetch from DB
//
//            if (member == null) {
//                log("Error: Member not found.");
//                return;
//            }
//
//            // Perform payment and update fines locally
//            String result = member.payFine(amount);
//
//            // Update the fines in the database
//            DatabaseManager dbManager = new DatabaseManager();
//            dbManager.updateMemberFines(member.getMemberId(), member.getFines());
//
//            log("Payment Result:\n" + result);
//
//            // UPDATE: Update the fine display label after successful payment
//            currentFinesLabel.setText(String.format("$%.2f", member.getFines()));
//
//            payMemberIdField.setText("");
//            payAmountField.setText("");
//
//        } catch (NumberFormatException ex) {
//            log("Error: Invalid amount entered for payment. Must be a number.");
//        } catch (SQLException ex) {
//            log("DB Error during payment: " + ex.getMessage());
//        }
//    }
//
//    private JPanel createReportPanel() {
//        JPanel panel = new JPanel(new BorderLayout());
//        JTextArea reportArea = new JTextArea();
//        reportArea.setEditable(false);
//        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
//
//        JButton refreshButton = new JButton("Refresh Reports");
//
//        refreshButton.addActionListener(e -> {
//            String bookReport = "\n=== Book Status Report ===\n" + lms.getBookListReport();
//            String fineReport = "\n=== Member Fines Report ===\n" + lms.getMemberFinesReport();
//
//            reportArea.setText(bookReport + "\n" + fineReport);
//            log("Reports refreshed.");
//        });
//
//        panel.add(refreshButton, BorderLayout.NORTH);
//        panel.add(new JScrollPane(reportArea), BorderLayout.CENTER);
//        return panel;
//    }
//}