package com.aikyam.app.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aikyam.app.dto.request.SendMessageRequest;
import com.aikyam.app.dto.response.MessageResponse;
import com.aikyam.app.service.ChatService;

@RestController
@RequestMapping("/chat")
@CrossOrigin("*")
public class ChatController {
	private final ChatService chatService;
	public ChatController(ChatService chatService) {
		this.chatService = chatService;
	}
	
	@PostMapping("/send/DM")
	public MessageResponse sendMessage(@RequestBody SendMessageRequest request) {
		return chatService.sendMessage(request);
	}
}
