package com.aikyam.app.matrix;

import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.aikyam.app.matrix.request.payloads.MatrixCreateRoomPayload;
import com.aikyam.app.matrix.request.payloads.MatrixLoginPayload;
import com.aikyam.app.matrix.request.payloads.MatrixRegisterPayload;
import com.aikyam.app.matrix.request.payloads.MatrixSendMessagePayload;
import com.aikyam.app.matrix.response.payloads.MatrixLoginResponse;
import com.aikyam.app.matrix.response.payloads.MatrixRegisterResponse;
import com.aikyam.app.matrix.response.payloads.MatrixRoomCreationResponse;
import com.aikyam.app.matrix.response.payloads.MatrixSendMessageResponse;

@Component
public class MatrixClient {
	private final WebClient webClient;
	public MatrixClient(WebClient webClient) {
		this.webClient = webClient;
	}
	
	public MatrixRegisterResponse register(MatrixRegisterPayload registerPayload) {
		return webClient.post()
				.uri(MatrixEndpoints.REGISTER)
				.bodyValue(registerPayload)
				.retrieve()
				.onStatus(
			            status -> status.isError(),
			            response -> response.bodyToMono(String.class)
			                .map(error -> new RuntimeException("Matrix error: " + error))
			        )
				.bodyToMono(MatrixRegisterResponse.class).block();
	}
	
	public MatrixLoginResponse login(MatrixLoginPayload loginPayload) {
		return webClient.post()
				.uri(MatrixEndpoints.LOGIN)
				.bodyValue(loginPayload)
				.retrieve()
				.bodyToMono(MatrixLoginResponse.class)
				.block();
	}
	public String createRoom(MatrixCreateRoomPayload createRoomPayload,String accessToken) {
		System.out.println(createRoomPayload.toString());
		System.out.println("Reached to Matrix Client createPrivateRoom");
		MatrixRoomCreationResponse response = webClient.post()
				.uri(MatrixEndpoints.CREATE_ROOM)
				.headers(headers -> headers.setBearerAuth(accessToken))
				.bodyValue(createRoomPayload)
				.retrieve()
				.bodyToMono(MatrixRoomCreationResponse.class)
				.block();
		if (response == null || response.getRoom_id() == null) {
	        throw new RuntimeException("Room creation failed: empty response");
	    }
		return response.getRoom_id();
	}
	
	@SuppressWarnings("unchecked")
	public MatrixSendMessageResponse sendMessage(String accessToken,
							String roomId,
							MatrixSendMessagePayload payload) {
		String txnId = UUID.randomUUID().toString();
		String url = String.format(MatrixEndpoints.SEND_MESSAGE, roomId,txnId);
		 Map<String,Object> response= webClient.put()
									.uri(url)
									.headers(headers -> headers.setBearerAuth(accessToken))
									.bodyValue(payload)
									.retrieve()
									.bodyToMono(Map.class)
									.block();
		 if(response == null || !response.containsKey("event_id")) {
			 throw new RuntimeException("\"Failed to send message: invalid Matrix response\"");
		 }
		 MatrixSendMessageResponse matrixResponse =new MatrixSendMessageResponse();
		 matrixResponse.setEventId(response.get("event_id").toString());
		 return matrixResponse;
	}

	public String leaveRoom(String userAccessToken, String roomId) {
		@SuppressWarnings("unchecked")
		Map<String,Object> response = webClient.post()
									.uri(MatrixEndpoints.JOIN_ROOM)
									.headers(headers -> headers.setBearerAuth(userAccessToken))
									.retrieve()
									.bodyToMono(Map.class)
									.block();
		return response.get("room_id").toString();
	}

	public String joinRoom(String userAccessToken, String roomId) {
		String url = String.format(MatrixEndpoints.JOIN_ROOM, roomId);
		@SuppressWarnings("unchecked")
		Map<String,Object> response = webClient.post()
									.uri(url)
									.headers(headers -> headers.setBearerAuth(userAccessToken))
									.retrieve()
									.bodyToMono(Map.class)
									.block();
		return response.get("room_id").toString();
	}
	
	@SuppressWarnings("unchecked")
    public Map<String, Object> syncMessages(String accessToken,String url) {
		Map<String,Object> response = webClient.get()
									.uri(url)
									.headers(headers -> headers.setBearerAuth(accessToken))
									.retrieve()
									.bodyToMono(Map.class)
									.block();
		return response;
	}

       
}
