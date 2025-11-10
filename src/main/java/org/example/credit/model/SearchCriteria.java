
package org.example.credit.model;

public class SearchCriteria {
    private double amount;
    private int termMonths;
    private double maxRate;
    private boolean needEarlyRepay;
    private boolean needLineIncrease;

    public double getAmount() { return amount; }
    public int getTermMonths() { return termMonths; }
    public double getMaxRate() { return maxRate; }
    public boolean isNeedEarlyRepay() { return needEarlyRepay; }
    public boolean isNeedLineIncrease() { return needLineIncrease; }

    public void setAmount(double amount) { this.amount = amount; }
    public void setTermMonths(int termMonths) { this.termMonths = termMonths; }
    public void setMaxRate(double maxRate) { this.maxRate = maxRate; }
    public void setNeedEarlyRepay(boolean needEarlyRepay) { this.needEarlyRepay = needEarlyRepay; }
    public void setNeedLineIncrease(boolean needLineIncrease) { this.needLineIncrease = needLineIncrease; }

    @Override
    public String toString() {
        return String.format("%.0f грн / %d міс / ≤ %.2f%% / early=%b / line=%b",
                amount, termMonths, maxRate, needEarlyRepay, needLineIncrease);
    }
}
