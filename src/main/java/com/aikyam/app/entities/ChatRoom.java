	package com.aikyam.app.entities;
	
	import java.util.ArrayList;
	import java.util.List;

import com.aikyam.app.enums.RoomType;

import jakarta.persistence.CascadeType;
	import jakarta.persistence.Column;
	import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumeratedValue;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
	import jakarta.persistence.GenerationType;
	import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
	import jakarta.persistence.Table;
	import lombok.Data;
	
	@Entity
	@Table(name = "chat_room")
	@Data
	public class ChatRoom extends BaseEntity {
		@Id
		@GeneratedValue(strategy = GenerationType.IDENTITY)
		private Long id;
		@Column(name = "matrix_room_id",nullable = false,unique = true)
		private String matrixRoomId;
		@Column(name = "name")
		private String name;
		@Enumerated(EnumType.STRING)
		@Column(name = "room_type",length = 20)
		private RoomType roomType;
		@Column(name = "max_members")
		private Integer maxMembers;
		@ManyToOne(fetch = FetchType.LAZY)
		@JoinColumn(name = "created_by")
		private AppUser createdBy;
		@OneToMany(mappedBy = "room",cascade = CascadeType.ALL,orphanRemoval = true)
		private List<RoomParticipant> participants = new ArrayList<>();
		@Column(name = "group_hash",unique = true,length = 255)
		private String groupHash;
	}
