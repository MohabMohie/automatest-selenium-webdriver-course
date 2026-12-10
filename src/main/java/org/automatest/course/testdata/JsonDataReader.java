package org.automatest.course.testdata;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * Typed JSON reader powered by Jackson 3 (tools.jackson.core:jackson-databind)
 * deserializing external JSON test suites directly into immutable Java 25 records.
 */
public final class JsonDataReader {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private JsonDataReader() {
    }

    public static List<CheckoutTestCase> loadCheckoutCases(String classpathResource) {
        try (InputStream in = JsonDataReader.class.getClassLoader().getResourceAsStream(classpathResource)) {
            if (in == null) {
                throw new IllegalArgumentException("Test data resource not found on classpath: " + classpathResource);
            }
            return MAPPER.readValue(in, new TypeReference<List<CheckoutTestCase>>() { });
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read JSON resource: " + classpathResource, e);
        }
    }
}
