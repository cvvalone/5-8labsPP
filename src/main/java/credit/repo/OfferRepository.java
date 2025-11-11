
package credit.repo;

import credit.model.FlexOptions;
import credit.model.LoanOffer;
import credit.model.*;
import java.util.ArrayList;
import java.util.List;

public class OfferRepository {
    public List<LoanOffer> fallback() {
        List<LoanOffer> list = new ArrayList<>();
        list.add(new LoanOffer("Monobank", "Кредит готівкою", 6, 24, 20000, 200000, 18.9, 0.0, new FlexOptions(true, true)));
        list.add(new LoanOffer("PrivatBank", "Експрес кредит", 6, 36, 10000, 250000, 19.9, 1.5, new FlexOptions(true, false)));
        list.add(new LoanOffer("Sense Bank", "Готівковий", 3, 12, 5000, 150000, 17.4, 0.0, new FlexOptions(false, true)));
        list.add(new LoanOffer("Oschadbank", "Кредит", 12, 48, 30000, 300000, 20.5, 1.0, new FlexOptions(true, true)));
        list.add(new LoanOffer("Raiffeisen", "Cash Credit", 6, 24, 15000, 220000, 18.1, 0.5, new FlexOptions(false, false)));
        return list;
    }
}
