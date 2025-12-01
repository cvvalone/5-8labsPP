
package credit;

import credit.command.*;
import credit.service.AIChatService;
import credit.service.OfferSearchService;
import credit.service.OptimizationService;
import credit.service.RepaymentService;
import credit.command.*;
import credit.menu.MenuInvoker;
import credit.menu.MenuPrinter;
import credit.service.*;
import credit.state.AppState;
import credit.util.FileLogger;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        AppState state = new AppState();
        // ensure DB has initial loan offers
        new credit.repo.OfferRepository().seedRandomIfEmpty(3000);
        FileLogger.error("New test log", "That's an init log, trying ", new Exception("That's an init log, trying "));


        AIChatService ai = new AIChatService();
        OfferSearchService offerSearch = new OfferSearchService();
        RepaymentService repay = new RepaymentService();
        OptimizationService opt = new OptimizationService();

        MenuInvoker menu = new MenuInvoker();
        menu.register(1, new ChatWithAssistantCommand(state, ai));
        menu.register(2, new SearchCreditOffersCommand(state, offerSearch));
        menu.register(3, new FilterAndSortCommand(state, offerSearch));
        menu.register(4, new ModelRepaymentCommand(state, repay));
        menu.register(5, new OptimizeRecommendationsCommand(state, opt));
        menu.register(6, new CompareOffersCommand(state));
        menu.register(7, new ExitCommand());

        Scanner sc = new Scanner(System.in);
        while (true) {
            MenuPrinter.print();
            String line = sc.nextLine().trim();
            int optNum;
            try { optNum = Integer.parseInt(line); }
            catch (Exception e) { System.out.println("Введіть число 1-7"); continue; }
            menu.run(optNum);
        }
    }
}
