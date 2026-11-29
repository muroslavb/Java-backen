package com.example.common.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModVersionValidatorTest {

    private final ModVersionValidator validator = new ModVersionValidator();

    @Test
    void validVersions_areAccepted() {
        assertTrue(validator.isValid("1.0", null));
        assertTrue(validator.isValid("v1.0", null));
        assertTrue(validator.isValid("1.0.1", null));
    }

    @Test
    void invalidVersions_areRejected() {
        assertFalse(validator.isValid("abc", null));
        assertFalse(validator.isValid("1", null));
        assertFalse(validator.isValid("v", null));
        assertFalse(validator.isValid("1.0.", null));
    }

    @Test
    void nullAndBlank_areLeftForOtherConstraints() {
        assertTrue(validator.isValid(null, null));
        assertTrue(validator.isValid(" ", null));
    }
}
