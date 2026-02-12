package com.aikyam.app.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aikyam.app.dto.request.LoginRequest;
import com.aikyam.app.dto.request.RegisterRequest;
import com.aikyam.app.dto.response.AuthResponse;
import com.aikyam.app.service.AuthService;
@RestController
@CrossOrigin(originPatterns = "*")
@RequestMapping("/auth")
public class AuthController {
	private final AuthService authService;
	public AuthController(AuthService authService) {
		this.authService = authService;
	}
	
	@PostMapping("/register")
	public AuthResponse regusterUser(@RequestBody RegisterRequest request) {
		return authService.register(request);
	}
	
	@PostMapping("/login")
	public AuthResponse loginUser(@RequestBody LoginRequest request) {
		System.out.println(request.getEmail());
		System.out.println(request.getPassword());
		return authService.login(request);
	}
	@PostMapping("/get/token")
	public AuthResponse getToken(@RequestBody LoginRequest request) {
		return authService.getToken(request);
	}
}
