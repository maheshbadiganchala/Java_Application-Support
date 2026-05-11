import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

class DocumentValidator {

    private static final Logger logger = LoggerFactory.getLogger(DocumentValidator.class);

    public ValidationResult validate(Document doc) {
        try {
            if (doc == null) {
                // FIX: Expected validation failure; do not throw RuntimeException or print a stack trace for normal bad input.
                logger.warn("Document validation failed: document is null");
                return ValidationResult.invalid("Document is null");  // FIX: Return a non-null failure result instead of null.
            }

            String content = doc.extractContent();
            if (content == null || content.isEmpty()) {
                // FIX: Empty content is an expected validation failure, so return an invalid result without stack trace flooding.
                logger.warn("Document validation failed: empty content");
                return ValidationResult.invalid("Empty content");      // FIX: Non-null result prevents caller-side NPE on isValid().
            }

            return runValidationRules(content);

        } catch (RuntimeException e) {
            // FIX: Unexpected runtime errors are logged through SLF4J with stack trace and rethrown, not swallowed.
            logger.error("Unexpected error while validating document", e);
            throw e;
        } catch (Exception e) {
            // FIX: Unexpected checked errors are logged through SLF4J and wrapped instead of being swallowed or returned as null.
            logger.error("Unexpected checked error while validating document", e);
            throw new RuntimeException("Unexpected document validation error", e);
        }
    }

    public void validateBatch(List<Document> docs) {
        for (Document doc : docs) {
            try {
                ValidationResult r = validate(doc);
                if (r != null && r.isValid()) {                       // FIX: Defensive null guard avoids NPE if a legacy/custom validate flow returns null.
                    saveResult(r);
                }
            } catch (Exception e) {
                // FIX: Do not silently swallow failures; log them so support can diagnose real errors.
                logger.error("Document batch validation failed for one document", e);
            }
        }
    }
}
