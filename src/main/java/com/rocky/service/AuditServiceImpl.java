package com.rocky.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.rocky.entity.AuditLog;
import com.rocky.repository.AuditLogRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository repository;

    @Override
    public void log(String username, String action, String ip) {

        AuditLog log = new AuditLog();

        log.setUsername(username);
        log.setAction(action);
        log.setIpAddress(ip);
        log.setCreatedAt(LocalDateTime.now());

        repository.save(log);
    }
}