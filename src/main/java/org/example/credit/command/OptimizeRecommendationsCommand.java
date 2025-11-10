
package org.example.credit.command;

import org.example.credit.model.LoanOffer;
import org.example.credit.service.OptimizationService;
import org.example.credit.state.AppState;

import java.util.List;

public class OptimizeRecommendationsCommand implements Command {
    private final AppState state;
    private final OptimizationService opt;

    public OptimizeRecommendationsCommand(AppState state, OptimizationService opt) {
        this.state = state; this.opt = opt;
    }

    @Override public void execute() {
        List<LoanOffer> offers = state.getLastOffers();
        if (offers.isEmpty()) { System.out.println("❗ Спочатку знайдіть пропозиції (п.2)"); return; }
        LoanOffer best = opt.findBest(offers);
        System.out.println("🤖 Рекомендація оптимізатора: " + (best == null ? "—" : best.toString()));
    }
}
