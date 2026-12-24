package com.eventstorming.modeling.adapter.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataInboxRepository extends JpaRepository<InboxMessageEntity, String> {
}
