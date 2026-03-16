package com.appfuxion.campaign_platform.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.appfuxion.campaign_platform.entity.Campaign;
import com.appfuxion.campaign_platform.entity.CampaignStatus;

public interface CampaignRepository extends JpaRepository<Campaign, Long>{
	List<Campaign> findByTenantId(Long tenantId);
	List<Campaign> findByStatus(CampaignStatus status);
}
