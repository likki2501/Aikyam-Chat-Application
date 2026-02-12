package com.aikyam.app.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SendDirectMessageRequest {
	private Long senderId;
	private Long receiverId;
	private String message;
}
