package co.edu.escuelaing.messages.controller;

import co.edu.escuelaing.messages.model.Message;
import co.edu.escuelaing.messages.service.MessageService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
@CrossOrigin("*")
public class MessageController {

    private final MessageService service;

    public MessageController(MessageService service) {
        this.service = service;
    }

    @PostMapping
    public void receiveMessage(@RequestBody Map<String, String> body, HttpServletRequest request,
                               @AuthenticationPrincipal Jwt jwt) {
        String message = body.get("message");
        String clientIp = request.getRemoteAddr();
        long timestamp = System.currentTimeMillis();

        String subject = jwt.getSubject(); // sub claim
        service.addMessage(new Message(message, clientIp, timestamp));
    }

    @GetMapping
    public List<Message> getMessages() {
        return service.getLastMessages();
    }
}
