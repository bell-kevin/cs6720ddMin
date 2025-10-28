package com.example.tests;

import org.junit.Test;
import routines.UrlValidator;
import static org.junit.Assert.assertFalse;

public class UrlValidatorTest {

    @Test
    public void testValidator276() {
        UrlValidator validator = new UrlValidator();
        String trailingColonUrl = "http://example.com:/docs/resource";
        assertFalse("Trailing colon should be invalid", validator.isValid(trailingColonUrl));
    }
}
