package com.appfuxion.campaign_platform.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.appfuxion.campaign_platform.entity.DeliveryAttempt;

public interface DeliveryAttemptRepository extends JpaRepository<DeliveryAttempt, Long>{
	List<DeliveryAttempt> findByNotificationJobId(Long notificationJobId);
}
