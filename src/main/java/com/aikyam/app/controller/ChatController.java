package com.aikyam.app.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aikyam.app.dto.request.SendDirectMessageRequest;
import com.aikyam.app.dto.request.SendPrivateGroupMessageRequest;
import com.aikyam.app.dto.response.DirectMessageResponse;
import com.aikyam.app.dto.response.PrivateGroupMessageResponse;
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
	public DirectMessageResponse sendMessage(@RequestBody SendDirectMessageRequest request) {
		return chatService.sendDirectMessage(request);
	}
	@PostMapping("/send/private-message")
	public PrivateGroupMessageResponse sendPrivateGroupMessage(@RequestBody SendPrivateGroupMessageRequest request) {
		return chatService.sendPrivategroupMessage(request);
	}
	@GetMapping("/getMessages")
	public List<PrivateGroupMessageResponse> getMessages(
	        @RequestParam String roomId) {
	    return chatService.getPrivateGroupMessages(roomId);
	}
	@GetMapping("/sync")
	public List<Map<String, Object>> sync(@RequestParam String matrixUserId) {
	    return chatService.syncMessages(matrixUserId);
	} 

}
