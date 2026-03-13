package com.appfuxion.campaign_platform.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "recipients")
public class Recipient {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	/**
     * External recipient ID from the CSV upload - 
     * used for tracking and deduplication
     */
    @NotBlank(message = "Recipient ID is required")
    private String recipientId;

    private String email;

    private String phone;
    
    /**
     * Each recipient belongs to a campaign
     */
    @ManyToOne
    @JoinColumn(name = "campaign_id")
    @NotNull(message = "Campaign is required")
    private Campaign campaign;

    public Recipient() {}
    
    
    //Getters and Setters
    
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}

	public String getRecipientId() {
		return recipientId;
	}
	public void setRecipientId(String recipientId) {
		this.recipientId = recipientId;
	}

	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhone() {
		return phone;
	}
	public void setPhone(String phone) {
		this.phone = phone;
	}

	public Campaign getCampaign() {
		return campaign;
	}
	public void setCampaign(Campaign campaign) {
		this.campaign = campaign;
	}


}
