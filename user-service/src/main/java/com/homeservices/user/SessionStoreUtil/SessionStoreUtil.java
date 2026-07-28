package com.homeservices.user.SessionStoreUtil;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Component;

@Component
public class SessionStoreUtil {

    private Map<String, Session> sessions = new HashMap<>();

    public SessionStoreUtil() {
        File file = new File(
                "user-service\\src\\main\\java\\com\\homeservices\\user\\SessionStoreUtil\\SessionStoreUtil.java");
        if (file.exists()) {
            try {
                sessions = new ObjectMapper().readValue(file, new TypeReference<Map<String, Session>>() {
                });
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public synchronized String createSession(Session session) {
        String sessionId = UUID.randomUUID().toString();
        sessions.put(sessionId, session);
        try {
            new ObjectMapper().writeValue(new File("SessionStore.json"), sessions);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return sessionId;
    }

    public Session getSession(String sessionId) {
        return sessions.get(sessionId);
    }
}