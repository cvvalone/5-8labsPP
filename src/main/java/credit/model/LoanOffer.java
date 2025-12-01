
package credit.model;

import jakarta.persistence.*;

@Entity
@Table(name = "loan_offers")
public class LoanOffer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public int id;
    public String lender;
    public String productName;
    public int minTermMonths;
    public int maxTermMonths;
    public int minAmount;
    public int maxAmount;
    public double annualRatePct;
    public double originationFeePct;
    @Embedded
    public FlexOptions flex;

    public LoanOffer() {}

    public LoanOffer(String lender, String productName, int minTermMonths, int maxTermMonths,
                     int minAmount, int maxAmount, double annualRatePct, double originationFeePct, FlexOptions flex) {
        this.lender = lender;
        this.productName = productName;
        this.minTermMonths = minTermMonths;
        this.maxTermMonths = maxTermMonths;
        this.minAmount = minAmount;
        this.maxAmount = maxAmount;
        this.annualRatePct = annualRatePct;
        this.originationFeePct = originationFeePct;
        this.flex = flex;
    }

    public LoanOffer(String lender, double annualRatePct, int termMonths, int amount) {
        this.lender = lender;
        this.productName = "Standard Loan";
        this.minTermMonths = termMonths;
        this.maxTermMonths = termMonths;
        this.minAmount = amount;
        this.maxAmount = amount;
        this.annualRatePct = annualRatePct;
        this.originationFeePct = 0.0;
        this.flex = new FlexOptions(false, false);
    }

    @Override
    public String toString() {
        return lender + " | " + productName + " | " + annualRatePct + "% | " +
               minTermMonths + "-" + maxTermMonths + " міс | " + minAmount + "-" + maxAmount + " грн | " + flex;
    }
}
