package com.appfuxion.campaign_platform.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "campaigns")
public class Campaign {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@NotBlank(message = "Campaign name is required")
	private String name;
	
	/**
	 * Notification channel - EMAIL, SMS or PUSH (push notif)
	 */
	@NotNull(message = "Channel is requried")
	@Enumerated(EnumType.STRING)
	private Channel channel;
	
	@NotBlank(message = "Message template is reuqired")
	@Column(columnDefinition = "TEXT")
	private String messageTemplate;
	
	/**
     * Campaign status tracks the lifecycle:
     * SCHEDULED → RUNNING → COMPLETED or FAILED
     */
    @Enumerated(EnumType.STRING)
    private CampaignStatus status = CampaignStatus.SCHEDULED;
    
    /**
     * Null means send immediately, otherwise send at scheduled time
     */
    private LocalDateTime scheduledTime;
    
    private int totalRecipients = 0;
    private int sentCount = 0;
    private int failedCount = 0;
    
    private LocalDateTime createdAt;
    
    /**
     * Every campaign belongs to a tenant - ensures data isolation
     */
    @ManyToOne
    @JoinColumn(name = "tenant_id")
    @NotNull(message = "Tenant is required")
    private Tenant tenant;

    public Campaign() {
        this.createdAt = LocalDateTime.now();
    }
    
    //Getters and Setters
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}

	public Channel getChannel() {
		return channel;
	}
	public void setChannel(Channel channel) {
		this.channel = channel;
	}

	public String getMessageTemplate() {
		return messageTemplate;
	}
	public void setMessageTemplate(String messageTemplate) {
		this.messageTemplate = messageTemplate;
	}

	public CampaignStatus getStatus() {
		return status;
	}
	public void setStatus(CampaignStatus status) {
		this.status = status;
	}

	public LocalDateTime getScheduledTime() {
		return scheduledTime;
	}
	public void setScheduledTime(LocalDateTime scheduledTime) {
		this.scheduledTime = scheduledTime;
	}

	public int getTotalRecipients() {
		return totalRecipients;
	}
	public void setTotalRecipients(int totalRecipients) {
		this.totalRecipients = totalRecipients;
	}

	public int getSentCount() {
		return sentCount;
	}
	public void setSentCount(int sentCount) {
		this.sentCount = sentCount;
	}

	public int getFailedCount() {
		return failedCount;
	}
	public void setFailedCount(int failedCount) {
		this.failedCount = failedCount;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}
	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public Tenant getTenant() {
		return tenant;
	}
	public void setTenant(Tenant tenant) {
		this.tenant = tenant;
	}
    
    
    
    

}
