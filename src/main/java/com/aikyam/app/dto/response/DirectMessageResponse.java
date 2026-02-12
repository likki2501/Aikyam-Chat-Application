	package com.aikyam.app.dto.response;
	
	import lombok.AllArgsConstructor;
	import lombok.Data;
	import lombok.NoArgsConstructor;
	
	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public class DirectMessageResponse {
		private Long messageId;
		private Long senderId;
		private Long receiverId;
		private String message;
		private String timestamp;
		
	}
