import java.util.*;
public class Book {
    String bookId;
    private String title;
    private String author;
    private String publicationYear;
    private String genre;
    private boolean isAvailable;

    public Book(String bookId, String title, String author, String publicationYear, String genre) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.publicationYear = publicationYear;
        this.genre = genre;
        this.isAvailable = true;
    }


    public int getBookIdInt() {
        return Integer.parseInt(this.bookId);
    }
    // ------------------------------------------------------------------

    // Required for update operations from BookBST
    public void updateBookInfo(String title, String author, String genre, String publicationYear) {
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.publicationYear = publicationYear;
    }

    public String getBookId() {
        return bookId;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getPublicationYear(){
        return publicationYear;
    }

    public String getGenre() {
        return genre;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public String getBookDetails() {
        return "Book{" +
                "bookId='" + bookId + '\'' +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", available=" + isAvailable +
                '}';
    }
}