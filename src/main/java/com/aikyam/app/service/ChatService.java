package com.aikyam.app.service;

import java.time.Instant;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.aikyam.app.dto.request.SendMessageRequest;
import com.aikyam.app.dto.response.MessageResponse;
import com.aikyam.app.entities.AppUser;
import com.aikyam.app.entities.ChatMessage;
import com.aikyam.app.entities.ChatRoom;
import com.aikyam.app.entities.DirectRoomMapping;
import com.aikyam.app.enums.MessageType;
import com.aikyam.app.matrix.MatrixClient;
import com.aikyam.app.matrix.request.payloads.MatrixCreateRoomPayload;
import com.aikyam.app.matrix.request.payloads.MatrixSendMessagePayload;
import com.aikyam.app.repository.AppUserRepository;
import com.aikyam.app.repository.ChatMessageRepository;
import com.aikyam.app.repository.ChatRoomRepository;
import com.aikyam.app.repository.DirectRoomMappingRepository;

@Service
public class ChatService {
	private final AppUserRepository userRepo;
	private final MatrixClient matrixClient;
	private final ChatMessageRepository messageRepo;
	private final RoomService roomService;
	public ChatService(AppUserRepository userRepo,
			MatrixClient matrixClient,
			ChatRoomRepository chatRoomRepo,
			DirectRoomMappingRepository mappingRepo,
			ChatMessageRepository messageRepo,
			RoomService roomService) {
		this.userRepo = userRepo;
		this.matrixClient = matrixClient;
		this.messageRepo = messageRepo;
		this.roomService = roomService;
	}
	public MessageResponse sendMessage(SendMessageRequest request) {
		AppUser sender = userRepo.findById(request.getSenderId()).orElseThrow();
		AppUser receiver = userRepo.findById(request.getReceiverId()).orElseThrow();
		ChatRoom room = roomService.getOrCreateDirectRoom(sender, receiver);
		MatrixSendMessagePayload payload = new MatrixSendMessagePayload(request.getMessage());
		String eventId = matrixClient.sendMessage(sender.getMatrixAccount().getAccessToken(),room.getMatrixRoomId(),payload);
		ChatMessage chat = new ChatMessage();
		chat.setMatrixEventId(eventId);
		chat.setMessageType(MessageType.TEXT);
		chat.setContent(request.getMessage());
		chat.setRoom(room);
		chat.setUser(sender);
		ChatMessage resp = messageRepo.save(chat);
		return new MessageResponse(
                resp.getId(),
                sender.getId(),
                receiver.getId(),
                request.getMessage(),
                Instant.now().toString()
        );
	}
	
	
}
