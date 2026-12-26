package com.zooapp.architecture;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Constitution I and III: Lombok is invisible in bytecode, so it is checked in the sources. */
class SourceImportTest {

    private static final Pattern LOMBOK_FREE = Pattern.compile(".*/(domain|application/(command|query|port))/.*");

    @Test
    void domainAndApplicationContractsDoNotUseLombok() throws IOException {
        try (Stream<Path> files = Files.walk(Path.of("src/main/java"))) {
            List<Path> sources = files.filter(f -> f.toString().endsWith(".java"))
                    .filter(f ->
                            LOMBOK_FREE.matcher(f.toString().replace('\\', '/')).matches())
                    .toList();

            assertThat(sources)
                    .isNotEmpty()
                    .allSatisfy(source -> assertThat(Files.readString(source)).doesNotContain("lombok."));
        }
    }
}
