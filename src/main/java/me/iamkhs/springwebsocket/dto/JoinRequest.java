package me.iamkhs.springwebsocket.dto;

public record JoinRequest(
        String meetingId,
        String message,
        String userId) {
}
