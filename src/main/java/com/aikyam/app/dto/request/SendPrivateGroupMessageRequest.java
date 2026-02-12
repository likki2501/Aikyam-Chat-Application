package com.aikyam.app.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SendPrivateGroupMessageRequest {
	private Long senderId;
	private String roomId;
	private String message;
}
