package com.appfuxion.campaign_platform.service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.appfuxion.campaign_platform.entity.*;
import com.appfuxion.campaign_platform.repository.*;

@Service
public class CampaignService {
	
	@Autowired
    private CampaignRepository campaignRepository;

    @Autowired
    private RecipientRepository recipientRepository;

    @Autowired
    private NotificationJobRepository notificationJobRepository;

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private NotificationService notificationService;
    
    private static final Logger logger = LoggerFactory.getLogger(CampaignService.class);
	
	public List<Campaign> findAll(){
		return campaignRepository.findAll();
	}
	
	public Optional<Campaign> findById(Long id){
		return campaignRepository.findById(id);
	}
	
	/**
     * Simulated global suppression list.
     * In production, this would be a database table.
     * Recipients who opted out of specific channels.
     */
    private static final List<String> SUPPRESSED_RECIPIENTS = List.of("R002");

    private boolean isSuppressed(String recipientId) {
        return SUPPRESSED_RECIPIENTS.contains(recipientId);
    }
	
	public Campaign createCampaign(Long tenantId, String name,
			Channel channel, String messageTemplate,
			MultipartFile csvFile) throws Exception {
		
		//1: Find the tenant
		Tenant tenant = tenantRepository.findById(tenantId)
				.orElseThrow(() -> new RuntimeException("Tenant not found"));
		
		
		//2: Create campaign record
		Campaign campaign = new Campaign();
		campaign.setName(name);
        campaign.setChannel(channel);
        campaign.setMessageTemplate(messageTemplate);
        campaign.setTenant(tenant);
        campaign = campaignRepository.save(campaign);
		
        //3: Stream CSV and store recipients line-by-line
        List<Recipient> recipients = parseCsv(csvFile, campaign);
        campaign.setTotalRecipients(recipients.size());
        campaign = campaignRepository.save(campaign);

        //4: Create a NotificationJob for each recipient
        for (Recipient recipient : recipients) {
            NotificationJob job = new NotificationJob();
            job.setCampaign(campaign);
            job.setRecipient(recipient);

            // Check global suppression list
            if (isSuppressed(recipient.getRecipientId())) {
                job.setStatus(NotificationStatus.SKIPPED);
                logger.info("Recipient {} is suppressed - marking as SKIPPED", 
                        recipient.getRecipientId());
            }

            notificationJobRepository.save(job);
        }

        //5: Kick off async processing (non-blocking)
        notificationService.processNotifications(campaign.getId());

        return campaign;
        
	}
	
	
	/**
     * Streams CSV file line-by-line to avoid loading
     * entire file into memory (handles large files safely).
     * 
     * Expected format: recipientId,email,phone
     */
	private List<Recipient> parseCsv(MultipartFile file, 
			Campaign campaign) throws Exception {
		
		List<Recipient> recipients = new ArrayList<>();
		
		try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream()))) {

            String line;
            boolean isHeader = true;

            while ((line = reader.readLine()) != null) {
                // Skip the header row
                if (isHeader) {
                    isHeader = false;
                    continue;
                }

                String[] fields = line.split(",");
                if (fields.length >= 1) {
                    Recipient recipient = new Recipient();
                    recipient.setRecipientId(fields[0].trim());
                    if (fields.length >= 2) recipient.setEmail(fields[1].trim());
                    if (fields.length >= 3) recipient.setPhone(fields[2].trim());
                    recipient.setCampaign(campaign);
                    recipients.add(recipientRepository.save(recipient));
                }
            }
        }
		
		return recipients;
		
	}
	
	/**
     * Retry all failed notification jobs for a campaign.
     * Only retries jobs that haven't exceeded max retry limit.
     */
    public Campaign retryFailures(Long campaignId) {
        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new RuntimeException("Campaign not found"));

        List<NotificationJob> failedJobs = notificationJobRepository
                .findByCampaignIdAndStatus(campaignId, NotificationStatus.FAILED);

        for (NotificationJob job : failedJobs) {
            if (job.canRetry()) {
                job.setStatus(NotificationStatus.PENDING);
                notificationJobRepository.save(job);
            }
        }

        // Reprocess the pending jobs
        notificationService.processNotifications(campaignId);

        return campaign;
    }
	
}
	
