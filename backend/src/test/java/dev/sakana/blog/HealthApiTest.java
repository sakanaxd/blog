package dev.sakana.blog;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Comparator;

import org.junit.jupiter.api.Test;

class HealthApiTest extends ApiTest {

	@Test
	void reportsTheCurrentTimeAndTheLatestAppliedMigration() throws Exception {
		clock.advance(Duration.ofMinutes(5));

		var response = get("/api/health");

		assertThat(response.statusCode()).isEqualTo(200);
		assertThat(response.headers().firstValue("Content-Type")).hasValueSatisfying(
				type -> assertThat(type).startsWith("application/json"));
		assertThat(response.body()).isEqualToIgnoringWhitespace(
				"{\"time\":\"2026-01-01T09:05:00Z\",\"schemaVersion\":\"" + latestMigrationVersion() + "\"}");
	}

	/** The highest V<n>__*.sql in the migrations folder. */
	private static String latestMigrationVersion() throws Exception {
		try (var files = Files.list(Path.of("src/main/resources/db/migration"))) {
			return files.map(file -> file.getFileName().toString())
					.filter(name -> name.matches("V\\d+__.*\\.sql"))
					.map(name -> Integer.parseInt(name.substring(1, name.indexOf("__"))))
					.max(Comparator.naturalOrder())
					.map(String::valueOf)
					.orElseThrow();
		}
	}
}
