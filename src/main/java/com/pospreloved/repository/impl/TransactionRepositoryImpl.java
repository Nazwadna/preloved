package com.pospreloved.repository.impl;

import com.pospreloved.entity.TransactionDetail;
import com.pospreloved.entity.TransactionHeader;
import com.pospreloved.repository.TransactionRepository;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public class TransactionRepositoryImpl implements TransactionRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public TransactionHeader save(TransactionHeader header) {
        if (header.getId() == null) {
            em.persist(header);
            return header;
        } else {
            return em.merge(header);
        }
    }

    @Override
    public Optional<TransactionHeader> findById(Long id) {
        return Optional.ofNullable(em.find(TransactionHeader.class, id));
    }

    @Override
    public Optional<TransactionHeader> findByInvoice(String invoice) {
        return em.createQuery("SELECT h FROM TransactionHeader h WHERE h.invoiceNumber = :inv", TransactionHeader.class)
                .setParameter("inv", invoice)
                .getResultStream().findFirst();
    }

    @Override
    public List<TransactionHeader> findAll() {
        return em.createQuery("SELECT h FROM TransactionHeader h ORDER BY h.dateTime DESC", TransactionHeader.class)
                .getResultList();
    }

    @Override
    public List<TransactionHeader> findByDate(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(LocalTime.MAX);
        return em.createQuery("SELECT h FROM TransactionHeader h WHERE h.dateTime BETWEEN :s AND :e ORDER BY h.dateTime DESC", TransactionHeader.class)
                .setParameter("s", start)
                .setParameter("e", end)
                .getResultList();
    }

    @Override
    public List<TransactionDetail> findDetailsByTransactionId(Long transactionId) {
        return em.createQuery("SELECT d FROM TransactionDetail d WHERE d.transaction.id = :id", TransactionDetail.class)
                .setParameter("id", transactionId)
                .getResultList();
    }
}
