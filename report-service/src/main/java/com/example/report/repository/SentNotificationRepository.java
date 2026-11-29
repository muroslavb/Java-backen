package com.example.report.repository;

import com.example.report.entity.SentNotification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SentNotificationRepository extends JpaRepository<SentNotification, Long> {

    List<SentNotification> findAllByOrderBySentAtDesc();
}
