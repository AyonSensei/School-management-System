import java.math.BigDecimal;

/** A payment produces a dated receipt and the balance remaining after it. */
public interface Payable {
    FeePayment makePayment(double amount) throws InvalidFeeException;
    BigDecimal calculateDue();
}
