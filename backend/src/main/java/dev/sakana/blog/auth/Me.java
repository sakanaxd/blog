package dev.sakana.blog.auth;

import org.springframework.security.core.Authentication;

/** Who is logged in, as GET /api/auth/me and a successful login report it. */
record Me(String username, Role role) {

	static Me of(Authentication authentication) {
		var role = authentication.getAuthorities().stream()
				.map(authority -> authority.getAuthority())
				.filter(name -> name != null && name.startsWith("ROLE_"))
				.map(name -> Role.valueOf(name.substring("ROLE_".length())))
				.findFirst()
				.orElseThrow();
		return new Me(authentication.getName(), role);
	}
}
