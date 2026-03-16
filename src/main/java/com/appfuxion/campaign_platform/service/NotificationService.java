package com.appfuxion.campaign_platform.service;

import java.util.List;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.appfuxion.campaign_platform.entity.*;
import com.appfuxion.campaign_platform.repository.*;

@Service
public class NotificationService {
	private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @Autowired
    private NotificationJobRepository notificationJobRepository;

    @Autowired
    private DeliveryAttemptRepository deliveryAttemptRepository;

    @Autowired
    private CampaignRepository campaignRepository;

    private final Random random = new Random();

    /**
     * Rate limit: 100 requests per minute per channel.
     * Simple counter that resets every 60 seconds.
     */
    private int requestCount = 0;
    private long windowStart = System.currentTimeMillis();
    private static final int RATE_LIMIT = 100;
    private static final long WINDOW_MS = 60000; // 1 minute

    /**
     * Processes all PENDING notifications for a campaign.
     * Runs asynchronously — the API returns immediately
     * while this runs in the background.
     */
    @Async
    public void processNotifications(Long campaignId) {
        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new RuntimeException("Campaign not found"));

        campaign.setStatus(CampaignStatus.RUNNING);
        campaignRepository.save(campaign);

        List<NotificationJob> pendingJobs = notificationJobRepository
                .findByCampaignIdAndStatus(campaignId, NotificationStatus.PENDING);

        logger.info("Processing {} notifications for campaign {}", 
                pendingJobs.size(), campaignId);

        int sentCount = campaign.getSentCount();
        int failedCount = campaign.getFailedCount();

        for (NotificationJob job : pendingJobs) {
            // Check rate limit before sending
            checkRateLimit();

            job.setStatus(NotificationStatus.PROCESSING);
            notificationJobRepository.save(job);

            // Attempt to send the notification
            boolean success = sendNotification(job);

            if (success) {
                job.setStatus(NotificationStatus.SENT);
                sentCount++;
            } else {
                job.setRetryCount(job.getRetryCount() + 1);
                job.setStatus(NotificationStatus.FAILED);

                if (job.canRetry()) {
                    exponentialBackoff(job.getRetryCount());
                    job.setStatus(NotificationStatus.PENDING);
                } else {
                    failedCount++;
                }
            }

            notificationJobRepository.save(job);

            // Update campaign counts
            campaign.setSentCount(sentCount);
            campaign.setFailedCount(failedCount);
            campaignRepository.save(campaign);
        }

        // Mark campaign as completed or failed
        if (failedCount == campaign.getTotalRecipients()) {
            campaign.setStatus(CampaignStatus.FAILED);
        } else {
            campaign.setStatus(CampaignStatus.COMPLETED);
        }
        campaignRepository.save(campaign);

        logger.info("Campaign {} completed. Sent: {}, Failed: {}", 
                campaignId, sentCount, failedCount);
    }

    /**
     * Simulates sending a notification.
     * Provider behaviour from requirements:
     * - Latency: 50-200ms
     * - Failure rate: 15-25%
     * Records each attempt in DeliveryAttempt.
     */
    private boolean sendNotification(NotificationJob job) {
        long startTime = System.currentTimeMillis();

        // Simulate provider latency (50-200ms)
        try {
            Thread.sleep(50 + random.nextInt(151));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Simulate 15-25% failure rate (roughly 20%)
        boolean success = random.nextInt(100) >= 20;

        long responseTime = System.currentTimeMillis() - startTime;

        // Log the delivery attempt
        DeliveryAttempt attempt = new DeliveryAttempt();
        attempt.setNotificationJob(job);
        attempt.setAttemptNumber(job.getRetryCount() + 1);
        attempt.setSuccess(success);
        attempt.setResponseTimeMs(responseTime);

        if (!success) {
            attempt.setErrorMessage(getRandomError());
        }

        deliveryAttemptRepository.save(attempt);

        // PII is masked in logs for GDPR/SOC2 compliance
        logger.info("Notification - tenant: {}, campaign: {}, job: {}, " +
                "recipient: {}, attempt: {}, status: {}, responseTime: {}ms",
                job.getCampaign().getTenant().getId(),
                job.getCampaign().getId(),
                job.getId(),
                maskPii(job.getRecipient().getRecipientId()),
                attempt.getAttemptNumber(),
                success ? "SENT" : "FAILED",
                responseTime);

        return success;
    }

    /**
     * Simple rate limiter: 100 requests per minute.
     * If limit is reached, waits until the window resets.
     */
    private void checkRateLimit() {
        long now = System.currentTimeMillis();

        // Reset counter if window has passed
        if (now - windowStart >= WINDOW_MS) {
            requestCount = 0;
            windowStart = now;
        }

        // If at limit, wait for window to reset
        if (requestCount >= RATE_LIMIT) {
            long waitTime = WINDOW_MS - (now - windowStart);
            logger.info("Rate limit reached. Waiting {}ms", waitTime);
            try {
                Thread.sleep(waitTime);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            requestCount = 0;
            windowStart = System.currentTimeMillis();
        }

        requestCount++;
    }

    /**
     * Simulates different provider error messages
     */
    private String getRandomError() {
        String[] errors = {
            "Provider timeout",
            "Rate limit exceeded",
            "Invalid recipient",
            "Service unavailable",
            "Connection refused"
        };
        return errors[random.nextInt(errors.length)];
    }
    
    /**
     * Exponential backoff: wait longer between each retry
     * Attempt 1: 1 second, Attempt 2: 2 seconds, Attempt 3: 4 seconds
     */
    private void exponentialBackoff(int retryCount) {
        long waitTime = (long) Math.pow(2, retryCount) * 1000;
        logger.info("Exponential backoff: waiting {}ms before retry", waitTime);
        try {
            Thread.sleep(waitTime);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * Masks PII data in logs for GDPR/SOC2 compliance.
     * Example: "ali@email.com" becomes "al***com"
     */
    private String maskPii(String data) {
        if (data == null || data.length() <= 4) return "***";
        return data.substring(0, 2) + "***" + data.substring(data.length() - 3);
    }

}
