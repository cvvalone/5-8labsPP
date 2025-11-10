
package org.example.credit.service;

import org.example.credit.model.LoanOffer;

import java.util.List;

public class OptimizationService {
    public LoanOffer findBest(List<LoanOffer> offers) {
        return new ComparisonService().bestOf(offers);
    }
}
