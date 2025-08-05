package me.iamkhs.springwebsocket.dto;

public record ApproveRequest(
        String meetingId,
        String hostId,
        String joinerUserId,
        boolean approve) {
}
