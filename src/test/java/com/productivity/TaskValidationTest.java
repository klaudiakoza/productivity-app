package com.productivity;

import com.productivity.service.TaskValidationService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TaskValidationTest {
    private final TaskValidationService validator = new TaskValidationService();

    @Test
    void titleAcceptsText() {
        assertTrue(validator.isValidTitle("Homework"));
        assertTrue(validator.isValidTitle("  Homework  "));
    }

    @Test
    void titleRejectsMissingOrBlankInput() {
        assertFalse(validator.isValidTitle(null));
        assertFalse(validator.isValidTitle(""));
        assertFalse(validator.isValidTitle("   "));
    }

    @Test
    void categoryAcceptsText() {
        assertTrue(validator.isValidCategory("School"));
        assertTrue(validator.isValidCategory("  School  "));
    }

    @Test
    void categoryRejectsMissingOrBlankInput() {
        assertFalse(validator.isValidCategory(null));
        assertFalse(validator.isValidCategory(""));
        assertFalse(validator.isValidCategory("   "));
    }

    @Test
    void priorityAcceptsSupportedValues() {
        assertTrue(validator.isValidPriority("High"));
        assertTrue(validator.isValidPriority("Medium"));
        assertTrue(validator.isValidPriority("Low"));
    }

    @Test
    void priorityRejectsUnsupportedValues() {
        assertFalse(validator.isValidPriority(null));
        assertFalse(validator.isValidPriority(""));
        assertFalse(validator.isValidPriority("Urgent"));
        assertFalse(validator.isValidPriority("high"));
        assertFalse(validator.isValidPriority(" High"));
    }
}