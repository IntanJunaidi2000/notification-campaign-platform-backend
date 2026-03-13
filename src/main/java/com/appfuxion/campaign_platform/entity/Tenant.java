package com.appfuxion.campaign_platform.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "tenants")
public class Tenant {

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tenant name is required")
    private String name;

    @NotBlank(message = "API key is required")
    @Column(unique = true)
    private String apiKey;
    
    /**
     * Tenant account status - supports future states like 
     * suspension or pending approval, not just active/inactive
     */
    @Enumerated(EnumType.STRING)
    private TenantStatus status = TenantStatus.ACTIVE;

    public Tenant() {}

    // Getters and Setters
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

	public String getApiKey() {
		return apiKey;
	}
	public void setApiKey(String apiKey) {
		this.apiKey = apiKey;
	}

	public TenantStatus getStatus() {
		return status;
	}
	public void setStatus(TenantStatus status) {
		this.status = status;
	}
    
	
}
