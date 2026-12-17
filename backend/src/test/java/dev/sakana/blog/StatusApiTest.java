package dev.sakana.blog;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.Test;

class StatusApiTest extends ApiTest {

	@Test
	void reportsOkWithTheCurrentTimeAndAppliedSchemaVersion() throws Exception {
		clock.setTo(START);
		clock.advance(Duration.ofMinutes(5));

		var response = get("/api/status");

		assertThat(response.statusCode()).isEqualTo(200);
		assertThat(response.headers().firstValue("Content-Type")).hasValueSatisfying(
				type -> assertThat(type).startsWith("application/json"));
		assertThat(response.body()).isEqualToIgnoringWhitespace(
				"{\"status\":\"ok\",\"time\":\"2026-01-01T09:05:00Z\",\"schemaVersion\":\"1\"}");
	}
}
