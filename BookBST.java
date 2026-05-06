

import java.util.ArrayList;
import java.util.List;

public class BookBST {
    private BSTNode root;

    public BookBST() {
    }

    public boolean addBook(Book book) {
        int newId = book.getBookIdInt(); // Uses the new method

        if (this.root == null) {
            this.root = new BSTNode(book);
            return true;
        } else {
            BSTNode cur = this.root;

            while(true) {
                int curId = cur.book.getBookIdInt(); // Uses the new method

                if (newId == curId) {
                    return false; // Book with same ID already exists
                } else if (newId < curId) { // Numerical comparison
                    if (cur.left == null) {
                        cur.left = new BSTNode(book);
                        return true;
                    }
                    cur = cur.left;
                } else { // newId > curId
                    if (cur.right == null) {
                        cur.right = new BSTNode(book);
                        return true;
                    }
                    cur = cur.right;
                }
            }
        }
    }

    public Book getByID(int id) {
        BSTNode cur = this.root;
        while(cur != null) {
            int curId = cur.book.getBookIdInt(); // Uses the new method

            if (id == curId) {
                return cur.book;
            } else if (id < curId) {
                cur = cur.left;
            } else {
                cur = cur.right;
            }
        }
        return null;
    }

    public boolean updateBookInfo(int id, String title, String author, String genre, int publicationYear) {
        Book b = this.getByID(id);
        if (b == null) {
            return false;
        } else {
            b.updateBookInfo(title, author, genre, String.valueOf(publicationYear));
            return true;
        }
    }

    public String getBookDetails(int id) {
        Book b = this.getByID(id);
        return b == null ? "Book not found." : b.getBookDetails();
    }

    public List<Book> searchByTitle(String titleQuery) {
        List<Book> results = new ArrayList();
        this.inOrderSearchByTitle(this.root, titleQuery.toLowerCase(), results);
        return results;
    }

    private void inOrderSearchByTitle(BSTNode node, String q, List<Book> res) {
        if (node != null) {
            this.inOrderSearchByTitle(node.left, q, res);
            if (node.book.getTitle().toLowerCase().contains(q)) {
                res.add(node.book);
            }

            this.inOrderSearchByTitle(node.right, q, res);
        }
    }

    public List<Book> getAllBooks() {
        List<Book> out = new ArrayList();
        this.inOrderCollect(this.root, out);
        return out;
    }

    private void inOrderCollect(BSTNode node, List<Book> out) {
        if (node != null) {
            this.inOrderCollect(node.left, out);
            out.add(node.book);
            this.inOrderCollect(node.right, out);
        }
    }
}