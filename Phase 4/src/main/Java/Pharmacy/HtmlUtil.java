package Pharmacy; // Places the class in the pharmacy package.

public class HtmlUtil { // Provides a helper for safe HTML output.

    public static String escape(String value) {
        if (value == null) { // Checks whether the value is missing.
            return ""; // Displays nothing instead of null.
        }

        return value
                .replace("&", "&amp;")   // Escapes ampersands first.
                .replace("<", "&lt;")    // Prevents text from being treated as HTML tags.
                .replace(">", "&gt;")    // Escapes closing angle brackets.
                .replace("\"", "&quot;") // Escapes double quotes.
                .replace("'", "&#39;");  // Escapes single quotes.
    }
}

