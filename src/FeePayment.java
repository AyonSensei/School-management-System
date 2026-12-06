import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Immutable receipt. Payable handles money; Serializable preserves the receipt locally. */
public record FeePayment(String studentId, LocalDate date, BigDecimal amount,
                         BigDecimal remainingDue) implements Payable, Serializable {
    private static final long serialVersionUID = 0L; // Original record's serialization UID.

    public FeePayment(String studentId, LocalDate date, BigDecimal amount) {
        this(studentId, date, amount, null);
    }

    /** Start from the current tuition less the student's complete payment history. */
    static FeePayment openingBalance(String studentId, BigDecimal balance) {
        return new FeePayment(studentId, LocalDate.now(), BigDecimal.ZERO, balance);
    }

    @Override public BigDecimal calculateDue() {
        if (remainingDue == null) throw new IllegalStateException("This historical receipt has no balance snapshot.");
        return remainingDue;
    }
    @Override public FeePayment makePayment(double amount) throws InvalidFeeException {
        if (!Double.isFinite(amount)) throw new InvalidFeeException("Enter a finite payment.");
        return makePayment(BigDecimal.valueOf(amount));
    }
    /** Exact decimal overload used for console amounts of any supported size. */
    public FeePayment makePayment(BigDecimal payment) throws InvalidFeeException {
        BigDecimal due = calculateDue();
        if (payment.signum() <= 0 || payment.stripTrailingZeros().scale() > 2 || payment.compareTo(due) > 0)
            throw new InvalidFeeException("Enter a positive payment within the balance, with at most two decimal places.");
        return new FeePayment(studentId, LocalDate.now(), payment, due.subtract(payment));
    }
}
