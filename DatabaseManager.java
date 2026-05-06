import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String URL = "jdbc:sqlite:library_db.sqlite";

    public DatabaseManager() {
        try {
            Class.forName("org.sqlite.JDBC");
            setupDatabase();
        } catch (ClassNotFoundException e) {
            System.err.println("Error: SQLite JDBC driver not found. Ensure the dependency is added.");
            e.printStackTrace();
        }
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public void setupDatabase() {
        String createBooksTable = "CREATE TABLE IF NOT EXISTS books (" +
                "bookId TEXT PRIMARY KEY, " +
                "title TEXT NOT NULL, " +
                "author TEXT, " +
                "publicationYear TEXT, " +
                "genre TEXT, " +
                "isAvailable BOOLEAN NOT NULL" +
                ");";

        String createMembersTable = "CREATE TABLE IF NOT EXISTS members (" +
                "memberId TEXT PRIMARY KEY, " +
                "name TEXT NOT NULL, " +
                "email TEXT, " +
                "membershipDate TEXT NOT NULL, " +
                "fines REAL NOT NULL" +
                ");";

        String createBorrowingRecordsTable = "CREATE TABLE IF NOT EXISTS borrowing_records (" +
                "recordId INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "bookId TEXT NOT NULL, " +
                "memberId TEXT NOT NULL, " +
                "borrowDate TEXT NOT NULL, " +
                "dueDate TEXT NOT NULL, " +
                "returnDate TEXT" +
                ");";

        String createWaitingListTable = "CREATE TABLE IF NOT EXISTS waiting_list (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "bookId TEXT NOT NULL, " +
                "memberId TEXT NOT NULL" +
                ");";
        try (Connection conn = connect();
             java.sql.Statement stmt = conn.createStatement()) {
            stmt.execute(createBooksTable);
            stmt.execute(createMembersTable);
            stmt.execute(createBorrowingRecordsTable);
            stmt.execute(createWaitingListTable);
        } catch (SQLException e) {
            System.err.println("Error setting up database: " + e.getMessage());
        }
    }

    // --- Book Operations ---

    public void insertBook(Book book) throws SQLException {
        String sql = "INSERT INTO books (bookId, title, author, publicationYear, genre, isAvailable) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, book.getBookId());
            pstmt.setString(2, book.getTitle());
            pstmt.setString(3, book.getAuthor());
            pstmt.setString(4, book.getPublicationYear());
            pstmt.setString(5, book.getGenre());
            pstmt.setBoolean(6, book.isAvailable());
            pstmt.executeUpdate();
        }
    }

    public Book getBookById(String bookId) throws SQLException {
        String sql = "SELECT * FROM books WHERE bookId = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, bookId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Book book = new Book(
                        rs.getString("bookId"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("publicationYear"),
                        rs.getString("genre")
                );
                book.setAvailable(rs.getBoolean("isAvailable"));
                return book;
            }
        }
        return null;
    }

    public void updateBookAvailability(String bookId, boolean isAvailable) throws SQLException {
        String sql = "UPDATE books SET isAvailable = ? WHERE bookId = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBoolean(1, isAvailable);
            pstmt.setString(2, bookId);
            pstmt.executeUpdate();
        }
    }

    public List<Book> getAllBooks() throws SQLException {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books";
        try (Connection conn = connect();
             java.sql.Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Book book = new Book(
                        rs.getString("bookId"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("publicationYear"),
                        rs.getString("genre")
                );
                book.setAvailable(rs.getBoolean("isAvailable"));
                books.add(book);
            }
        }
        return books;
    }

    // --- Member Operations ---

    public void insertMember(Member member) throws SQLException {
        String sql = "INSERT INTO members (memberId, name, email, membershipDate, fines) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, member.getMemberId());
            pstmt.setString(2, member.getName());
            pstmt.setString(3, member.getEmail());
            pstmt.setString(4, member.getMembershipDate().toString());
            pstmt.setDouble(5, member.getFines());
            pstmt.executeUpdate();
        }
    }

    public Member getMemberById(String memberId) throws SQLException {
        String sql = "SELECT * FROM members WHERE memberId = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, memberId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Member member = new Member(
                        rs.getString("memberId"),
                        rs.getString("name"),
                        rs.getString("email"),
                        LocalDate.parse(rs.getString("membershipDate"))
                );
                member.setFines(rs.getDouble("fines"));
                return member;
            }
        }
        return null;
    }

    public void updateMemberFines(String memberId, double newFines) throws SQLException {
        String sql = "UPDATE members SET fines = ? WHERE memberId = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, newFines);
            pstmt.setString(2, memberId);
            pstmt.executeUpdate();
        }
    }

    public List<Member> getAllMembers() throws SQLException {
        List<Member> members = new ArrayList<>();
        String sql = "SELECT * FROM members";
        try (Connection conn = connect();
             java.sql.Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Member member = new Member(
                        rs.getString("memberId"),
                        rs.getString("name"),
                        rs.getString("email"),
                        LocalDate.parse(rs.getString("membershipDate"))
                );
                member.setFines(rs.getDouble("fines"));
                members.add(member);
            }
        }
        return members;
    }

    // --- Borrowing Record Operations ---

    public void insertBorrowingRecord(BorrowingRecord record) throws SQLException {
        String sql = "INSERT INTO borrowing_records (bookId, memberId, borrowDate, dueDate, returnDate) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, record.getBook().getBookId());
            pstmt.setString(2, record.getMember().getMemberId());
            pstmt.setString(3, record.getBorrowDate().toString());
            pstmt.setString(4, record.getDueDate().toString());
            pstmt.setString(5, record.getReturnDate() != null ? record.getReturnDate().toString() : null);
            pstmt.executeUpdate();
        }
    }

    public void updateBorrowingRecordReturnDate(BorrowingRecord record) throws SQLException {
        String sql = "UPDATE borrowing_records SET returnDate = ? WHERE bookId = ? AND memberId = ? AND returnDate IS NULL";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, record.getReturnDate().toString());
            pstmt.setString(2, record.getBook().getBookId());
            pstmt.setString(3, record.getMember().getMemberId());
            pstmt.executeUpdate();
        }
    }

    public BorrowingRecord getActiveBorrowingRecord(String bookId, String memberId) throws SQLException {
        String sql = "SELECT recordId, borrowDate FROM borrowing_records WHERE bookId = ? AND memberId = ? AND returnDate IS NULL ORDER BY recordId DESC LIMIT 1";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, bookId);
            pstmt.setString(2, memberId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                // Return minimal data for LMS to construct the full object
                return new BorrowingRecord(
                        "BR" + rs.getInt("recordId"),
                        null,
                        null,
                        LocalDate.parse(rs.getString("borrowDate"))
                );
            }
        }
        return null;
    }

    public List<BorrowingRecord> getAllActiveBorrowingRecords(LibraryManagementSystem lms) throws SQLException {
        List<BorrowingRecord> records = new ArrayList<>();
        String sql = "SELECT recordId, bookId, memberId, borrowDate FROM borrowing_records WHERE returnDate IS NULL";
        try (Connection conn = connect();
             java.sql.Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Book book = lms.findBookById(rs.getString("bookId"));
                Member member = lms.findMemberById(rs.getString("memberId"));

                if (book != null && member != null) {
                    BorrowingRecord record = new BorrowingRecord(
                            "BR" + rs.getInt("recordId"),
                            book,
                            member,
                            LocalDate.parse(rs.getString("borrowDate"))
                    );
                    records.add(record);
                }
            }
        }
        return records;
    }

    // --- Waiting List Operations (FIFO Queue) ---

    public void addToWaitingList(String bookId, String memberId) throws SQLException {
        String sql = "INSERT INTO waiting_list (bookId, memberId) VALUES (?, ?)";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, bookId);
            pstmt.setString(2, memberId);
            pstmt.executeUpdate();
        }
    }

    public String getNextWaitingMemberId(String bookId) throws SQLException {
        String sql = "SELECT memberId FROM waiting_list WHERE bookId = ? ORDER BY id ASC LIMIT 1";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, bookId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("memberId");
            }
        }
        return null;
    }

    public void removeFromWaitingList(String bookId, String memberId) throws SQLException {
        String sql = "DELETE FROM waiting_list WHERE bookId = ? AND memberId = ? LIMIT 1";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, bookId);
            pstmt.setString(2, memberId);
            pstmt.executeUpdate();
        }
    }

    public boolean isMemberOnWaitingList(String bookId, String memberId) throws SQLException {
        String sql = "SELECT 1 FROM waiting_list WHERE bookId = ? AND memberId = ? LIMIT 1";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, bookId);
            pstmt.setString(2, memberId);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        }
    }

    public boolean isWaitingListEmpty(String bookId) throws SQLException {
        String sql = "SELECT COUNT(*) AS count FROM waiting_list WHERE bookId = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, bookId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("count") == 0;
            }
        }
        return true;
    }
}