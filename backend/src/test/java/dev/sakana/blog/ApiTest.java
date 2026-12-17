package dev.sakana.blog;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;

/**
 * Base for backend integration tests: the full app on a random port, a real PostgreSQL
 * (Testcontainers), and a {@link TestClock} standing in for "now", reset to {@link #START}
 * before each test. Tests talk to the app over HTTP only.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import({ TestcontainersConfiguration.class, ApiTest.TestClockConfig.class })
public abstract class ApiTest {

	public static final Instant START = Instant.parse("2026-01-01T09:00:00Z");

	@LocalServerPort
	private int port;

	@Autowired
	protected TestClock clock;

	private final HttpClient http = HttpClient.newHttpClient();

	@BeforeEach
	void resetClock() {
		clock.setTo(START);
	}

	protected HttpResponse<String> get(String path) throws Exception {
		var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).GET().build();
		return http.send(request, HttpResponse.BodyHandlers.ofString());
	}

	@TestConfiguration(proxyBeanMethods = false)
	static class TestClockConfig {
		@Bean
		@Primary
		TestClock testClock() {
			return new TestClock(START);
		}
	}
}
