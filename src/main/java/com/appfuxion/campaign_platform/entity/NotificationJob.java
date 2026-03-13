package com.appfuxion.campaign_platform.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "notification_jobs", uniqueConstraints = {
	/**
     * Idempotency key - prevents duplicate notifications 
     * to the same recipient in the same campaign
     */
    @UniqueConstraint(columnNames = {"campaign_id", "recipient_id"})	
})
public class NotificationJob {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
    @Enumerated(EnumType.STRING)
    private NotificationStatus status = NotificationStatus.PENDING;
    
    /**
     * Tracks how many times we've retried sending this notification
     */
    private int retryCount = 0;

    private static final int MAX_RETRIES = 3;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    @ManyToOne
    @JoinColumn(name = "campaign_id")
    @NotNull(message = "Campaign is required")
    private Campaign campaign;
    
    @ManyToOne
    @JoinColumn(name = "recipient_id")
    @NotNull(message = "Recipient is required")
    private Recipient recipient;
    
    public NotificationJob() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Check if this job can still be retried
     */
    public boolean canRetry() {
        return retryCount < MAX_RETRIES && status == NotificationStatus.FAILED;
    }
    
    
    //Getters and Setters
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}

	public NotificationStatus getStatus() {
		return status;
	}
	public void setStatus(NotificationStatus status) {
		this.status = status;
		this.updatedAt = LocalDateTime.now();
	}

	public int getRetryCount() {
		return retryCount;
	}
	public void setRetryCount(int retryCount) {
		this.retryCount = retryCount;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}
	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}
	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}

	public Campaign getCampaign() {
		return campaign;
	}
	public void setCampaign(Campaign campaign) {
		this.campaign = campaign;
	}

	public Recipient getRecipient() {
		return recipient;
	}
	public void setRecipient(Recipient recipient) {
		this.recipient = recipient;
	}

	public static int getMaxRetries() {
		return MAX_RETRIES;
	}

}
