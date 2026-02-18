package com.incontrol.repository;

import com.incontrol.model.Message;
import com.incontrol.model.Message.MessageType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByRecipientIdOrderByCreatedAtDesc(Long recipientId);
    List<Message> findByOrganizationIdAndMessageType(Long organizationId, MessageType messageType);
    long countByRecipientIdAndRead(Long recipientId, boolean read);
}
