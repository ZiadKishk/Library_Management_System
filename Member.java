import java.time.LocalDate;

public class Member {
    private String memberId;
    private String name;
    private String email;
    LocalDate membershipDate;
    private double fines;


    public Member(String memberId, String name, String email, LocalDate membershipDate) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.membershipDate = membershipDate;
        this.fines = 0.0;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getName() {
        return name;
    }

    public double getFines() {
        return fines;
    }

    // Required for loading data from the database
    public void setFines(double fines) {
        this.fines = fines;
    }

    public LocalDate getMembershipDate() {
        return membershipDate;
    }

    public String addFine(double amount) {
        this.fines += amount;
        return String.format("Fine of $%.2f added to member %s. Total fines: $%.2f", amount, this.name, this.fines);
    }

    public String payFine(double amount) {
        this.fines = this.fines - amount;
        return String.format("Payment of $%.2f received from member %s. Remaining fines: $%.2f", amount, this.name, this.fines);
    }

    @Override
    public String toString() {
        return "Member{" +
                "memberId='" + memberId + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", fines=" + fines +
                '}';
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}