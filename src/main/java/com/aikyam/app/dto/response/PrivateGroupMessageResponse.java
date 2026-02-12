package com.aikyam.app.dto.response;

import com.aikyam.app.enums.MessageType;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PrivateGroupMessageResponse {
	private Long id;
	private String roomId;
	private String sender;
	private String content;
	private MessageType messageType;
	private String sentAt;
}
