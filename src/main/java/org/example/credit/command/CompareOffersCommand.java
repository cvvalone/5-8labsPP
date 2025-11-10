
package org.example.credit.command;

import org.example.credit.model.LoanOffer;
import org.example.credit.state.AppState;
import org.example.credit.service.ComparisonService;

import java.util.List;

public class CompareOffersCommand implements Command {
    private final AppState state;
    private final ComparisonService cmp = new ComparisonService();

    public CompareOffersCommand(AppState state) { this.state = state; }

    @Override public void execute() {
        List<LoanOffer> offers = state.getLastOffers();
        if (offers.size() < 2) { System.out.println("❗ Потрібно мінімум 2 пропозиції (знайдіть їх у п.2)"); return; }
        LoanOffer better = cmp.cheaperByRate(offers.get(0), offers.get(1));
        System.out.println("⚖️ Краще між перших двох: " + better);
    }
}
