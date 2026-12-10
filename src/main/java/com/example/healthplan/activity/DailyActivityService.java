package com.example.healthplan.activity;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DailyActivityService {

    private final String uploadToken;
    private final Map<String, DailyActivityResponse> activities = new ConcurrentHashMap<>();

    public DailyActivityService(@Value("${healthplan.upload-token}") String uploadToken) {
        this.uploadToken = uploadToken;
    }

    public DailyActivityResponse save(String authorization, DailyActivityRequest request) {
        String token = authorization == null ? "" : authorization.replaceFirst("^Bearer\\s+", "");
        if (!uploadToken.equals(token)) {
            throw new InvalidUploadTokenException();
        }

        String userId = "demo-user";
        String key = userId + ":" + request.activityDate();
        DailyActivityResponse response = new DailyActivityResponse(
                userId,
                request.activityDate(),
                request.timeZone(),
                request.steps(),
                request.exerciseMinutes(),
                activities.containsKey(key)
        );
        activities.put(key, response);
        return response;
    }
}
