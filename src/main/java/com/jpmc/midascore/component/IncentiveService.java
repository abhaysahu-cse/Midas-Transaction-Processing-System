package com.jpmc.midascore.component;

import com.jpmc.midascore.foundation.Incentive;
import com.jpmc.midascore.foundation.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class IncentiveService {

    private static final Logger logger = LoggerFactory.getLogger(IncentiveService.class);
    private static final String INCENTIVE_URL = "http://localhost:8080/incentive";

    private final RestTemplate restTemplate;

    public IncentiveService() {
        this.restTemplate = new RestTemplate();
    }

    public float getIncentive(Transaction transaction) {
        try {
            Incentive incentive = restTemplate.postForObject(INCENTIVE_URL, transaction, Incentive.class);
            if (incentive != null) {
                return incentive.getAmount();
            }
        } catch (Exception e) {
            logger.warn("Incentive API unavailable, defaulting to 0: {}", e.getMessage());
        }
        return 0f;
    }
}
