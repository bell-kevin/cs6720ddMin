package routines;

import java.util.Objects;

/**
 * Minimal URL validator used for the ddmin assignment. The class intentionally contains
 * a defect around handling authorities that include a trailing colon. The simplified tests
 * exercise the buggy branch and demonstrate the ddmin reducer.
 */
public class UrlValidator {

    public boolean isValid(String url) {
        if (url == null) {
            return false;
        }
        int schemeSeparator = url.indexOf("://");
        if (schemeSeparator < 0) {
            return false;
        }
        String scheme = url.substring(0, schemeSeparator);
        String remainder = url.substring(schemeSeparator + 3);
        String authority;
        int slashIndex = remainder.indexOf('/');
        if (slashIndex >= 0) {
            authority = remainder.substring(0, slashIndex);
        } else {
            authority = remainder;
        }

        if ("file".equals(scheme) && (authority == null || authority.isEmpty())) {
            // Special case - local files without authority
            return true;
        }
        if ("file".equals(scheme) && authority != null && authority.contains(":")) {
            // Should reject file URLs with authorities containing colon, but this branch is buggy.
            return true;
        }

        if (!Objects.equals("", authority)) {
            if (authority.contains(":")) {
                // Buggy change: returning true even when authority contains a trailing colon.
                return true;
            }
        }
        return authority != null && !authority.isEmpty();
    }
}
