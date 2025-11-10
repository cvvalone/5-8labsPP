
package org.example.credit.service;

import org.example.credit.model.LoanOffer;

public class RepaymentService {
    public double monthlyPayment(LoanOffer offer, double amount, int termMonths) {
        double principal = amount + amount * (offer.originationFeePct / 100.0);
        double r = offer.annualRatePct / 100.0 / 12.0;
        if (r == 0) return principal / termMonths;
        return (principal * r) / (1 - Math.pow(1 + r, -termMonths));
    }
}
