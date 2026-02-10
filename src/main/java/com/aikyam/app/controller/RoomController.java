package com.aikyam.app.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
	
}
