
package org.example.credit.service;

import org.example.credit.model.LoanOffer;

import java.util.Comparator;
import java.util.List;

public class ComparisonService {
    public LoanOffer cheaperByRate(LoanOffer a, LoanOffer b) {
        return a.annualRatePct <= b.annualRatePct ? a : b;
    }
    public LoanOffer bestOf(List<LoanOffer> offers) {
        return offers.stream().min(Comparator.comparingDouble(o -> o.annualRatePct)).orElse(null);
    }
}
