
package org.example.credit.command;

import org.example.credit.model.LoanOffer;
import org.example.credit.service.ConsoleIO;
import org.example.credit.service.OfferSearchService;
import org.example.credit.state.AppState;

import java.util.List;

public class FilterAndSortCommand implements Command {
    private final AppState state;
    private final OfferSearchService search;
    private final ConsoleIO io = new ConsoleIO();

    public FilterAndSortCommand(AppState state, OfferSearchService search) {
        this.state = state; this.search = search;
    }

    @Override public void execute() {
        List<LoanOffer> base = state.getLastOffers();
        if (base.isEmpty()) { System.out.println("❗ Спочатку знайдіть пропозиції (п.2)"); return; }

        System.out.println("Сортувати за (rate/term/amount або пусто):");
        String key = io.readLine().trim();
        var sorted = search.sortBy(base, key);

        System.out.println("Фільтр гнучкості: дострокове погашення? (y/n):");
        boolean early = io.readLine().trim().equalsIgnoreCase("y");
        System.out.println("Фільтр гнучкості: збільшення лінії? (y/n):");
        boolean line = io.readLine().trim().equalsIgnoreCase("y");

        var filtered = search.filterFlex(sorted, early, line);
        state.setLastOffers(filtered);

        if (filtered.isEmpty()) System.out.println("🙅 Після фільтрів нічого не залишилось.");
        else {
            System.out.println("🔎 Після фільтрів:");
            int i = 1;
            for (LoanOffer o : filtered) System.out.println(" " + (i++) + ") " + o);
        }
    }
}
