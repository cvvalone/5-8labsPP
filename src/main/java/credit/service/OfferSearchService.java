package credit.service;

import credit.model.LoanOffer;
import credit.model.SearchCriteria;
import credit.repo.OfferRepository;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class OfferSearchService {

    private final OfferRepository repo = new OfferRepository();

    /**
     * Пошук: спочатку з БД, якщо там нічого — fallback як раніше.
     */
    public List<LoanOffer> search(SearchCriteria c) {

        // 1. шукаємо у БД
        List<LoanOffer> dbResults = repo.findFiltered(
                c.getAmount(),
                c.getTermMonths(),
                c.getMaxRate(),
                c.isNeedEarlyRepay(),
                c.isNeedLineIncrease()
        );

        if (!dbResults.isEmpty()) {
            return dbResults;
        }

        // 2. якщо в БД немає — fallback як у старій версії
        List<LoanOffer> base = repo.fallback();

        return base.stream().filter(o -> {
            boolean ok = true;

            if (c.getAmount() > 0)
                ok &= (c.getAmount() >= o.minAmount && c.getAmount() <= o.maxAmount);

            if (c.getTermMonths() > 0)
                ok &= (c.getTermMonths() >= o.minTermMonths && c.getTermMonths() <= o.maxTermMonths);

            if (c.getMaxRate() > 0)
                ok &= (o.annualRatePct <= c.getMaxRate());

            if (c.isNeedEarlyRepay())
                ok &= o.flex != null && o.flex.earlyRepayment;

            if (c.isNeedLineIncrease())
                ok &= o.flex != null && o.flex.lineIncrease;

            return ok;
        }).collect(Collectors.toList());
    }

    public List<LoanOffer> sortBy(List<LoanOffer> offers, String key) {
        if (key == null || key.isBlank()) return offers;

        switch (key.toLowerCase()) {
            case "rate" -> offers.sort(Comparator.comparingDouble(o -> o.annualRatePct));
            case "term" -> offers.sort(Comparator.comparingInt(o -> o.minTermMonths));
            case "amount" -> offers.sort(Comparator.comparingInt(o -> o.maxAmount));
        }
        return offers;
    }

    public List<LoanOffer> filterFlex(List<LoanOffer> offers, boolean early, boolean line) {
        return offers.stream()
                .filter(o ->
                        (!early || (o.flex != null && o.flex.earlyRepayment)) &&
                                (!line || (o.flex != null && o.flex.lineIncrease))
                )
                .collect(Collectors.toList());
    }
}
