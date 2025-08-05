package me.iamkhs.springwebsocket.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import me.iamkhs.springwebsocket.dto.JoinRequest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class MeetingService {

    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;
    private final SimpMessagingTemplate messagingTemplate;

    public void saveJoiner(JoinRequest joinRequest) {
        String key = "meeting:joiners:" + joinRequest.meetingId();
        try {
            String json = objectMapper.writeValueAsString(joinRequest);
            redisTemplate.opsForList().rightPush(key, json);
            notifyHostWithPendingList(joinRequest.meetingId());
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize join request", e);
        }
    }

    public List<JoinRequest> getPendingJoiners(String meetingId) {
        String key = "meeting:joiners:" + meetingId;
        List<String> rawList = redisTemplate.opsForList().range(key, 0, -1);
        if (rawList == null) return List.of();
        return rawList.stream()
                .map(s -> {
                    try {
                        return objectMapper.readValue(s, JoinRequest.class);
                    } catch (JsonProcessingException e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .toList();
    }

    public void removeJoiner(String meetingId, String userId) {
        String key = "meeting:joiners:" + meetingId;
        List<String> rawList = redisTemplate.opsForList().range(key, 0, -1);
        if (rawList == null) return;

        for (String item : rawList) {
            try {
                JoinRequest jr = objectMapper.readValue(item, JoinRequest.class);
                if (jr.userId().equals(userId)) {
                    redisTemplate.opsForList().remove(key, 1, item); // remove first matching
                    break;
                }
            } catch (JsonProcessingException ignored) {}
        }
    }

    public void notifyHostWithPendingList(String meetingId) {
        List<JoinRequest> pendingList = getPendingJoiners(meetingId);
        messagingTemplate.convertAndSend(
                "/topic/meetings/" + meetingId + "/pending-list",
                pendingList
        );

        System.err.println("Publishing pending list for meeting: " + meetingId);

    }

}
