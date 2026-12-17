package dev.sakana.blog.auth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;

import tools.jackson.databind.json.JsonMapper;

/**
 * Who may call what. Reading is public; everything under /api/admin needs the Author; any other
 * state-changing request needs a login. Sessions live server-side behind an HttpOnly cookie, and
 * state-changing requests need the CSRF token from GET /api/auth/csrf in the header it names
 * (X-CSRF-TOKEN). The token lives in the session and changes on login, so fetch it before each
 * state-changing request.
 */
@Configuration(proxyBeanMethods = false)
class SecurityConfig {

	@Bean
	PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http, JsonMapper json) throws Exception {
		return http
				.authorizeHttpRequests(requests -> requests
						.requestMatchers("/api/admin/**").hasRole(Role.AUTHOR.name())
						.requestMatchers("/api/auth/me").authenticated()
						.requestMatchers("/api/auth/**", "/error").permitAll()
						.requestMatchers(HttpMethod.GET, "/api/**").permitAll()
						.anyRequest().authenticated())
				.exceptionHandling(errors -> errors.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
				.formLogin(login -> login
						.loginProcessingUrl("/api/auth/login")
						.successHandler((request, response, authentication) -> {
							response.setContentType("application/json");
							json.writeValue(response.getOutputStream(), AuthController.meOf(authentication));
						})
						.failureHandler((request, response, exception) -> response.sendError(HttpStatus.UNAUTHORIZED.value())))
				.logout(logout -> logout
						.logoutUrl("/api/auth/logout")
						.logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
				.httpBasic(basic -> basic.disable())
				.build();
	}
}
