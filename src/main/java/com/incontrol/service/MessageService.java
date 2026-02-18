package com.incontrol.service;

import com.incontrol.model.Message;
import com.incontrol.model.Organization;
import com.incontrol.model.User;
import com.incontrol.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MessageService {

    private final MessageRepository messageRepository;

    @Autowired
    public MessageService(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    public Message send(Message message) {
        return messageRepository.save(message);
    }

    public List<Message> getInbox(Long userId) {
        return messageRepository.findByRecipientIdOrderByCreatedAtDesc(userId);
    }

    public Message broadcast(String subject, String content, User sender, Organization org) {
        Message message = new Message();
        message.setSubject(subject);
        message.setContent(content);
        message.setMessageType(Message.MessageType.ANNOUNCEMENT);
        message.setSender(sender);
        message.setOrganization(org);
        message.setRecipient(null);
        return messageRepository.save(message);
    }

    public void markAsRead(Long messageId) {
        messageRepository.findById(messageId).ifPresent(msg -> {
            msg.setRead(true);
            messageRepository.save(msg);
        });
    }

    public long countUnread(Long userId) {
        return messageRepository.countByRecipientIdAndRead(userId, false);
    }
}
