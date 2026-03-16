package com.appfuxion.campaign_platform.controller;

import com.appfuxion.campaign_platform.entity.Campaign;
import com.appfuxion.campaign_platform.entity.Channel;
import com.appfuxion.campaign_platform.service.CampaignService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * REST Controller for handling all Campaign-related HTTP requests.
 * Provides CRUD operations and notification processing for campaigns.
 */
@RestController
@RequestMapping("/api/campaigns")
public class CampaignController {

    @Autowired
    private CampaignService campaignService;

    /**
     * GET /api/campaigns — list all campaigns
     * @return List of all campaigns with 200 OK status
     */
    @GetMapping
    public List<Campaign> getAllCampaigns() {
        return campaignService.findAll();
    }

    /**
     * GET /api/campaigns/{id} — get campaign details
     * @return Campaign entity with 200 OK if found, 404 NOT FOUND if not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<Campaign> getCampaignById(@PathVariable Long id) {
        Campaign campaign = campaignService.findById(id)
                .orElseThrow(() -> new RuntimeException("Campaign not found with id: " + id));
        return ResponseEntity.ok(campaign);
    }

    /**
     * POST /api/campaigns — create a new campaign with CSV upload.
     * Processes notifications asynchronously in the background.
     * @return Created Campaign entity with 202 ACCEPTED status
     */
    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<Campaign> createCampaign(
            @RequestParam Long tenantId,
            @RequestParam String name,
            @RequestParam Channel channel,
            @RequestParam String messageTemplate,
            @RequestParam MultipartFile csvFile) throws Exception {

        if (csvFile.isEmpty()) {
            throw new RuntimeException("CSV file is required and cannot be empty");
        }

        Campaign campaign = campaignService.createCampaign(
                tenantId, name, channel, messageTemplate, csvFile);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(campaign);
    }

    /**
     * POST /api/campaigns/{id}/retry-failures — retry failed notifications
     * Only retries jobs that haven't exceeded the max retry limit.
     * @return Updated Campaign entity with 200 OK if found, 404 NOT FOUND if not found
     */
    @PostMapping("/{id}/retry-failures")
    public ResponseEntity<Campaign> retryFailures(@PathVariable Long id) {
        Campaign campaign = campaignService.retryFailures(id);
        return ResponseEntity.ok(campaign);
    }
}