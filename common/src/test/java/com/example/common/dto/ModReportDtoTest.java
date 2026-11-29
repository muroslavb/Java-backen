package com.example.common.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModReportDtoTest {

    private ModificationDto mod() {
        ModificationDto mod = new ModificationDto();
        mod.setId(1L);
        mod.setName("Test mod");
        return mod;
    }

    @Test
    void of_withPdfAndRating_isNotDegraded() {
        ModReportDto report = ModReportDto.of(mod(), new byte[]{1, 2, 3}, new ModRating(4.5, 10));

        assertFalse(report.degraded());
        assertTrue(report.pdfGenerated());
        assertEquals(3, report.pdfSizeBytes());
        assertEquals(4.5, report.rating());
        assertEquals(10, report.ratingVotes());
    }

    @Test
    void of_withoutRating_isDegraded() {
        ModReportDto report = ModReportDto.of(mod(), new byte[]{1}, null);

        assertTrue(report.degraded());
        assertNull(report.rating());
    }

    @Test
    void failed_hasNeitherPdfNorRating() {
        ModReportDto report = ModReportDto.failed(mod());

        assertTrue(report.degraded());
        assertFalse(report.pdfGenerated());
        assertEquals(0, report.pdfSizeBytes());
        assertEquals("Test mod", report.modName());
    }
}
