package com.aikyam.app.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.aikyam.app.dto.request.SendDirectMessageRequest;
import com.aikyam.app.dto.request.SendPrivateGroupMessageRequest;
import com.aikyam.app.dto.response.DirectMessageResponse;
import com.aikyam.app.dto.response.PrivateGroupMessageResponse;
import com.aikyam.app.entities.AppUser;
import com.aikyam.app.entities.ChatMessage;
import com.aikyam.app.entities.ChatRoom;
import com.aikyam.app.entities.MatrixAccount;
import com.aikyam.app.enums.MessageType;
import com.aikyam.app.matrix.MatrixClient;
import com.aikyam.app.matrix.MatrixEndpoints;
import com.aikyam.app.matrix.request.payloads.MatrixSendMessagePayload;
import com.aikyam.app.matrix.response.payloads.MatrixSendMessageResponse;
import com.aikyam.app.repository.AppUserRepository;
import com.aikyam.app.repository.ChatMessageRepository;
import com.aikyam.app.repository.ChatRoomRepository;
import com.aikyam.app.repository.MatrixAccountRepository;

@Service
public class ChatService {
	private final AppUserRepository userRepo;
	private final MatrixClient matrixClient;
	private final ChatMessageRepository messageRepo;
	private final RoomService roomService;
	private final ChatRoomRepository chatRoomRepo;
	private final MatrixAccountRepository matrixAccountRepo;
	
	private final Map<String,String> syncTokens = new ConcurrentHashMap<>();
	public ChatService(AppUserRepository userRepo,
			MatrixClient matrixClient,
			ChatRoomRepository chatRoomRepo,
			ChatMessageRepository messageRepo,
			MatrixAccountRepository matrixAccountRepo,
			RoomService roomService) {
		this.userRepo = userRepo;
		this.matrixClient = matrixClient;
		this.messageRepo = messageRepo;
		this.roomService = roomService;
		this.matrixAccountRepo = matrixAccountRepo;
		this.chatRoomRepo = chatRoomRepo;
	}
	public DirectMessageResponse sendDirectMessage(SendDirectMessageRequest request) {
		AppUser sender = userRepo.findById(request.getSenderId()).orElseThrow();
		AppUser receiver = userRepo.findById(request.getReceiverId()).orElseThrow();
		ChatRoom room = roomService.getOrCreateDirectRoom(sender, receiver);
		MatrixSendMessagePayload payload = new MatrixSendMessagePayload(request.getMessage());
		MatrixSendMessageResponse response = matrixClient.sendMessage(sender.getMatrixAccount().getAccessToken(),room.getMatrixRoomId(),payload);
		String eventId = response.getEventId();
		ChatMessage chat = new ChatMessage();
		chat.setMatrixEventId(eventId);
		chat.setMessageType(MessageType.TEXT);
		chat.setContent(request.getMessage());
		chat.setRoom(room);
		chat.setUser(sender);
		ChatMessage resp = messageRepo.save(chat);
		return new DirectMessageResponse(
                resp.getId(),
                sender.getId(),
                receiver.getId(),
                request.getMessage(),
                Instant.now().toString()
        );
	}
	public PrivateGroupMessageResponse sendPrivategroupMessage(SendPrivateGroupMessageRequest request) {
		AppUser sender = userRepo.findById(request.getSenderId()).orElseThrow(() -> new RuntimeException("Sender Not found"));
		String roomId = request.getRoomId();
		String senderAccessToken = sender.getMatrixAccount().getAccessToken();
		MatrixSendMessagePayload payload = new MatrixSendMessagePayload(request.getMessage());
		MatrixSendMessageResponse response = matrixClient.sendMessage(senderAccessToken, roomId, payload);
		String eventId = response.getEventId();
		ChatRoom room = chatRoomRepo.findByMatrixRoomId(roomId).orElseThrow(()->new RuntimeException("Room Not Found"));
		ChatMessage chat = new ChatMessage();
		chat.setMatrixEventId(eventId);
		chat.setMessageType(MessageType.TEXT);
		chat.setContent(request.getMessage());
		chat.setUser(sender);
		chat.setRoom(room);
		ChatMessage savedMessage =messageRepo.save(chat);
		return new PrivateGroupMessageResponse(
				savedMessage.getId(),
				savedMessage.getRoom().getMatrixRoomId(),
				savedMessage.getUser().getName(),
				savedMessage.getContent(),
				savedMessage.getMessageType(),
				Instant.now().toString()
				);
	}
	public List<PrivateGroupMessageResponse> getPrivateGroupMessages(String roomId) {

	    List<ChatMessage> messages =
	            messageRepo.findByRoom_MatrixRoomIdOrderByCreatedAtAsc(roomId);

	    return messages.stream().map(msg ->
	            new PrivateGroupMessageResponse(
	                    msg.getId(),
	                    msg.getRoom().getMatrixRoomId(),
	                    msg.getUser().getName(),   // sender name
	                    msg.getContent(),
	                    msg.getMessageType(),
	                    msg.getCreatedAt()
	            )
	    ).toList();
	}
	@SuppressWarnings(value = { "unchecked" })
	public List<Map<String, Object>> syncMessages(String matrixUserId) {
		MatrixAccount matrixUser = matrixAccountRepo.findByMatrixUserId(matrixUserId);
		String accessToken = matrixUser.getAccessToken();
		String since = syncTokens.get(matrixUserId);
		String url = MatrixEndpoints.SYNC+"?timeout=30000&full_state=true";
		if(since != null) {
			url += "&since="+since;
		}
		Map<String,Object> response = matrixClient.syncMessages(accessToken, url);
		System.out.println("SYNC RESPONSE: " + response);
		if(response == null) {
			return List.of();
		}
		String nextBatch = (String) response.get("next_batch");
		if(nextBatch != null) {
			syncTokens.put(matrixUserId, nextBatch);
		}
		List<Map<String,Object>> messages = new ArrayList<>();
		Map<String, Object> rooms = (Map<String, Object>) response.get("rooms");
		if(rooms == null) return messages;
		Map<String, Object> join = (Map<String, Object>) rooms.get("join");
		if(join == null) return messages;
		for(Map.Entry<String, Object> roomEntry : join.entrySet()) {
			String roomId = roomEntry.getKey();
			Map<String, Object> room = (Map<String, Object>) roomEntry.getValue();
			Map<String, Object> timeline = (Map<String, Object>) room.get("timeline");
			if(timeline == null) continue;
			List<Map<String, Object>> events =(List<Map<String, Object>>) timeline.get("events");
			if(events == null) continue;
			for(Map<String,Object> event : events) {
				if("m.room.message".equals(event.get("type"))) {
					Map<String, Object> content = (Map<String, Object>) event.get("content");
					if(content == null) continue;
					Map<String,Object> msg = new HashMap<>();
					msg.put("event_id", event.get("event_id"));
					msg.put("sender", event.get("sender"));
					msg.put("body", content.get("body"));
					msg.put("room_id", roomId);
					messages.add(msg);
				}
			}
		}
		return messages;
	}

	
	
}
