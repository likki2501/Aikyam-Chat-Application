package com.aikyam.app.matrix.request.payloads;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@JsonInclude(value = Include.NON_NULL)
@Data
public class MatrixCreateRoomPayload {
	private String name;
	private String topic;
	@JsonProperty("is_direct")
	private boolean isDirect;
	private String preset;
	private List<String> invite;
	
	private MatrixCreateRoomPayload() {}
	
	public static MatrixCreateRoomPayload directChat(String receiverMatrixId) {
		MatrixCreateRoomPayload request = new MatrixCreateRoomPayload();
		request.isDirect = true;
		request.preset = "trusted_private_chat";
		request.invite = List.of(receiverMatrixId);
		return request;
	}
	
	public static MatrixCreateRoomPayload privateGroup(
			String groupName,
			String topic,
			List<String> userMatrixIds
			) {
		MatrixCreateRoomPayload request = new MatrixCreateRoomPayload();
		request.name = groupName;
		request.topic = topic;
		request.isDirect = false;
		request.preset = "private_chat";
		request.invite = userMatrixIds;
		return request;
	}
}
