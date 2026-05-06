import java.util.List;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

class Billing {
    int memberID;
    double totalFines;
    List<Double> paymentHistory;

    public Billing(int memberID) {
        this.memberID = memberID;
        this.totalFines = 0.0;
        this.paymentHistory = new ArrayList<>();
    }

    public void calculateFine(LocalDate dueDate, LocalDate returnDate, double dailyFine) {
        if (returnDate.isAfter(dueDate)) {
            long daysLate = ChronoUnit.DAYS.between(dueDate, returnDate);
            totalFines += daysLate * dailyFine;
        }
    }

    public void addPayment(double amount) {
        if (amount > 0) {
            paymentHistory.add(amount);
            totalFines -= amount;
            if (totalFines < 0) totalFines = 0;
            System.out.println("payment received:"+amount+" from member "+memberID);
        }
    }
    public String getPaymentStatus() {
        if (totalFines == 0) {
            return "No pending fines. All paid!";
        } else {
            return "Pending fines: $" + totalFines;
        }
    }
}
