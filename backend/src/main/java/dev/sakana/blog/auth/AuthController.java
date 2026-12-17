package dev.sakana.blog.auth;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
class AuthController {

	record Me(String username, Role role) {
	}

	record Csrf(String headerName, String token) {
	}

	@GetMapping("/me")
	Me me(Authentication authentication) {
		return meOf(authentication);
	}

	/** Hands the frontend a CSRF token to send back with state-changing requests. */
	@GetMapping("/csrf")
	Csrf csrf(CsrfToken token) {
		return new Csrf(token.getHeaderName(), token.getToken());
	}

	static Me meOf(Authentication authentication) {
		return new Me(authentication.getName(), roleOf(authentication));
	}

	private static Role roleOf(Authentication authentication) {
		return authentication.getAuthorities().stream()
				.map(authority -> authority.getAuthority())
				.filter(name -> name != null && name.startsWith("ROLE_"))
				.map(name -> Role.valueOf(name.substring("ROLE_".length())))
				.findFirst()
				.orElseThrow();
	}
}
