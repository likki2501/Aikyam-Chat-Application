	package com.aikyam.app.entities;
	
	import java.util.ArrayList;
	import java.util.List;
	
	import jakarta.persistence.CascadeType;
	import jakarta.persistence.Column;
	import jakarta.persistence.Entity;
	import jakarta.persistence.GeneratedValue;
	import jakarta.persistence.GenerationType;
	import jakarta.persistence.Id;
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
		@Column(name = "is_direct",nullable = false)
		private boolean direct;
		@OneToMany(mappedBy = "room",cascade = CascadeType.ALL)
		private List<RoomParticipant> participants = new ArrayList<>();
	}
