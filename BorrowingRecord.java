import java.time.LocalDate;
import java.time.temporal.ChronoUnit;


public class BorrowingRecord {
    private String recordId;
    private Book book;
    private Member member;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;

    public BorrowingRecord(String recordId, Book book, Member member) {
        this(recordId, book, member, LocalDate.now());
    }

    public BorrowingRecord(String recordId, Book book, Member member, LocalDate borrowDate) {
        this.recordId = recordId;
        this.book = book;
        this.member = member;
        this.borrowDate = borrowDate;
        this.dueDate = borrowDate.plusDays(14);
        this.returnDate = null;
    }

    public boolean isOverdue() {
        return LocalDate.now().isAfter(dueDate) && returnDate == null;
    }

    public long getOverdueDays() {
        if (returnDate != null && returnDate.isAfter(dueDate)) {
            return ChronoUnit.DAYS.between(dueDate, returnDate);
        } else if (isOverdue()) {
            return ChronoUnit.DAYS.between(dueDate, LocalDate.now());
        }
        return 0;
    }

    public Book getBook() {
        return book;
    }

    public Member getMember() {
        return member;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void returnBook() {
        this.returnDate = LocalDate.now();
    }

    @Override
    public String toString() {
        return "BorrowingRecord{" +
                "book=" + (book != null ? book.getTitle() : "N/A") +
                ", member=" + (member != null ? member.getName() : "N/A") +
                ", borrowDate=" + borrowDate +
                ", dueDate=" + dueDate +
                ", returned=" + (returnDate != null) +
                '}';
    }

    public String getRecordId() {
        return recordId;
    }

    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }
}