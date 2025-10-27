package com.example.tests;

import org.junit.Test;
import routines.UrlValidator;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class UrlValidatorTest {

    @Test
    public void testValidator276() {
        UrlValidator validator = new UrlValidator();

        String baselineUrl = "http://weber.edu";
        boolean baselineValid = validator.isValid(baselineUrl);
        assertTrue("Baseline URL should be valid", baselineValid);

        String fileUrl = "file:///tmp/config";
        boolean fileValid = validator.isValid(fileUrl);
        assertTrue("Local files without authority should be valid", fileValid);

        String trailingColonUrl = "http://example.com:/docs/resource";
        boolean evaluation = validator.isValid(trailingColonUrl);
        assertFalse("Trailing colon should be invalid", evaluation);

        String missingScheme = "example.com/path";
        boolean missingSchemeValid = validator.isValid(missingScheme);
        assertFalse("Missing scheme should be rejected", missingSchemeValid);
    }
}
