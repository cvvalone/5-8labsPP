
package org.example.credit.state;

import org.example.credit.model.SearchCriteria;
import org.example.credit.model.LoanOffer;
import java.util.ArrayList;
import java.util.List;

public class AppState {
    private SearchCriteria criteria;
    private final List<LoanOffer> lastOffers = new ArrayList<>();

    public SearchCriteria getCriteria() { return criteria; }
    public void setCriteria(SearchCriteria c) { this.criteria = c; }

    public List<LoanOffer> getLastOffers() { return lastOffers; }
    public void setLastOffers(List<LoanOffer> offers) {
        lastOffers.clear();
        if (offers != null) lastOffers.addAll(offers);
    }
}
