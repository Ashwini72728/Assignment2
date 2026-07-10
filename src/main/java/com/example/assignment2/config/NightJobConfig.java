package com.example.assignment2.config;

import com.example.assignment2.model.BatchJobAudit;
import com.example.assignment2.repository.BatchRepository;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class NightJobConfig {
    private static final Logger logger = LoggerFactory.getLogger(NightJobConfig.class);
    private static final String JOB_NAME = "NightJob";

    private final BatchRepository auditRepository;

    private final String instanceId;
    public NightJobConfig( BatchRepository auditRepository, @Value("${INSTANCE_ID:local-instance}") String instanceId) {
        this.auditRepository = auditRepository;
        this.instanceId = instanceId;
    }

    @Scheduled(cron = "0 0 0 * * *", zone = "Asia/Kolkata")
    @SchedulerLock(
            name = "nightlyJobLock",
            lockAtLeastFor = "PT1M",
            lockAtMostFor = "PT2H"
    )
    public void executeNightlyBatch() {
        BatchJobAudit audit = new BatchJobAudit();
        audit.setJobName(JOB_NAME);
        audit.setInstanceId(instanceId);
        audit.setStartedAt(Instant.now());
        audit.setStatus("STARTED");

        audit = auditRepository.save(audit);

        logger.info("Nightly batch started. job={}, instance={}, timestamp={}",
                JOB_NAME, instanceId, audit.getStartedAt());

        try {
            executeLogic();

            audit.setCompletedAt(Instant.now());
            audit.setStatus("SUCCESS");
            auditRepository.save(audit);

            logger.info("Nightly batch completed. job={}, instance={}, timestamp={}",
                    JOB_NAME, instanceId, audit.getCompletedAt());

        } catch (Exception exception) {
            audit.setCompletedAt(Instant.now());
            audit.setStatus("FAILED");
            auditRepository.save(audit);

            logger.error("Nightly batch failed. job={}, instance={}, timestamp={}",
                    JOB_NAME, instanceId, audit.getCompletedAt(), exception);

            throw exception;
        }
    }


    protected void executeLogic() {
       logger.info("Night scheduled job business logic");
    }
}
