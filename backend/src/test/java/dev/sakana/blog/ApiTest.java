package dev.sakana.blog;

import java.net.CookieManager;
import java.net.HttpCookie;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;

import tools.jackson.databind.json.JsonMapper;

/**
 * Base for backend integration tests: the full app on a random port, a real PostgreSQL
 * (Testcontainers), and a {@link TestClock} standing in for "now", reset to {@link #START}
 * before each test. Tests talk to the app over HTTP only, through a client that keeps cookies
 * like a browser; each test starts with an empty cookie jar.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
		"blog.author.username=" + ApiTest.AUTHOR_USERNAME, "blog.author.password=" + ApiTest.AUTHOR_PASSWORD })
@Import({ TestcontainersConfiguration.class, ApiTest.TestClockConfig.class })
public abstract class ApiTest {

	public static final Instant START = Instant.parse("2026-01-01T09:00:00Z");
	public static final String AUTHOR_USERNAME = "author";
	public static final String AUTHOR_PASSWORD = "correct horse battery staple";

	@LocalServerPort
	private int port;

	@Autowired
	protected TestClock clock;

	private final JsonMapper json = JsonMapper.builder().build();
	private final CookieManager cookies = new CookieManager();
	private final HttpClient http = HttpClient.newBuilder().cookieHandler(cookies).build();

	@BeforeEach
	void resetClock() {
		clock.setTo(START);
	}

	protected HttpResponse<String> get(String path) throws Exception {
		return send(request(path).GET());
	}

	/** POSTs a form, sending the current CSRF token like the frontend does. */
	protected HttpResponse<String> postForm(String path, Map<String, String> form) throws Exception {
		return send(withCsrf(request(path)).header("Content-Type", "application/x-www-form-urlencoded")
				.POST(HttpRequest.BodyPublishers.ofString(formEncode(form))));
	}

	/** POSTs with no body and no CSRF token. */
	protected HttpResponse<String> postWithoutCsrf(String path) throws Exception {
		return send(request(path).POST(HttpRequest.BodyPublishers.noBody()));
	}

	/** POSTs with no body, sending the current CSRF token. */
	protected HttpResponse<String> post(String path) throws Exception {
		return send(withCsrf(request(path)).POST(HttpRequest.BodyPublishers.noBody()));
	}

	/** POSTs with no body, sending the given CSRF token. */
	protected HttpResponse<String> postWithCsrfToken(String path, CsrfToken token) throws Exception {
		return send(request(path).header(token.headerName(), token.token()).POST(HttpRequest.BodyPublishers.noBody()));
	}

	/** The CSRF token the backend currently expects, from GET /api/auth/csrf. */
	protected CsrfToken csrfToken() throws Exception {
		return json.readValue(get("/api/auth/csrf").body(), CsrfToken.class);
	}

	protected record CsrfToken(String headerName, String token) {
	}

	protected HttpResponse<String> logIn(String username, String password) throws Exception {
		return postForm("/api/auth/login", Map.of("username", username, "password", password));
	}

	protected HttpResponse<String> logInAsAuthor() throws Exception {
		return logIn(AUTHOR_USERNAME, AUTHOR_PASSWORD);
	}

	/** Sends the current CSRF token in the header the backend names, like the frontend does. */
	private HttpRequest.Builder withCsrf(HttpRequest.Builder request) throws Exception {
		var token = csrfToken();
		return request.header(token.headerName(), token.token());
	}

	private HttpRequest.Builder request(String path) {
		return HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
	}

	private HttpResponse<String> send(HttpRequest.Builder request) throws Exception {
		return http.send(request.build(), HttpResponse.BodyHandlers.ofString());
	}

	protected HttpCookie cookie(String name) {
		return cookies.getCookieStore().getCookies().stream().filter(c -> c.getName().equals(name)).findFirst()
				.orElse(null);
	}

	private static String formEncode(Map<String, String> form) {
		var encoded = new StringBuilder();
		form.forEach((key, value) -> {
			if (!encoded.isEmpty())
				encoded.append('&');
			encoded.append(java.net.URLEncoder.encode(key, java.nio.charset.StandardCharsets.UTF_8)).append('=')
					.append(java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8));
		});
		return encoded.toString();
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
