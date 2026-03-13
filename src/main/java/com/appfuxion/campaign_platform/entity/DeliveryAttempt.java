package com.appfuxion.campaign_platform.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "delivery_attempts")
public class DeliveryAttempt {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Which attempt number this is (1st, 2nd, 3rd)
     */
    private int attemptNumber;

    /**
     * Whether this individual attempt succeeded or failed
     */
    private boolean success;

    private String errorMessage;

    private long responseTimeMs;

    private LocalDateTime attemptedAt;

    /**
     * Each delivery attempt belongs to a notification job
     */
    @ManyToOne
    @JoinColumn(name = "notification_job_id")
    @NotNull(message = "Notification job is required")
    private NotificationJob notificationJob;

    public DeliveryAttempt() {
        this.attemptedAt = LocalDateTime.now();
    }

    //Getters and Setters
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}

	public int getAttemptNumber() {
		return attemptNumber;
	}
	public void setAttemptNumber(int attemptNumber) {
		this.attemptNumber = attemptNumber;
	}

	public boolean isSuccess() {
		return success;
	}
	public void setSuccess(boolean success) {
		this.success = success;
	}

	public String getErrorMessage() {
		return errorMessage;
	}
	public void setErrorMessage(String errorMessage) {
		this.errorMessage = errorMessage;
	}

	public long getResponseTimeMs() {
		return responseTimeMs;
	}
	public void setResponseTimeMs(long responseTimeMs) {
		this.responseTimeMs = responseTimeMs;
	}

	public LocalDateTime getAttemptedAt() {
		return attemptedAt;
	}
	public void setAttemptedAt(LocalDateTime attemptedAt) {
		this.attemptedAt = attemptedAt;
	}

	public NotificationJob getNotificationJob() {
		return notificationJob;
	}
	public void setNotificationJob(NotificationJob notificationJob) {
		this.notificationJob = notificationJob;
	}
    
    
}
