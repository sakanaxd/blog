package dev.sakana.blog;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.Test;

class HealthApiTest extends ApiTest {

	@Test
	void reportsTheCurrentTimeAndAppliedSchemaVersion() throws Exception {
		clock.advance(Duration.ofMinutes(5));

		var response = get("/api/health");

		assertThat(response.statusCode()).isEqualTo(200);
		assertThat(response.headers().firstValue("Content-Type")).hasValueSatisfying(
				type -> assertThat(type).startsWith("application/json"));
		assertThat(response.body()).isEqualToIgnoringWhitespace(
				"{\"time\":\"2026-01-01T09:05:00Z\",\"schemaVersion\":\"1\"}");
	}
}
