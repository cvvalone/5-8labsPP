
package org.example.credit.command;

import org.example.credit.model.LoanOffer;
import org.example.credit.model.SearchCriteria;
import org.example.credit.service.ConsoleIO;
import org.example.credit.service.RepaymentService;
import org.example.credit.state.AppState;

import java.util.List;

public class ModelRepaymentCommand implements Command {
    private final AppState state;
    private final RepaymentService repay;
    private final ConsoleIO io = new ConsoleIO();

    public ModelRepaymentCommand(AppState state, RepaymentService repay) {
        this.state = state; this.repay = repay;
    }

    @Override public void execute() {
        List<LoanOffer> offers = state.getLastOffers();
        if (offers.isEmpty()) { System.out.println("❗ Спочатку знайдіть пропозиції (п.2)"); return; }

        System.out.println("Оберіть # пропозиції для моделювання платежів:");
        int idx = Integer.parseInt(io.readLine().trim()) - 1;
        if (idx < 0 || idx >= offers.size()) { System.out.println("Некоректний індекс"); return; }
        LoanOffer offer = offers.get(idx);

        SearchCriteria c = state.getCriteria();
        double monthly = repay.monthlyPayment(offer, c.getAmount(), c.getTermMonths());
        System.out.printf("💳 Розрахунок платежу: ~ %.2f грн/місяць (ставка %.2f%%, fee %.2f%%)%n",
                monthly, offer.annualRatePct, offer.originationFeePct);
    }
}
