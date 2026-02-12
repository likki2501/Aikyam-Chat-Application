package com.aikyam.app.entities;

import com.aikyam.app.enums.MemberRole;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "room_participant")
@Data
public class RoomParticipant extends BaseEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne
	@JoinColumn(name = "room_id",nullable = false)
	private ChatRoom room;
	
	@ManyToOne
	@JoinColumn(name = "app_user_id",nullable = false)
	private AppUser user;
	@Column(name = "role")
	@Enumerated(EnumType.STRING)
	private MemberRole role;
}
