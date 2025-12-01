package credit.repo;

import credit.config.HibernateUtil;
import credit.model.FlexOptions;
import credit.model.LoanOffer;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class OfferRepository {

    private final Random random = new Random();


    /** fallback — НЕ ЧІПАЄМО */
    public List<LoanOffer> fallback() {
        List<LoanOffer> list = new ArrayList<>();
        list.add(new LoanOffer("Monobank", "Кредит готівкою", 6, 24, 20000, 200000, 18.9, 0.0, new FlexOptions(true, true)));
        list.add(new LoanOffer("PrivatBank", "Експрес кредит", 6, 36, 10000, 250000, 19.9, 1.5, new FlexOptions(true, false)));
        list.add(new LoanOffer("Sense Bank", "Готівковий", 3, 12, 5000, 150000, 17.4, 0.0, new FlexOptions(false, true)));
        list.add(new LoanOffer("Oschadbank", "Кредит", 12, 48, 30000, 300000, 20.5, 1.0, new FlexOptions(true, true)));
        list.add(new LoanOffer("Raiffeisen", "Cash Credit", 6, 24, 15000, 220000, 18.1, 0.5, new FlexOptions(false, false)));
        return list;
    }

    /** Збереження в БД */
    public void save(LoanOffer offer) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.persist(offer);
            tx.commit();
        }
    }

    /** Просте отримання всіх */
    public List<LoanOffer> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM LoanOffer", LoanOffer.class).list();
        }
    }

    /** Пошук через SQL */
    public List<LoanOffer> findFiltered(double amount, int term, double rate, boolean early, boolean line) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            String hql = """
                FROM LoanOffer l
                WHERE :amount BETWEEN l.minAmount AND l.maxAmount
                AND :term BETWEEN l.minTermMonths AND l.maxTermMonths
                AND l.annualRatePct <= :rate
                """;

            List<LoanOffer> list = session.createQuery(hql, LoanOffer.class)
                    .setParameter("amount", amount)
                    .setParameter("term", term)
                    .setParameter("rate", rate)
                    .list();

            // ручна фільтрація flex
            if (early || line) {
                list.removeIf(o ->
                        o.flex == null ||
                                (early && !o.flex.earlyRepayment) ||
                                (line && !o.flex.lineIncrease)
                );
            }

            return list;
        }
    }

    /** Генерація великої кількості даних */
    public void seedRandomIfEmpty(int count) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long c = session.createQuery("SELECT COUNT(l) FROM LoanOffer l", Long.class).getSingleResult();
            if (c != null && c > 0) return;
        }

        List<String> banks = List.of("Monobank","PrivatBank","Oschad","Raiffeisen","Sense","PUMB","UKRSIB","KredoBank");
        List<String> products = List.of("Готівковий","Експрес кредит","Кредит на все","Швидкі гроші","Кредит готівкою");

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            Transaction tx = session.beginTransaction();

            for (int i = 0; i < count; i++) {
                String bank = banks.get(random.nextInt(banks.size()));
                String product = products.get(random.nextInt(products.size()));

                int minTerm = random.nextInt(6) + 3;
                int maxTerm = minTerm + random.nextInt(40);

                int minAmount = (random.nextInt(10) + 5) * 1000;
                int maxAmount = minAmount + random.nextInt(250000);

                double r = 8 + random.nextDouble() * 20;
                double fee = random.nextDouble() * 2;

                LoanOffer o = new LoanOffer(
                        bank, product,
                        minTerm, maxTerm,
                        minAmount, maxAmount,
                        r, fee,
                        new FlexOptions(random.nextBoolean(), random.nextBoolean())
                );

                session.persist(o);
            }

            tx.commit();
        }
    }
}
