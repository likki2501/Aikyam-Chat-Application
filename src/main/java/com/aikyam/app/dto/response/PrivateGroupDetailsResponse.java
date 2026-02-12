package com.aikyam.app.dto.response;

import java.util.List;

import lombok.Data;

@Data
public class PrivateGroupDetailsResponse {
    private String roomId;
    private String groupName;
    private String createdBy;
    private List<String> participants;
}
