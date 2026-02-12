package com.aikyam.app.service;

import org.springframework.stereotype.Service;

import com.aikyam.app.dto.request.LoginRequest;
import com.aikyam.app.dto.request.RegisterRequest;
import com.aikyam.app.dto.response.AuthResponse;
import com.aikyam.app.entities.AppUser;
import com.aikyam.app.entities.MatrixAccount;
import com.aikyam.app.matrix.MatrixClient;
import com.aikyam.app.matrix.request.payloads.MatrixLoginPayload;
import com.aikyam.app.matrix.request.payloads.MatrixRegisterPayload;
import com.aikyam.app.matrix.response.payloads.MatrixLoginResponse;
import com.aikyam.app.matrix.response.payloads.MatrixRegisterResponse;
import com.aikyam.app.repository.AppUserRepository;
import com.aikyam.app.repository.MatrixAccountRepository;

@Service
public class AuthService {
	private final AppUserRepository userRepo;
	private final MatrixAccountRepository matrixRepo;
	private final MatrixClient matrixClient;
	
	public AuthService(AppUserRepository userRepo,MatrixClient matrixClient,MatrixAccountRepository matrixRepo) {
		this.userRepo = userRepo;
		this.matrixRepo =matrixRepo;
		this.matrixClient = matrixClient;
	}
	public AuthResponse register(RegisterRequest request) {
		String username = request.getEmail().split("@")[0];
		MatrixRegisterPayload payload = new MatrixRegisterPayload(username, request.getPassword());
		MatrixRegisterResponse matrixResponse = matrixClient.register(payload);
		
		AppUser user = new AppUser();
		user.setEmail(request.getEmail());
		user.setPasswordHash(request.getPassword());
		user.setName(request.getName());
		
		MatrixAccount account = new MatrixAccount();
		account.setMatrixUserId(matrixResponse.getUser_id());
		account.setAccessToken(matrixResponse.getAccess_token());
		account.setUser(user);
		
		user.setMatrixAccount(account);
		userRepo.save(user);
		
		return new AuthResponse(
				user.getId(),
				user.getEmail(),
				matrixResponse.getUser_id(),
				matrixResponse.getAccess_token());
	}
	public AuthResponse login(LoginRequest request) {
		AppUser user = userRepo.findByEmail(request.getEmail()).orElseThrow(() ->  new RuntimeException("User does not exists"));
		String username = user.getMatrixAccount()
								.getMatrixUserId()
								.split(":")[0]
								.substring(1);
		MatrixLoginPayload loginPayload = new MatrixLoginPayload(username, request.getPassword());
		MatrixLoginResponse matrixResponse = matrixClient.login(loginPayload);
		user.getMatrixAccount().setAccessToken(matrixResponse.getAccess_token());
		userRepo.save(user);
		return new AuthResponse(user.getId(),
								user.getEmail(),
								matrixResponse.getUser_id(),
								matrixResponse.getAccess_token());
	}
	public AuthResponse getToken(LoginRequest request) {
		AppUser user = userRepo.findByEmail(request.getEmail()).orElseThrow(() ->  new RuntimeException("User does not exists"));
		return new AuthResponse(user.getId(),
								user.getEmail(),
								user.getMatrixAccount().getMatrixUserId(),
								user.getMatrixAccount().getAccessToken());
	}
	public AppUser getUserFromToken(String token) {
		MatrixAccount account = matrixRepo.findByAccessToken(token);
		AppUser user = account.getUser();
		return user;
	}
	
}
