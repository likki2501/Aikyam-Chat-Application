package com.aikyam.app.entities;


import com.aikyam.app.enums.MessageType;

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
@Table(name = "chat_message")
@Data
public class ChatMessage extends BaseEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(name = "matrix_event_id")
	private String matrixEventId;
	
	@ManyToOne
	@JoinColumn(name = "room_id",nullable = false)
	private ChatRoom room;
	
	@ManyToOne
	@JoinColumn(name = "sender_id",nullable = false)
	private AppUser user;
	@Column(columnDefinition = "TEXT")
	private String content;
	@Column(name = "message_type")
	@Enumerated(EnumType.STRING)
	private MessageType messageType;
	
	public String getCreatedAt() {
		return super.createdAt.toString();
	}
}
