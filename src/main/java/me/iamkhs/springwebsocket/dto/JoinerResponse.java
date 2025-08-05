package me.iamkhs.springwebsocket.dto;

public record JoinerResponse(
        String meetingId,
        String userId,
        String message) {
}
