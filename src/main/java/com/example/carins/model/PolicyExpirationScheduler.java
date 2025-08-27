package com.example.carins.scheduler;

import com.example.carins.model.InsurancePolicy;
import com.example.carins.repo.InsurancePolicyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class PolicyExpirationScheduler {

    private static final Logger log = LoggerFactory.getLogger(PolicyExpirationScheduler.class);

    private final InsurancePolicyRepository policyRepository;

    // Set pentru a evita spam-ul (păstrăm ID-urile polițelor deja logate)
    private final Set<Long> alreadyLogged = new HashSet<>();

    public PolicyExpirationScheduler(InsurancePolicyRepository policyRepository) {
        this.policyRepository = policyRepository;
    }

    /**
     * Rulează la fiecare 5 minute.
     * Caută polițele care au expirat azi și loghează dacă nu au fost logate deja.
     */
    @Scheduled(fixedRate = 5 * 60 * 1000) // la fiecare 5 minute
    public void checkExpiredPolicies() {
        LocalDate today = LocalDate.now();

        List<InsurancePolicy> expiredToday = policyRepository.findByEndDate(today.minusDays(1));

        for (InsurancePolicy policy : expiredToday) {
            if (!alreadyLogged.contains(policy.getId())) {
                log.info("Policy {} for car {} expired on {}",
                        policy.getId(), policy.getCar().getId(), policy.getEndDate());
                alreadyLogged.add(policy.getId());
            }
        }
    }
}
