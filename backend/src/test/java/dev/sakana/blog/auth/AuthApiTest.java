package dev.sakana.blog.auth;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import dev.sakana.blog.ApiTest;

class AuthApiTest extends ApiTest {

	@Test
	void whoAmIIsUnauthorizedWhenLoggedOut() throws Exception {
		assertThat(get("/api/auth/me").statusCode()).isEqualTo(401);
	}

	@Test
	void publicGetEndpointsNeedNoLogin() throws Exception {
		assertThat(get("/api/health").statusCode()).isEqualTo(200);
	}

	private static final String AUTHOR_ME = "{\"username\":\"author\",\"role\":\"AUTHOR\"}";

	@Test
	void theAuthorCanLogInWithTheConfiguredCredentialsAndSeeWhoTheyAre() throws Exception {
		var login = logInAsAuthor();

		assertThat(login.statusCode()).isEqualTo(200);
		assertThat(login.body()).isEqualToIgnoringWhitespace(AUTHOR_ME);
		var me = get("/api/auth/me");
		assertThat(me.statusCode()).isEqualTo(200);
		assertThat(me.body()).isEqualToIgnoringWhitespace(AUTHOR_ME);
	}

	@Test
	void wrongCredentialsAreRejected() throws Exception {
		assertThat(logIn(AUTHOR_USERNAME, "wrong password").statusCode()).isEqualTo(401);
		assertThat(logIn("someone-else", AUTHOR_PASSWORD).statusCode()).isEqualTo(401);

		assertThat(get("/api/auth/me").statusCode()).isEqualTo(401);
	}

	@Test
	void loggingInSetsAnHttpOnlySameSiteSessionCookie() throws Exception {
		var login = logInAsAuthor();

		var sessionCookie = login.headers().allValues("Set-Cookie").stream()
				.filter(header -> header.startsWith("JSESSIONID=")).findFirst();
		assertThat(sessionCookie).hasValueSatisfying(header -> assertThat(header)
				.contains("HttpOnly").containsIgnoringCase("SameSite=Lax"));
	}

	@Test
	void loggingInGivesANewSessionId() throws Exception {
		get("/api/auth/csrf");
		var before = cookie("JSESSIONID").getValue();

		logInAsAuthor();

		assertThat(cookie("JSESSIONID").getValue()).isNotEqualTo(before);
	}

	@Test
	void aCsrfTokenFromBeforeLoginNoLongerWorksAfterIt() throws Exception {
		var tokenBeforeLogin = csrfToken();
		logInAsAuthor();

		assertThat(postWithCsrfToken("/api/admin/anything", tokenBeforeLogin).statusCode()).isEqualTo(403);
	}

	@Test
	void loggingInWithoutACsrfTokenIsRejected() throws Exception {
		assertThat(postWithoutCsrf("/api/auth/login?username=author&password=x").statusCode()).isEqualTo(403);
	}

	// No admin features exist yet, so these probe a path under /api/admin: getting past security
	// means a 404 from the app; being stopped by it means 401 or 403.

	@Test
	void adminEndpointsRejectRequestsThatArentLoggedIn() throws Exception {
		assertThat(get("/api/admin/anything").statusCode()).isEqualTo(401);
		assertThat(post("/api/admin/anything").statusCode()).isEqualTo(401);
	}

	@Test
	void adminEndpointsLetTheAuthorThrough() throws Exception {
		logInAsAuthor();

		assertThat(get("/api/admin/anything").statusCode()).isEqualTo(404);
		assertThat(post("/api/admin/anything").statusCode()).isEqualTo(404);
	}

	@Test
	void stateChangingAdminRequestsWithoutACsrfTokenAreRejected() throws Exception {
		logInAsAuthor();

		assertThat(postWithoutCsrf("/api/admin/anything").statusCode()).isEqualTo(403);
	}

	@Test
	void loggingOutEndsTheSession() throws Exception {
		logInAsAuthor();

		assertThat(post("/api/auth/logout").statusCode()).isEqualTo(204);

		assertThat(get("/api/auth/me").statusCode()).isEqualTo(401);
		assertThat(get("/api/admin/anything").statusCode()).isEqualTo(401);
	}

	@Autowired
	private JdbcTemplate db;

	@Test
	void theAuthorsPasswordIsStoredHashed() throws Exception {
		// How the password is stored can't be seen through the API, so this one test reads the table.
		var stored = db.queryForObject("SELECT password_hash FROM account WHERE username = ?", String.class,
				AUTHOR_USERNAME);

		assertThat(stored).doesNotContain(AUTHOR_PASSWORD).startsWith("{bcrypt}");
	}
}
