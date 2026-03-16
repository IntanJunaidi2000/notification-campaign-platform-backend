package com.appfuxion.campaign_platform.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.appfuxion.campaign_platform.entity.Recipient;

public interface RecipientRepository extends JpaRepository<Recipient, Long>{
	List<Recipient> findByCampaignId(Long campaignId);
}
