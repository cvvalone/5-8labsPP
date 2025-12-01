package credit.repo;

import credit.config.HibernateUtil;
import credit.model.FlexOptions;
import credit.model.LoanOffer;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class OfferRepositoryTest {

    @AfterEach
    void cleanup() {
        // Після кожного тесту повертаємо SessionFactory до реального
        HibernateUtil.setSessionFactory(null);
    }

    SessionFactory mockFactory() {
        return mock(SessionFactory.class);
    }

    Session mockSession(SessionFactory f) {
        Session s = mock(Session.class);
        when(f.openSession()).thenReturn(s);
        return s;
    }

    @Test
    void fallbackReturnsFixedOffers() {
        OfferRepository repo = new OfferRepository();
        List<LoanOffer> list = repo.fallback();

        assertEquals(5, list.size());
        assertEquals("Monobank", list.get(0).lender);
        assertEquals("Raiffeisen", list.get(4).lender);
    }

    @Test
    void savePersistsAndCommits() {
        SessionFactory f = mockFactory();
        Session s = mockSession(f);
        Transaction tx = mock(Transaction.class);

        when(s.beginTransaction()).thenReturn(tx);

        HibernateUtil.setSessionFactory(f);

        OfferRepository repo = new OfferRepository();
        LoanOffer offer = new LoanOffer();

        repo.save(offer);

        verify(s).persist(offer);
        verify(tx).commit();
        verify(s).close();
    }

    @Test
    void findAllReturnsQueryData() {
        SessionFactory f = mockFactory();
        Session s = mockSession(f);
        HibernateUtil.setSessionFactory(f);

        Query<LoanOffer> q = mock(Query.class);
        when(s.createQuery("FROM LoanOffer", LoanOffer.class)).thenReturn(q);

        List<LoanOffer> mocked = List.of(new LoanOffer(), new LoanOffer());
        when(q.list()).thenReturn(mocked);

        OfferRepository repo = new OfferRepository();
        List<LoanOffer> result = repo.findAll();

        assertEquals(2, result.size());
        verify(s).createQuery("FROM LoanOffer", LoanOffer.class);
        verify(s).close();
    }

    @Test
    void findFilteredFiltersByFlexCorrectly() {
        SessionFactory f = mockFactory();
        Session s = mockSession(f);
        HibernateUtil.setSessionFactory(f);

        Query<LoanOffer> q = mock(Query.class);
        when(s.createQuery(anyString(), eq(LoanOffer.class))).thenReturn(q);
        when(q.setParameter(anyString(), any())).thenReturn(q);

        // Базовий набір
        List<LoanOffer> base = List.of(
                new LoanOffer("A","x",1,50,1,100000,10,0,new FlexOptions(true,true)),   // both
                new LoanOffer("B","x",1,50,1,100000,10,0,new FlexOptions(true,false)),  // early only
                new LoanOffer("C","x",1,50,1,100000,10,0,new FlexOptions(false,true)),  // line only
                new LoanOffer("D","x",1,50,1,100000,10,0,null)                           // no flex
        );

        // ❗ На кожен виклик q.list() своя копія списку
        List<LoanOffer> sample1 = new ArrayList<>(base);
        List<LoanOffer> sample2 = new ArrayList<>(base);

        when(q.list()).thenReturn(sample1, sample2);

        OfferRepository repo = new OfferRepository();

        // 1) early=true, line=true -> тільки A
        List<LoanOffer> both = repo.findFiltered(5000, 12, 20, true, true);
        assertEquals(1, both.size());
        assertEquals("A", both.get(0).lender);

        // 2) без flex-фільтра -> усі 4
        List<LoanOffer> all = repo.findFiltered(5000, 12, 20, false, false);
        assertEquals(4, all.size());
    }

    @Test
    void seedRandomIfEmptySkipsIfAlreadyHasData() {
        SessionFactory f = mockFactory();
        Session s = mockSession(f);
        HibernateUtil.setSessionFactory(f);

        Query<Long> countQuery = mock(Query.class);
        when(s.createQuery("SELECT COUNT(l) FROM LoanOffer l", Long.class)).thenReturn(countQuery);
        when(countQuery.getSingleResult()).thenReturn(10L); // вже є дані

        OfferRepository repo = new OfferRepository();
        repo.seedRandomIfEmpty(5);

        // друга сесія не повинна відкриватися
        verify(f, times(1)).openSession();
    }

    @Test
    void seedRandomIfEmptyInsertsWhenNoData() {
        SessionFactory f = mockFactory();
        Session s1 = mockSession(f);  // для count
        Session s2 = mock(Session.class); // для інсерта
        when(f.openSession()).thenReturn(s1, s2);

        HibernateUtil.setSessionFactory(f);

        Query<Long> countQuery = mock(Query.class);
        when(s1.createQuery("SELECT COUNT(l) FROM LoanOffer l", Long.class)).thenReturn(countQuery);
        when(countQuery.getSingleResult()).thenReturn(0L);

        Transaction tx = mock(Transaction.class);
        when(s2.beginTransaction()).thenReturn(tx);

        OfferRepository repo = new OfferRepository();
        repo.seedRandomIfEmpty(3);

        verify(s2, atLeast(1)).persist(any(LoanOffer.class));
        verify(tx).commit();
    }
}
