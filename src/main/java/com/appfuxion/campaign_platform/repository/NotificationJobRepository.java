package com.appfuxion.campaign_platform.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.appfuxion.campaign_platform.entity.NotificationJob;
import com.appfuxion.campaign_platform.entity.NotificationStatus;

public interface NotificationJobRepository extends JpaRepository<NotificationJob, Long>{
	List<NotificationJob> findByCampaignId(Long campaignId);
    List<NotificationJob> findByCampaignIdAndStatus(Long campaignId, NotificationStatus status);
}
