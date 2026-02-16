package com.aikyam.app.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.aikyam.app.dto.request.CreatePrivateGroupRequest;
import com.aikyam.app.dto.response.DirectRoomDetailsResponse;
import com.aikyam.app.dto.response.PrivateGroupDetailsResponse;
import com.aikyam.app.entities.AppUser;
import com.aikyam.app.entities.ChatRoom;
import com.aikyam.app.entities.DirectRoomMapping;
import com.aikyam.app.entities.MatrixAccount;
import com.aikyam.app.entities.RoomParticipant;
import com.aikyam.app.enums.MemberRole;
import com.aikyam.app.enums.RoomType;
import com.aikyam.app.matrix.MatrixClient;
import com.aikyam.app.matrix.request.payloads.MatrixCreateRoomPayload;
import com.aikyam.app.repository.AppUserRepository;
import com.aikyam.app.repository.ChatRoomRepository;
import com.aikyam.app.repository.DirectRoomMappingRepository;

import jakarta.transaction.Transactional;

@Service
public class RoomService {
	private final DirectRoomMappingRepository mappingRepo;
	private final ChatRoomRepository chatRoomRepo;
	private final AppUserRepository userRepo;
	private final AuthService authService;
	private final MatrixClient matrixClient;
	public RoomService(DirectRoomMappingRepository mappingRepo,
						ChatRoomRepository chatRoomRepo,
						AppUserRepository userRepo,
						AuthService authService,
						MatrixClient matrixClient) {
		this.mappingRepo = mappingRepo;
		this.chatRoomRepo = chatRoomRepo;
		this.userRepo = userRepo;
		this.authService = authService;
		this.matrixClient = matrixClient;
	}
	@Transactional
	public ChatRoom getOrCreateDirectRoom(AppUser sender,AppUser receiver) {
		AppUser user1 = sender.getId() < receiver.getId() ? sender : receiver;
		AppUser user2 = sender.getId() < receiver.getId() ? receiver : sender;
		Optional<DirectRoomMapping> mappingOpt =
		            mappingRepo.findByUser1AndUser2(user1, user2);
		if (mappingOpt.isPresent()) {
				return mappingOpt.get().getRoom();
		}
		List<Long> memberIds = new ArrayList<>(List.of(user1.getId(),user2.getId()));
		Collections.sort(memberIds);
		String groupHash = memberIds.stream()
							.map(String::valueOf)
							.collect(Collectors.joining("_"));
		
		String receiverMatrixId = receiver.getMatrixAccount().getMatrixUserId();
		String senderAccessToken = sender.getMatrixAccount().getAccessToken();
		MatrixCreateRoomPayload payload = MatrixCreateRoomPayload.directChat(receiverMatrixId);
		String roomId = matrixClient.createRoom(payload, senderAccessToken);
		List<AppUser> members = userRepo.findAllById(memberIds);
		ChatRoom newRoom = new ChatRoom();
		newRoom.setMatrixRoomId(roomId);
		newRoom.setMaxMembers(2);
		newRoom.setCreatedBy(sender);
		newRoom.setName(receiver.getName());
		newRoom.setGroupHash(groupHash);
		newRoom.setRoomType(RoomType.DIRECT);
		List<RoomParticipant> participants = new ArrayList<>();
		
		for(AppUser user : members) {
			RoomParticipant participant = new RoomParticipant();
			participant.setUser(user);
			participant.setRoom(newRoom);
			if(user.getId().equals(sender.getId())) {
				participant.setRole(MemberRole.ADMIN);
			}else {
				participant.setRole(MemberRole.MEMBER);
			}
			participants.add(participant);
		}
		newRoom.setParticipants(participants);
		newRoom = chatRoomRepo.save(newRoom);
		DirectRoomMapping mapping = new DirectRoomMapping();
		mapping.setUser1(user1);
		mapping.setUser2(user2);
		mapping.setRoom(newRoom);
		mappingRepo.save(mapping);
		return newRoom;
	}		

	public String joinRoom(String userAccessToken, String roomId) {
		return matrixClient.joinRoom(userAccessToken,roomId);
	}

	public String leaveRoom(String userAccessToken, String roomId) {
		return matrixClient.leaveRoom(userAccessToken,roomId);
	}

