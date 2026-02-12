package com.aikyam.app.dto.request;

import java.util.List;

import lombok.Data;
@Data
public class CreatePrivateGroupRequest {
	private String groupName;
	private String topic;
	private List<Long> memberIds;
	private Integer maxMembers;
	
}
