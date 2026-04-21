package com.crist.platform.eventservice.repository;

import com.crist.platform.eventservice.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface EventRepository extends JpaRepository<Event, UUID> {
}