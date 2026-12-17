package dev.sakana.blog.auth;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
class AuthController {

	record Csrf(String headerName, String token) {
	}

	@GetMapping("/me")
	Me me(Authentication authentication) {
		return Me.of(authentication);
	}

	/** Hands the frontend a CSRF token to send back with state-changing requests. */
	@GetMapping("/csrf")
	Csrf csrf(CsrfToken token) {
		return new Csrf(token.getHeaderName(), token.getToken());
	}
}
