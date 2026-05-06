import java.time.LocalDate;
import java.sql.SQLException;
import java.util.*;

public class LibraryManagementSystem {
    private final double DAILY_FINE_RATE = 0.50; // $0.50 per day overdue
    private DatabaseManager dbManager;

    public LibraryManagementSystem(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    // --- Helper Methods using DB ---


    public Book findBookById(String bookId) {
        try {
            return dbManager.getBookById(bookId);
        } catch (SQLException e) {
            System.err.println("DB Error in findBookById: " + e.getMessage());
            return null;
        }
    }

    public Member findMemberById(String memberId) {
        try {
            return dbManager.getMemberById(memberId);
        } catch (SQLException e) {
            System.err.println("DB Error in findMemberById: " + e.getMessage());
            return null;
        }
    }

    private BorrowingRecord findActiveRecord(String bookId, String memberId) {
        try {
            BorrowingRecord minimalRecord = dbManager.getActiveBorrowingRecord(bookId, memberId);
            if (minimalRecord == null) return null;

            Book book = findBookById(bookId);
            Member member = findMemberById(memberId);

            return new BorrowingRecord(
                    // FIX: Use getRecordId() to explicitly get the ID string
                    minimalRecord.getRecordId(),
                    book,
                    member,
                    minimalRecord.getBorrowDate()
            );

        } catch (SQLException e) {
            System.err.println("DB Error in findActiveRecord: " + e.getMessage());
            return null;
        }
    }

    // --- Management Operations using DB ---

    public String addBook(String bookId, String title, String author, String publicationYear, String genre) {
        try {
            if (findBookById(bookId) != null) {
                return "❌ Error: Book with ID " + bookId + " already exists.";
            }
            Book book = new Book(bookId, title, author, publicationYear, genre);
            dbManager.insertBook(book);
            return "✅ تم إضافة الكتاب: " + title;
        } catch (SQLException e) {
            return "❌ DB Error adding book: " + e.getMessage();
        }
    }

    public String registerMember(String memberId, String name, String email, LocalDate membershipDate) {
        try {
            if (findMemberById(memberId) != null) {
                return "❌ Error: Member with ID " + memberId + " already registered.";
            }
            Member member = new Member(memberId, name, email, membershipDate);
            dbManager.insertMember(member);
            return "✅ تم تسجيل العضو: " + name;
        } catch (SQLException e) {
            return "❌ DB Error registering member: " + e.getMessage();
        }
    }

    public String lendBook(String bookId, String memberId) {
        Book book = findBookById(bookId);
        Member member = findMemberById(memberId);

        if (book == null) return "❌ الكتاب غير موجود!";
        if (member == null) return "❌ العضو غير مسجل!";

        try {
            if (findActiveRecord(bookId, memberId) != null) {
                return "❌ العضو " + member.getName() + " لديه هذا الكتاب مستعار بالفعل.";
            }

            if (!book.isAvailable()) {
                if (!dbManager.isMemberOnWaitingList(bookId, memberId)) {
                    dbManager.addToWaitingList(bookId, memberId);
                    return "⏳ الكتاب مستعار حالياً. تم إضافتك إلى قائمة الانتظار. (" + member.getName() + " أُضيف إلى قائمة انتظار)";
                } else {
                    return "❌ العضو " + member.getName() + " موجود بالفعل في قائمة الانتظار.";
                }
            }

            // Perform lending
            dbManager.updateBookAvailability(bookId, false);
            BorrowingRecord record = new BorrowingRecord("TEMP_ID", book, member);
            dbManager.insertBorrowingRecord(record);

            return "➡️ " + member.getName() + " استعار الكتاب: " + book.getTitle() + ". تاريخ الاستحقاق: " + record.getDueDate();
        } catch (SQLException e) {
            return "❌ DB Error lending book: " + e.getMessage();
        }
    }

    public String returnBook(String bookId, String memberId) {
        Book book = findBookById(bookId);
        Member member = findMemberById(memberId);
        BorrowingRecord record = findActiveRecord(bookId, memberId);

        if (book == null || member == null) return "❌ الكتاب أو العضو غير موجود!";
        if (record == null) return "❌ لا يوجد سجل استعارة نشط لهذا الكتاب من قبل هذا العضو.";

        String statusMessage = "";
        try {
            // 1. Update the BorrowingRecord and calculate fines
            record.returnBook();
            dbManager.updateBorrowingRecordReturnDate(record);

            statusMessage += "✅ تم إرجاع الكتاب بنجاح: " + book.getTitle();

            // 2. Calculate and apply fines
            long overdueDays = record.getOverdueDays();
            if (overdueDays > 0) {
                double fineAmount = overdueDays * DAILY_FINE_RATE;

                // Update member object locally and in DB
                member.setFines(member.getFines() + fineAmount);
                dbManager.updateMemberFines(member.getMemberId(), member.getFines());

                statusMessage += "\n" + member.addFine(fineAmount);
                statusMessage += String.format("\n🚨 الكتاب متأخر بـ %d أيام.", overdueDays);
            }

            // 3. Update Book availability
            dbManager.updateBookAvailability(bookId, true);

            // 4. Check and process waiting list
            if (!dbManager.isWaitingListEmpty(bookId)) {
                String nextMemberId = dbManager.getNextWaitingMemberId(bookId);
                Member nextMember = findMemberById(nextMemberId);

                if (nextMember != null) {
                    dbManager.removeFromWaitingList(bookId, nextMemberId);
                    statusMessage += "\n🔄 محاولة إعارة الكتاب تلقائيًا لـ " + nextMember.getName() + " من قائمة الانتظار...";
                    statusMessage += "\n   >> " + lendBook(book.getBookId(), nextMember.getMemberId());
                }
            }
            return statusMessage;
        } catch (SQLException e) {
            return "❌ DB Error returning book: " + e.getMessage();
        }
    }

    // --- GUI Reporting Helpers using DB ---

    public String getBookListReport() {
        try {
            List<Book> bookList = dbManager.getAllBooks();
            if (bookList.isEmpty()) return "No books registered.";

            StringBuilder sb = new StringBuilder();
            List<BorrowingRecord> activeRecords = dbManager.getAllActiveBorrowingRecords(this);

            for (Book b : bookList) {
                String available = b.isAvailable() ? "✅ Available" : "❌ Borrowed";

                String overdue = activeRecords.stream()
                        .filter(r -> r.getBook().getBookId().equals(b.getBookId()) && r.isOverdue())
                        .findFirst()
                        .map(r -> String.format(" (Overdue by %d days by Member %s)", r.getOverdueDays(), r.getMember().getName()))
                        .orElse("");
                sb.append(String.format("ID: %s | Title: %s | Author: %s | Status: %s%s%n", b.getBookId(), b.getTitle(), b.getAuthor(), available, overdue));
            }
            return sb.toString();
        } catch (SQLException e) {
            return "❌ DB Error generating book report: " + e.getMessage();
        }
    }

    public String getMemberFinesReport() {
        try {
            List<Member> memberList = dbManager.getAllMembers();
            if (memberList.isEmpty()) return "No members registered.";
            StringBuilder sb = new StringBuilder();
            for (Member m : memberList) {
                sb.append(String.format("ID: %s | Name: %s | Fines: $%.2f%n", m.getMemberId(), m.getName(), m.getFines()));
            }
            return sb.toString();
        } catch (SQLException e) {
            return "❌ DB Error generating member fines report: " + e.getMessage();
        }
    }

    public List<Member> getMemberList() {
        try {
            return dbManager.getAllMembers();
        } catch (SQLException e) {
            System.err.println("DB Error retrieving member list: " + e.getMessage());
            return Collections.emptyList();
        }
    }
}