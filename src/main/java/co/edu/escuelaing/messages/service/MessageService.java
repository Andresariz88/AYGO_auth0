package co.edu.escuelaing.messages.service;

import co.edu.escuelaing.messages.model.Message;
import org.springframework.stereotype.Service;

import java.util.LinkedList;
import java.util.List;

@Service
public class MessageService {

    private final LinkedList<Message> messages = new LinkedList<>();

    public synchronized void addMessage(Message msg) {
        messages.addFirst(msg);
        if (messages.size() > 10) {
            messages.removeLast();
        }
    }

    public synchronized List<Message> getLastMessages() {
        return new LinkedList<>(messages);
    }
}
