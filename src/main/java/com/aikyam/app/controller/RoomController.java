package com.aikyam.app.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aikyam.app.dto.request.CreatePrivateGroupRequest;
import com.aikyam.app.dto.response.DirectRoomDetailsResponse;
import com.aikyam.app.dto.response.PrivateGroupDetailsResponse;
import com.aikyam.app.service.RoomService;

@RestController
@RequestMapping("/rooms")
@CrossOrigin(originPatterns = "*")
public class RoomController {
	
	private final RoomService roomService;
	public RoomController(RoomService roomService) {
		this.roomService = roomService;
	}
	
	@PostMapping("/{roomId}/join")
	public ResponseEntity<String> joinRoom(@PathVariable String roomId, @RequestParam String userAccessToken) {
		try {
			String joinedRoomId = roomService.joinRoom(userAccessToken,roomId);
			System.out.println("Successfully joined");
			return ResponseEntity
					.status(HttpStatus.OK)
					.body("Successfully joined room: " + joinedRoomId);
		}catch (Exception e) {
			return ResponseEntity
						.status(HttpStatus.FORBIDDEN)
						.body("Failed to join room: "+e.getMessage());
		}
	}
	
	@PostMapping("/{roomId}/leave")
	public ResponseEntity<String> leaveRoom(@PathVariable String roomId,@RequestParam String userAccessToken) {
		try {
			String leftRoomId = roomService.leaveRoom(userAccessToken,roomId);
			System.out.println("Successfully left");
			return ResponseEntity
						.status(HttpStatus.OK)
						.body("Successfully left room: "+leftRoomId);
		} catch (Exception e) {
			return ResponseEntity
					.status(HttpStatus.FORBIDDEN)
					.body("Failed to leave room: "+e.getMessage());
		} 
	}
	
	@PostMapping("/create/private-group")
	public ResponseEntity<String> createPrivateRoom(@RequestHeader("X-USER-ID") Long creatorId,
													@RequestBody CreatePrivateGroupRequest request){
		return roomService.createPrivateRoom(creatorId,request);
	}
	@GetMapping("/private-group")
	public List<PrivateGroupDetailsResponse> getPrivateGroups(
	        @RequestHeader("Authorization") String authHeader) {
	    return roomService.getPrivateGroups(authHeader);
	}
	
	@GetMapping("/get/direct-rooms")
	public List<DirectRoomDetailsResponse> getAllDirectRooms(@RequestHeader String authHeader){
		return roomService.getAllDirectRooms(authHeader);
	}

	
}
