package com.crist.platform.processingservice.service;

import com.crist.platform.processingservice.entity.Severity;
import org.springframework.stereotype.Service;

@Service
public class EventAnalysisService {

    public AnalysisResult analyze(String eventType, Severity severity, String payload) {
        if (payload != null && payload.contains("\"forceFail\":true")) {
            throw new IllegalStateException("Forced failure for retry testing");
        }

        int threatScore = 0;
        StringBuilder reasons = new StringBuilder();

        if (severity == Severity.HIGH) {
            threatScore += 70;
            reasons.append("High severity event. ");
        }

        if (severity == Severity.CRITICAL) {
            threatScore += 90;
            reasons.append("Critical severity event. ");
        }

        if ("LOGIN_FAILED".equals(eventType)) {
            threatScore += 15;
            reasons.append("Failed login attempt. ");
        }

        if (payload != null && payload.contains("admin")) {
            threatScore += 10;
            reasons.append("Targeted admin account. ");
        }

        if (payload != null && payload.contains("192.168")) {
            threatScore += 5;
            reasons.append("Internal network source. ");
        }

        String analysis = "Low risk activity detected";
        if (threatScore >= 90) {
            analysis = "Potential security threat detected";
        } else if (threatScore >= 60) {
            analysis = "Suspicious activity detected";
        }

        return new AnalysisResult(
                threatScore,
                analysis + ". Reasons: " + reasons
        );
    }

    public record AnalysisResult(
            int threatScore,
            String analysis
    ) {
    }
}