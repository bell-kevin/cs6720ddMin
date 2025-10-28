package routines;

/**
 * Minimal URL validator used for the ddmin assignment. The implementation now mirrors the
 * intended behaviour for file and HTTP style URLs so the regression tests pass after the
 * reducer has produced their simplified forms.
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

        if ("file".equals(scheme)) {
            if (authority == null || authority.isEmpty()) {
                // Local file URLs accept an empty authority component.
                return true;
            }
            // Explicit authorities such as file://host/share are supported, but a colon would indicate an
            // invalid authority (for example a misplaced port separator).
            return !authority.contains(":");
        }

        if (authority == null || authority.isEmpty()) {
            return false;
        }

        // Reject authorities that contain a colon with no digits afterwards, e.g. "example.com:"
        // by ensuring the colon is always followed by a non-empty port specification.
        int colonIndex = authority.indexOf(':');
        if (colonIndex >= 0) {
            String port = authority.substring(colonIndex + 1);
            if (port.isEmpty()) {
                return false;
            }
            for (char ch : port.toCharArray()) {
                if (!Character.isDigit(ch)) {
                    return false;
                }
            }
        }

        return true;
    }
}
