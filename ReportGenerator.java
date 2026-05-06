import java.util.List;
import java.util.Comparator;
import java.util.ArrayList;
import java.time.LocalDate;
public class ReportGenerator {

    private String reportType;
    private List<?> data;

    public ReportGenerator(String reportType, List<?> data) {
        this.reportType = reportType;
        this.data = data;
    }
    public void generateBookReport() {
        System.out.println("Generating Book Report...");
        if (data == null || data.isEmpty()) {
            System.out.println("No books available for report.");
            return;
        }

        List<Book> books = new ArrayList<>();
        for (Object o : data) {
            if (o instanceof Book) {
                books.add((Book) o);
            }
        }

        //books.sort(Comparator.comparingInt(Book::getBookIdInt);

        System.out.println("\n===== BOOK REPORT =====");
        for (Book b : books) {
            System.out.printf(
                    "ID: %d | Title: %s | Author: %s | Status: %s%n",
                    b.getBookId(),
                    b.getTitle(),
                    b.getAuthor(),
                    b.isAvailable() ? "Available" : "Borrowed"
            );
        }
    }
    public void generateMemberReport() {
        System.out.println("Generating Member Report...");
        if (data == null || data.isEmpty()) {
            System.out.println("No members available for report.");
            return;
        }

        List<Member> members = new ArrayList<>();
        for (Object o : data) {
            if (o instanceof Member) members.add((Member) o);
        }

        members.sort((a, b) -> Double.compare(b.getFines(), a.getFines()));

        System.out.println("\n===== MEMBER REPORT =====");
        for (Member m : members) {
            System.out.printf(
                    "ID: %s | Name: %s | Fines: $%.2f%n",
                    m.getMemberId(),
                    m.getName(),
                    m.getFines()
            );
        }
    }
    public void generateBorrowingReport() {
        System.out.println("Generating Borrowing Report...");
        if (data == null || data.isEmpty()) {
            System.out.println("No borrowing records available for report.");
            return;
        }

        List<BorrowingRecord> records = new ArrayList<>();
        for (Object o : data) {
            if (o instanceof BorrowingRecord) records.add((BorrowingRecord) o);
        }

        records.sort(Comparator.comparing(BorrowingRecord::getDueDate));

        System.out.println("\n===== BORROWING REPORT =====");
        for (BorrowingRecord r : records) {
            System.out.printf(
                    "Book: %s | Member: %s | Borrowed: %s | Due: %s | Overdue: %s%n",
                    r.getBook().getTitle(),
                    r.getMember().getName(),
                    r.getBorrowDate(),
                    r.getDueDate(),
                    r.isOverdue() ? "YES" : "NO"
            );
        }
    }
    public static void mergeSort(int[] arr) {
        if (arr.length < 2) return;
        int mid = arr.length / 2;
        int[] left = new int[mid];
        int[] right = new int[arr.length - mid];
        System.arraycopy(arr, 0, left, 0, mid);
        System.arraycopy(arr, mid, right, 0, arr.length - mid);
        mergeSort(left);
        mergeSort(right);
        merge(arr, left, right);
    }
    private static void merge(int[] arr, int[] left, int[] right) {
        int i = 0, j = 0, k = 0;
        while (i < left.length && j < right.length) {
            if (left[i] <= right[j]) arr[k++] = left[i++];
            else arr[k++] = right[j++];
        }
        while (i < left.length) arr[k++] = left[i++];
        while (j < right.length) arr[k++] = right[j++];
    }
    public static void quickSort(int[] arr, int low, int high) {
        if (low < high) {
            int pivotIdx = partition(arr, low, high);
            quickSort(arr, low, pivotIdx - 1);
            quickSort(arr, pivotIdx + 1, high);
        }
    }
    private static int partition(int[] arr, int low, int high) {
        int pivot = arr[high];
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (arr[j] < pivot) {
                i++;
                swap(arr, i, j);
            }
        }
        swap(arr, i + 1, high);
        return i + 1;
    }
    private static void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }
}