package fr.ece.autoloc.demo;

import fr.ece.autoloc.domain.*;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Optional development-only demo: turn on with --autoloc.demo.contract-payment=true. */
@Component
@ConditionalOnProperty(name = "autoloc.demo.contract-payment", havingValue = "true")
public class ContractPaymentLabRunner implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(ContractPaymentLabRunner.class);
    private final EntityManager em;

    public ContractPaymentLabRunner(EntityManager em) { this.em = em; }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Contract contract = new Contract();
        contract.setSignatureDate(LocalDate.now());
        contract.setTotalAmount(new BigDecimal("150.00"));
        contract.setValid(true);

        Payment payment1 = payment("50.00");
        contract.addPayment(payment1);
        em.persist(contract); // cascade PERSIST
        em.flush();
        log.info("AUTOLOC LAB TEST: after cascade persist -> payment count = {}", count(contract));

        contract.removePayment(payment1); // orphanRemoval = true
        em.flush();
        log.info("AUTOLOC LAB TEST: after orphan removal -> payment count = {}", count(contract));

        contract.addPayment(payment("75.00"));
        contract.addPayment(payment("25.00"));
        em.flush();
        log.info("AUTOLOC LAB TEST: before deleting contract -> payment count = {}", count(contract));
        long contractId = contract.getContractId();
        em.remove(contract); // cascade REMOVE
        em.flush();
        long remaining = em.createQuery("SELECT COUNT(p) FROM Payment p WHERE p.contract.contractId = :id", Long.class)
            .setParameter("id", contractId).getSingleResult();
        log.info("AUTOLOC LAB TEST: after deleting contract -> payment count = {}", remaining);
    }

    private Payment payment(String amount) {
        Payment p = new Payment();
        p.setAmount(new BigDecimal(amount));
        p.setPaymentDate(LocalDate.now());
        p.setPaymentMethod(PaymentMethod.CARD);
        return p;
    }

    private long count(Contract c) {
        return em.createQuery("SELECT COUNT(p) FROM Payment p WHERE p.contract = :c", Long.class)
                .setParameter("c", c).getSingleResult();
    }
}
