
package org.example.credit.service;

import org.example.credit.model.LoanOffer;
import org.example.credit.model.SearchCriteria;
import org.example.credit.repo.OfferRepository;

import java.util.*;
import java.util.stream.Collectors;

public class OfferSearchService {
    private final OfferRepository repo = new OfferRepository();

    public List<LoanOffer> search(SearchCriteria c) {
        List<LoanOffer> base = repo.fallback();
        return base.stream().filter(o -> {
            boolean ok = true;
            if (c.getAmount() > 0) ok &= (c.getAmount() >= o.minAmount && c.getAmount() <= o.maxAmount);
            if (c.getTermMonths() > 0) ok &= (c.getTermMonths() >= o.minTermMonths && c.getTermMonths() <= o.maxTermMonths);
            if (c.getMaxRate() > 0) ok &= (o.annualRatePct <= c.getMaxRate());
            if (c.isNeedEarlyRepay()) ok &= o.flex != null && o.flex.earlyRepayment;
            if (c.isNeedLineIncrease()) ok &= o.flex != null && o.flex.lineIncrease;
            return ok;
        }).collect(Collectors.toList());
    }

    public List<LoanOffer> sortBy(List<LoanOffer> offers, String key) {
        if (key == null || key.isBlank()) return offers;
        switch (key.toLowerCase()) {
            case "rate" -> offers.sort(Comparator.comparingDouble(o -> o.annualRatePct));
            case "term" -> offers.sort(Comparator.comparingInt(o -> o.minTermMonths));
            case "amount" -> offers.sort(Comparator.comparingInt(o -> o.maxAmount));
            default -> {}
        }
        return offers;
    }

    public List<LoanOffer> filterFlex(List<LoanOffer> offers, boolean early, boolean line) {
        return offers.stream()
          .filter(o -> (!early || (o.flex != null && o.flex.earlyRepayment)) &&
                       (!line || (o.flex != null && o.flex.lineIncrease)))
          .collect(Collectors.toList());
    }
}
