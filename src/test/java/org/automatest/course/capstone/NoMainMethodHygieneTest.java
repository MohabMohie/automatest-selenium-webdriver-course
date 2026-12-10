package org.automatest.course.capstone;

import static org.junit.jupiter.api.Assertions.assertTrue;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Architectural Hygiene Gate ensuring the course repository stays 100% compliant:
 * - Zero CLI Java main entrypoints anywhere in src/
 * - Zero legacy PageFactory annotations
 * - Zero hard thread sleep pauses
 * - Zero non-JUnit test runner imports
 */
@Epic("Section 2 & 4: Clean Architecture & Flagship Capstone")
@Feature("Static Architectural Hygiene Gate")
@Tag("smoke")
@Tag("regression")
class NoMainMethodHygieneTest {

    @Test
    @DisplayName("Hygiene Gate: Enforce zero CLI main entrypoints, legacy PageFactory, hard pauses, or legacy runner imports")
    void shouldEnforceCleanSeleniumArchitectureRulesAcrossSourceTree() throws IOException {
        Path srcRoot = Path.of("src");
        assertTrue(Files.isDirectory(srcRoot), "Expected src/ directory at project root");

        String forbiddenMain = "public static " + "void main";
        String forbiddenFindBy = "@" + "FindBy";
        String forbiddenSleep = "Thread" + ".sleep(";
        String forbiddenTestNg = "org." + "testng";

        List<String> violations = new ArrayList<>();

        try (Stream<Path> walk = Files.walk(srcRoot)) {
            List<Path> javaFiles = walk
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .toList();

            assertTrue(!javaFiles.isEmpty(), "Expected Java source files inside src/");

            for (Path file : javaFiles) {
                String content = Files.readString(file, StandardCharsets.UTF_8);
                if (content.contains(forbiddenMain)) {
                    violations.add(file + " -> contains forbidden main entrypoint");
                }
                if (content.contains(forbiddenFindBy)) {
                    violations.add(file + " -> contains legacy PageFactory annotation");
                }
                if (content.contains(forbiddenSleep)) {
                    violations.add(file + " -> contains hard sleep pause");
                }
                if (content.contains(forbiddenTestNg)) {
                    violations.add(file + " -> contains forbidden legacy test runner reference");
                }
            }
        }

        assertTrue(violations.isEmpty(),
                "Architectural hygiene violations detected:" + System.lineSeparator()
                        + String.join(System.lineSeparator(), violations));
    }
}