	public ResponseEntity<String> createPrivateRoom(Long creatorId,CreatePrivateGroupRequest request) {
		List<Long> memberIds = request.getMemberIds();
		List<Long> hashMemberIds = new ArrayList<>(memberIds);
		hashMemberIds.add(creatorId);
		Collections.sort(hashMemberIds);
		
		String groupHash = hashMemberIds.stream()
								.map(String::valueOf)
								.collect(Collectors.joining("_"));
		Optional<ChatRoom> existingRoom = chatRoomRepo.findByGroupHash(groupHash);
		if(existingRoom.isPresent()) {
			return ResponseEntity.status(HttpStatus.OK)
									.body("Room already existed with the members and the room ID is :"+existingRoom.get().getMatrixRoomId());
		}
		AppUser creator = userRepo.findById(creatorId).orElseThrow(() -> new RuntimeException("Creator Not Found"));
		
		String accessToken = creator.getMatrixAccount().getAccessToken();
		List<AppUser> members = userRepo.findAllById(memberIds);
		if(members.size() != memberIds.size()) {
			throw new RuntimeException("Some Users Not Found");
		}
		List<String> inviteesMatrixIds = members.stream()
									.map(AppUser::getMatrixAccount)
									.filter(Objects::nonNull)
									.map(MatrixAccount::getMatrixUserId)
									.toList();
		MatrixCreateRoomPayload payload = MatrixCreateRoomPayload.privateGroup(request.getGroupName(), request.getTopic(), inviteesMatrixIds);
		String matrixRoomId = matrixClient.createRoom(payload, accessToken);
		ChatRoom newRoom = new ChatRoom();
		newRoom.setName(request.getGroupName());
		newRoom.setMatrixRoomId(matrixRoomId);
		newRoom.setGroupHash(groupHash);
		newRoom.setCreatedBy(creator);
		newRoom.setRoomType(RoomType.PRIVATE_GROUP);
		newRoom.setMaxMembers(request.getMaxMembers());
		System.out.println(groupHash);
		List<RoomParticipant> participants = new ArrayList<>();
		// Add creator as ADMIN participant
		RoomParticipant creatorParticipant = new RoomParticipant();
		creatorParticipant.setUser(creator);
		creatorParticipant.setRoom(newRoom);
		creatorParticipant.setRole(MemberRole.ADMIN);
		participants.add(creatorParticipant);
		for(AppUser user : members) {
			RoomParticipant participant = new RoomParticipant();
			participant.setUser(user);
			participant.setRoom(newRoom);
			if(user.getId().equals(creator.getId())) {
				participant.setRole(MemberRole.ADMIN);
			}else {
				participant.setRole(MemberRole.MEMBER);
			}
			participants.add(participant);
		}
		newRoom.setParticipants(participants);
		chatRoomRepo.save(newRoom);
		
		return ResponseEntity.status(HttpStatus.OK)
					.body("New Room Created and the ID is : "+matrixRoomId);
	}

	public List<PrivateGroupDetailsResponse> getPrivateGroups(String authHeader) {

    String token = authHeader.replace("Bearer ", "");
    AppUser user = authService.getUserFromToken(token);
    List<ChatRoom> rooms = chatRoomRepo
            .findAllPrivateGroupByUserId(user.getId());

    return rooms.stream().map(room -> {

        PrivateGroupDetailsResponse response =
                new PrivateGroupDetailsResponse();

        response.setRoomId(room.getMatrixRoomId());
        response.setGroupName(room.getName());
        response.setCreatedBy(room.getCreatedBy().getName());

        List<String> participantNames = room.getParticipants()
                .stream()
                .map(p -> p.getUser().getName())
                .toList();

        response.setParticipants(participantNames);

        return response;

    }).toList();
}

	public List<DirectRoomDetailsResponse> getAllDirectRooms(String authHeader) {
		String accessToken = authHeader.replaceAll("Bearer ", "");
		AppUser user = authService.getUserFromToken(accessToken);
		List<ChatRoom> rooms = chatRoomRepo
	            .findAllDirectRoomsByUserId(user.getId());
		System.out.println("Rooms count: " + rooms.size());
		for(ChatRoom room : rooms) {
			System.out.println(room);
		}
		System.out.println("Request reached to getAllDirectRooms");
		return null;
	}
}
