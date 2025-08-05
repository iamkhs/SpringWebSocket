package me.iamkhs.springwebsocket.controller;

import lombok.RequiredArgsConstructor;
import me.iamkhs.springwebsocket.dto.ApproveRequest;
import me.iamkhs.springwebsocket.dto.JoinRequest;
import me.iamkhs.springwebsocket.dto.JoinerResponse;
import me.iamkhs.springwebsocket.service.MeetingService;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin("*")
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class MeetingController {

    private final SimpMessagingTemplate messagingTemplate;
    private final MeetingService meetingService;

    @PostMapping("/notify-host")
    public void sendToHost(@RequestBody JoinRequest request) {
        System.err.println(request);
        this.messagingTemplate.convertAndSend(
                "/topic/meetings/" + request.meetingId() + "/join-requests",
                "{\"userId\":\"" + request.userId() + "\", \"message\":\"" + request.message() + "\"}"
        );

        this.meetingService.saveJoiner(request);
    }

    @PostMapping
    public void sendToJoiner(@RequestBody JoinerResponse response) {
        this.messagingTemplate
                .convertAndSend("/topic/meetings/"+
                        response.meetingId() + "/joiner/" +
                        response.userId(),
                        response.message());
    }

    @PostMapping("/host-approve")
    public ResponseEntity<String> approveJoiner(@RequestBody ApproveRequest request) {
        // ✅ Validate that host is connected to the meeting (store this in-memory or DB)
        // ✅ Validate that joinerUserId sent a request to this meeting

        System.out.println("here i am: " + request);

        String status = request.approve() ? "APPROVED" : "REJECTED";

        messagingTemplate.convertAndSend(
                "/queue/meetings/" + request.meetingId() + "/joiner/" + request.joinerUserId(),
                "{\"status\":\"" + status + "\"}"
        );

        return ResponseEntity.ok("Joiner notified: " + status);
    }


}
