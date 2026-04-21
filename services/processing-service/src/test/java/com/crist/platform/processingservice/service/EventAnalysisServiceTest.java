package com.crist.platform.processingservice.service;

import com.crist.platform.processingservice.entity.Severity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EventAnalysisServiceTest {

    private final EventAnalysisService eventAnalysisService = new EventAnalysisService();

    @Test
    void analyze_shouldReturnHighThreatForCriticalAdminEvent() {
        EventAnalysisService.AnalysisResult result = eventAnalysisService.analyze(
                "LOGIN_FAILED",
                Severity.CRITICAL,
                "{\"username\":\"admin\",\"ip\":\"192.168.1.10\"}"
        );

        assertNotNull(result);
        assertTrue(result.threatScore() >= 100);
        assertTrue(result.analysis().contains("Potential security threat"));
    }

    @Test
    void analyze_shouldReturnLowRiskForNormalEvent() {
        EventAnalysisService.AnalysisResult result = eventAnalysisService.analyze(
                "HEARTBEAT",
                Severity.LOW,
                "{\"username\":\"user1\",\"ip\":\"8.8.8.8\"}"
        );

        assertNotNull(result);
        assertEquals(0, result.threatScore());
        assertTrue(result.analysis().contains("Low risk activity"));
    }

    @Test
    void analyze_shouldThrowWhenForcedFailurePayloadPresent() {
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> eventAnalysisService.analyze(
                        "LOGIN_FAILED",
                        Severity.HIGH,
                        "{\"forceFail\":true}"
                )
        );

        assertEquals("Forced failure for retry testing", ex.getMessage());
    }
}