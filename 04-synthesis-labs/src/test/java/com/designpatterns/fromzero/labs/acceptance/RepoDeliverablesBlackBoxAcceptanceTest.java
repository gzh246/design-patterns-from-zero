package com.designpatterns.fromzero.labs.acceptance;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepoDeliverablesBlackBoxAcceptanceTest {

    private static final Pattern MARKDOWN_LINK_PATTERN = Pattern.compile("!?\\[[^\\]]*]\\(([^)]+)\\)");
    private static final List<String> BANNED_DEP_TOKENS = List.of(
            "mysql", "postgres", "h2database", "redis", "jedis", "lettuce", "springframework", "lombok"
    );
    private static final List<String> MERMAID_VALID_HEADERS = List.of(
            "classDiagram", "sequenceDiagram", "flowchart", "graph ", "stateDiagram", "erDiagram", "journey", "gantt"
    );

    @Test
    void allPatternLabKataAndModernPackagesExistWithReadme() {
        Path root = locateRepoRoot();

        List<String> expectedPackageDirs = List.of(
                // 00-design-principles
                "00-design-principles/src/main/java/com/designpatterns/fromzero/principles/p01_opening",
                "00-design-principles/src/main/java/com/designpatterns/fromzero/principles/p02_principles",
                // 01-creational (5 GoF patterns: #03, #04a/#04b, #05, #06, #07)
                "01-creational/src/main/java/com/designpatterns/fromzero/creational/p03_singleton",
                "01-creational/src/main/java/com/designpatterns/fromzero/creational/p04a_simple_factory",
                "01-creational/src/main/java/com/designpatterns/fromzero/creational/p04b_factory_method",
                "01-creational/src/main/java/com/designpatterns/fromzero/creational/p05_abstract_factory",
                "01-creational/src/main/java/com/designpatterns/fromzero/creational/p06_builder",
                "01-creational/src/main/java/com/designpatterns/fromzero/creational/p07_prototype",
                // 02-structural (7 GoF patterns: #08 - #14)
                "02-structural/src/main/java/com/designpatterns/fromzero/structural/p08_adapter",
                "02-structural/src/main/java/com/designpatterns/fromzero/structural/p09_decorator",
                "02-structural/src/main/java/com/designpatterns/fromzero/structural/p10_proxy",
                "02-structural/src/main/java/com/designpatterns/fromzero/structural/p11_facade",
                "02-structural/src/main/java/com/designpatterns/fromzero/structural/p12_bridge",
                "02-structural/src/main/java/com/designpatterns/fromzero/structural/p13_composite",
                "02-structural/src/main/java/com/designpatterns/fromzero/structural/p14_flyweight",
                // 03-behavioral (11 GoF patterns: #15 - #20, #22 - #25, #29)
                "03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p15_strategy",
                "03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p16_template_method",
                "03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p17_observer",
                "03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p18_chain",
                "03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p19_command",
                "03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p20_state",
                "03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p22_iterator",
                "03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p23_mediator",
                "03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p24_visitor",
                "03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p25_memento",
                "03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p29_interpreter",
                // 04-synthesis-labs (lab01 - lab04)
                "04-synthesis-labs/src/main/java/com/designpatterns/fromzero/labs/lab01_strategy_vs_state",
                "04-synthesis-labs/src/main/java/com/designpatterns/fromzero/labs/lab02_four_wrappers",
                "04-synthesis-labs/src/main/java/com/designpatterns/fromzero/labs/lab03_constraint_architectures",
                "04-synthesis-labs/src/main/java/com/designpatterns/fromzero/labs/lab04_overengineering",
                // 05-refactor-katas (kata01 - kata05)
                "05-refactor-katas/src/main/java/com/designpatterns/fromzero/katas/kata01_payment_strategy",
                "05-refactor-katas/src/main/java/com/designpatterns/fromzero/katas/kata02_liskov_coupon",
                "05-refactor-katas/src/main/java/com/designpatterns/fromzero/katas/kata03_order_builder",
                "05-refactor-katas/src/main/java/com/designpatterns/fromzero/katas/kata04_checkout_chain",
                "05-refactor-katas/src/main/java/com/designpatterns/fromzero/katas/kata05_order_state",
                // 06-modern-java21 (modern_*)
                "06-modern-java21/src/main/java/com/designpatterns/fromzero/modern21/modern_strategy_template",
                "06-modern-java21/src/main/java/com/designpatterns/fromzero/modern21/modern_visitor_sealed",
                "06-modern-java21/src/main/java/com/designpatterns/fromzero/modern21/modern_record_builder"
        );

        for (String relDir : expectedPackageDirs) {
            Path dir = root.resolve(relDir);
            assertTrue(Files.isDirectory(dir), "Missing package directory: " + relDir);
            Path readme = dir.resolve("README.md");
            assertTrue(Files.isRegularFile(readme), "Missing README.md in: " + relDir);
            assertTrue(sizeOf(readme) > 0, "Empty README.md in: " + relDir);
        }

        // 模块级 README.md 存在性检查
        for (String module : List.of(
                "00-design-principles", "01-creational", "02-structural",
                "03-behavioral", "04-synthesis-labs", "05-refactor-katas", "06-modern-java21")) {
            Path moduleReadme = root.resolve(module).resolve("README.md");
            assertTrue(Files.isRegularFile(moduleReadme), "Missing module README.md: " + module);
            assertTrue(sizeOf(moduleReadme) > 0, "Empty module README.md: " + module);
        }
    }

    @Test
    void docsAssetsAndCiWorkflowExistAndContainRequiredConfiguration() throws IOException {
        Path root = locateRepoRoot();

        List<String> requiredDocsAndAssets = List.of(
                "README.md",
                "docs/DECISION_BLUEPRINT.md",
                "docs/ARTICLE_MAPPING.md",
                "docs/CHEATSHEET_23.md",
                "docs/INTERVIEW_QA.md",
                "docs/assets/封面图.png",
                "docs/assets/07-浅拷贝示意图.png",
                "docs/assets/番外4-23种设计模式速查表-一图流.png"
        );
        for (String rel : requiredDocsAndAssets) {
            Path p = root.resolve(rel);
            assertTrue(Files.isRegularFile(p), "Missing deliverable file: " + rel);
            assertTrue(Files.size(p) > 0, "Deliverable file must be non-empty: " + rel);
        }

        Path ciYml = root.resolve(".github/workflows/ci.yml");
        assertTrue(Files.isRegularFile(ciYml), "Missing .github/workflows/ci.yml");
        String ciContent = Files.readString(ciYml, StandardCharsets.UTF_8);
        assertTrue(ciContent.contains("'17'") || ciContent.contains("java-version: 17"),
                "ci.yml must run JDK 17");
        assertTrue(ciContent.contains("'21'") || ciContent.contains("java-version: 21"),
                "ci.yml must run JDK 21");
        assertTrue(ciContent.contains("mvn -B test"), "ci.yml must run mvn -B test");
        assertTrue(ciContent.contains("-Pjava21"), "ci.yml must run -Pjava21");
        assertTrue(ciContent.contains("mysql") && ciContent.contains("redis") && ciContent.contains("lombok"),
                "ci.yml must enforce banned dependency check");
    }

    @Test
    void allPomXmlFilesContainZeroBannedDependencies() throws IOException {
        Path root = locateRepoRoot();
        List<Path> pomFiles;
        try (Stream<Path> walk = Files.walk(root)) {
            pomFiles = walk
                    .filter(p -> !p.toString().contains("target"))
                    .filter(p -> p.getFileName().toString().equals("pom.xml"))
                    .toList();
        }
        assertEquals(8, pomFiles.size(), "Expected root pom.xml + 7 module pom.xml files");

        for (Path pom : pomFiles) {
            String lower = Files.readString(pom, StandardCharsets.UTF_8).toLowerCase(Locale.ROOT);
            for (String banned : BANNED_DEP_TOKENS) {
                assertFalse(lower.contains(banned),
                        "Banned dependency token '" + banned + "' found in " + root.relativize(pom));
            }
        }
    }

    @Test
    void allRelativeMarkdownLinksAndImagesResolveToExistingFiles() throws IOException {
        Path root = locateRepoRoot();
        List<Path> mdFiles = collectMarkdownFiles(root);
        assertFalse(mdFiles.isEmpty(), "Expected Markdown files in repository");

        List<String> brokenLinks = new ArrayList<>();
        for (Path mdFile : mdFiles) {
            List<String> lines = Files.readAllLines(mdFile, StandardCharsets.UTF_8);
            boolean inCodeFence = false;
            for (int lineIdx = 0; lineIdx < lines.size(); lineIdx++) {
                String line = lines.get(lineIdx);
                if (line.trim().startsWith("```")) {
                    inCodeFence = !inCodeFence;
                    continue;
                }
                if (inCodeFence) {
                    continue;
                }
                Matcher matcher = MARKDOWN_LINK_PATTERN.matcher(line);
                while (matcher.find()) {
                    String rawTarget = matcher.group(1).trim();
                    if (rawTarget.isEmpty()
                            || rawTarget.startsWith("#")
                            || rawTarget.startsWith("http://")
                            || rawTarget.startsWith("https://")
                            || rawTarget.startsWith("mailto:")) {
                        continue;
                    }
                    // Strip optional title: path "title" or <path>
                    if (rawTarget.startsWith("<") && rawTarget.contains(">")) {
                        rawTarget = rawTarget.substring(1, rawTarget.indexOf('>'));
                    } else {
                        int spaceQuote = rawTarget.indexOf(" \"");
                        if (spaceQuote > 0) {
                            rawTarget = rawTarget.substring(0, spaceQuote).trim();
                        }
                    }
                    int hashIdx = rawTarget.indexOf('#');
                    if (hashIdx >= 0) {
                        rawTarget = rawTarget.substring(0, hashIdx).trim();
                    }
                    if (rawTarget.isEmpty()) {
                        continue;
                    }
                    String decoded = URLDecoder.decode(rawTarget, StandardCharsets.UTF_8);
                    Path resolved = mdFile.getParent().resolve(decoded).normalize();
                    if (!Files.exists(resolved)) {
                        brokenLinks.add(root.relativize(mdFile) + ":" + (lineIdx + 1) + " -> " + rawTarget);
                    }
                }
            }
        }
        assertTrue(brokenLinks.isEmpty(), "Broken relative Markdown links found:\n" + String.join("\n", brokenLinks));
    }

    @Test
    void mermaidDiagramsInComplexPatternsAndSynthesisLabsAreBalancedAndValid() throws IOException {
        Path root = locateRepoRoot();
        List<Path> requiredMermaidFiles = List.of(
                root.resolve("02-structural/src/main/java/com/designpatterns/fromzero/structural/p09_decorator/README.md"),
                root.resolve("02-structural/src/main/java/com/designpatterns/fromzero/structural/p10_proxy/README.md"),
                root.resolve("02-structural/src/main/java/com/designpatterns/fromzero/structural/p12_bridge/README.md"),
                root.resolve("03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p18_chain/README.md"),
                root.resolve("03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p20_state/README.md"),
                root.resolve("03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p24_visitor/README.md"),
                root.resolve("04-synthesis-labs/src/main/java/com/designpatterns/fromzero/labs/lab02_four_wrappers/README.md"),
                root.resolve("04-synthesis-labs/src/main/java/com/designpatterns/fromzero/labs/lab03_constraint_architectures/README.md")
        );

        for (Path mdFile : requiredMermaidFiles) {
            assertTrue(Files.isRegularFile(mdFile), "Missing Mermaid README: " + root.relativize(mdFile));
            List<String> lines = Files.readAllLines(mdFile, StandardCharsets.UTF_8);
            int mermaidBlockCount = 0;
            boolean inMermaid = false;
            boolean headerChecked = false;
            List<String> currentBlockLines = new ArrayList<>();

            for (String line : lines) {
                String trimmed = line.trim();
                if (!inMermaid && trimmed.equals("```mermaid")) {
                    inMermaid = true;
                    headerChecked = false;
                    mermaidBlockCount++;
                    currentBlockLines.clear();
                    continue;
                }
                if (inMermaid) {
                    if (trimmed.equals("```")) {
                        assertTrue(headerChecked, "Empty mermaid block in " + root.relativize(mdFile));
                        inMermaid = false;
                    } else {
                        currentBlockLines.add(trimmed);
                        if (!headerChecked && !trimmed.isEmpty() && !trimmed.startsWith("%%")) {
                            boolean validHeader = MERMAID_VALID_HEADERS.stream().anyMatch(trimmed::startsWith);
                            assertTrue(validHeader,
                                    "Invalid Mermaid header '" + trimmed + "' in " + root.relativize(mdFile));
                            headerChecked = true;
                        }
                    }
                }
            }
            assertFalse(inMermaid, "Unclosed ```mermaid block in " + root.relativize(mdFile));
            assertTrue(mermaidBlockCount >= 1, "Expected >=1 ```mermaid block in " + root.relativize(mdFile));
        }

        // Also check any other ```mermaid blocks anywhere under 04-synthesis-labs
        try (Stream<Path> walk = Files.walk(root.resolve("04-synthesis-labs"))) {
            List<Path> labMds = walk.filter(p -> p.toString().endsWith(".md")).toList();
            for (Path labMd : labMds) {
                List<String> lines = Files.readAllLines(labMd, StandardCharsets.UTF_8);
                boolean inMermaid = false;
                boolean hasHeader = false;
                for (String line : lines) {
                    String trimmed = line.trim();
                    if (!inMermaid && trimmed.equals("```mermaid")) {
                        inMermaid = true;
                        hasHeader = false;
                    } else if (inMermaid && trimmed.equals("```")) {
                        assertTrue(hasHeader, "Mermaid block without header in " + root.relativize(labMd));
                        inMermaid = false;
                    } else if (inMermaid && !hasHeader && !trimmed.isEmpty() && !trimmed.startsWith("%%")) {
                        assertTrue(MERMAID_VALID_HEADERS.stream().anyMatch(trimmed::startsWith),
                                "Invalid Mermaid header '" + trimmed + "' in " + root.relativize(labMd));
                        hasHeader = true;
                    }
                }
                assertFalse(inMermaid, "Unclosed mermaid block in " + root.relativize(labMd));
            }
        }
    }

    private static List<Path> collectMarkdownFiles(Path root) throws IOException {
        List<Path> result = new ArrayList<>();
        Path rootReadme = root.resolve("README.md");
        if (Files.isRegularFile(rootReadme)) {
            result.add(rootReadme);
        }
        for (String dirName : List.of(
                "docs", "00-design-principles", "01-creational", "02-structural",
                "03-behavioral", "04-synthesis-labs", "05-refactor-katas", "06-modern-java21")) {
            Path sub = root.resolve(dirName);
            if (Files.isDirectory(sub)) {
                try (Stream<Path> walk = Files.walk(sub)) {
                    walk.filter(p -> !p.toString().contains("target"))
                            .filter(p -> p.getFileName().toString().endsWith(".md"))
                            .forEach(result::add);
                }
            }
        }
        return result;
    }

    private static long sizeOf(Path path) {
        try {
            return Files.size(path);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static Path locateRepoRoot() {
        Path current = Path.of("").toAbsolutePath().normalize();
        while (current != null) {
            if (Files.isRegularFile(current.resolve("pom.xml"))
                    && Files.isDirectory(current.resolve("docs"))
                    && Files.isDirectory(current.resolve("00-design-principles"))) {
                return current;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Could not locate design-patterns-from-zero repository root from "
                + Path.of("").toAbsolutePath());
    }
}
