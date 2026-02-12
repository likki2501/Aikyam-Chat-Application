package com.aikyam.app.entities;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.Data;

@MappedSuperclass
public class BaseEntity {
	@Column(name = "created_at",nullable =false,updatable = false)
	protected Instant createdAt;
	@Column(name = "updated_at")
	protected Instant updatedAt;
	
	@PrePersist
	protected void onCreate() {
		this.createdAt = Instant.now();
		this.updatedAt = Instant.now();
	}
	@PreUpdate
	protected void onUpdate() {
		this.updatedAt = Instant.now();
	}
}
