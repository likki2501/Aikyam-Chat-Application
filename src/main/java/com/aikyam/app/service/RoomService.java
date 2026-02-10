package com.aikyam.app.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.aikyam.app.entities.AppUser;
import com.aikyam.app.entities.ChatRoom;
import com.aikyam.app.entities.DirectRoomMapping;
import com.aikyam.app.matrix.MatrixClient;
import com.aikyam.app.matrix.request.payloads.MatrixCreateRoomPayload;
import com.aikyam.app.repository.ChatRoomRepository;
import com.aikyam.app.repository.DirectRoomMappingRepository;

@Service
public class RoomService {
	private final DirectRoomMappingRepository mappingRepo;
	private final ChatRoomRepository chatRoomRepo;
	private final MatrixClient matrixClient;
	public RoomService(DirectRoomMappingRepository mappingRepo,
						ChatRoomRepository chatRoomRepo,
						MatrixClient matrixClient) {
		this.mappingRepo = mappingRepo;
		this.chatRoomRepo = chatRoomRepo;
		this.matrixClient = matrixClient;
	}
	
	public ChatRoom getOrCreateDirectRoom(AppUser sender,AppUser receiver) {
		AppUser user1 = sender.getId() < receiver.getId() ? sender : receiver;
		AppUser user2 = sender.getId() < receiver.getId() ? receiver : sender;
		Optional<DirectRoomMapping> mappingOpt =
	            mappingRepo.findByUser1AndUser2(user1, user2);
		if (mappingOpt.isPresent()) {
			return mappingOpt.get().getRoom();
	    }
		return chatRoomRepo.findDirectRoom(sender, receiver)
				.orElseGet(() -> {
					String receiverMatrixId = receiver.getMatrixAccount().getMatrixUserId();
					String senderAccessToken = sender.getMatrixAccount().getAccessToken();
					MatrixCreateRoomPayload payload = MatrixCreateRoomPayload.directChat(receiverMatrixId);
					String roomId = matrixClient.createRoom(payload, senderAccessToken);
					ChatRoom newRoom = new ChatRoom();
					newRoom.setMatrixRoomId(roomId);
					newRoom.setDirect(true);
					newRoom = chatRoomRepo.save(newRoom);
					DirectRoomMapping mapping = new DirectRoomMapping();
					mapping.setUser1(user1);
					mapping.setUser2(user2);
					mapping.setRoom(newRoom);
					mappingRepo.save(mapping);
					return newRoom;
					
				});
	}

	public String joinRoom(String userAccessToken, String roomId) {
		return matrixClient.joinRoom(userAccessToken,roomId);
	}

	public String leaveRoom(String userAccessToken, String roomId) {
		return matrixClient.leaveRoom(userAccessToken,roomId);
	}
}
