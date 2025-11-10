
package org.example.credit.model;

public class FlexOptions {
    public boolean earlyRepayment;
    public boolean lineIncrease;

    public FlexOptions(boolean earlyRepayment, boolean lineIncrease) {
        this.earlyRepayment = earlyRepayment;
        this.lineIncrease = lineIncrease;
    }

    @Override
    public String toString() {
        return "flex{early=" + earlyRepayment + ", line=" + lineIncrease + "}";
    }
}
