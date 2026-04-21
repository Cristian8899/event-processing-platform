package com.crist.platform.processingservice.repository;

import com.crist.platform.processingservice.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface EventRepository extends JpaRepository<Event, UUID> {
}