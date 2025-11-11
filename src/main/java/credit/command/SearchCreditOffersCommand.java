
package credit.command;

import credit.model.LoanOffer;
import credit.model.SearchCriteria;
import credit.service.OfferSearchService;
import credit.state.AppState;

import java.util.List;

public class SearchCreditOffersCommand implements Command {
    private final AppState state;
    private final OfferSearchService offerSearch;

    public SearchCreditOffersCommand(AppState state, OfferSearchService offerSearch) {
        this.state = state; this.offerSearch = offerSearch;
    }

    @Override public void execute() {
        SearchCriteria c = state.getCriteria();
        if (c == null || c.getAmount() == 0 || c.getTermMonths() == 0) {
            System.out.println("❗ Спочатку опишіть параметри (п.1)");
            return;
        }
        List<LoanOffer> offers = offerSearch.search(c);
        state.setLastOffers(offers);
        if (offers.isEmpty()) System.out.println("🙅 Нічого не знайдено.");
        else {
            System.out.println("💰 Пропозиції:");
            int i = 1;
            for (LoanOffer o : offers) System.out.println(" " + (i++) + ") " + o);
        }
    }
}
