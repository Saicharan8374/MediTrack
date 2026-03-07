package main.java.com.airtribe.meditrack.interfaces;

/**
 * Interface for entities that can generate and settle bills.
 */
public interface Payable {

    /**
     * Generate a bill and return total amount due.
     */
    double generateBill();

    /**
     * Apply tax to the given base amount using application tax rate.
     */
    default double applyTax(double baseAmount, double taxRate) {
        return baseAmount + (baseAmount * taxRate);
    }

    /**
     * Returns whether payment has been completed.
     */
    boolean isPaid();
}