package com.eventstorming.modeling.adapter.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "inbox_messages")
public class InboxMessageEntity {

    @Id
    private String messageId;

    protected InboxMessageEntity() {}

    public InboxMessageEntity(String messageId) {
        this.messageId = messageId;
    }
}
