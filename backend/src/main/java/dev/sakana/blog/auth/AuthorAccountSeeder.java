package dev.sakana.blog.auth;

import java.time.Clock;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Creates the Author account from configuration the first time the app starts. Once an Author
 * exists, the configured credentials are ignored, so changing them later has no effect.
 */
@Component
@EnableConfigurationProperties(AuthorProperties.class)
class AuthorAccountSeeder implements ApplicationRunner {

	private final AccountRepository accounts;
	private final PasswordEncoder passwordEncoder;
	private final AuthorProperties author;
	private final Clock clock;

	AuthorAccountSeeder(AccountRepository accounts, PasswordEncoder passwordEncoder, AuthorProperties author,
			Clock clock) {
		this.accounts = accounts;
		this.passwordEncoder = passwordEncoder;
		this.author = author;
		this.clock = clock;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		if (accounts.existsByRole(Role.AUTHOR)) {
			return;
		}
		if (!StringUtils.hasText(author.username()) || !StringUtils.hasText(author.password())) {
			throw new IllegalStateException(
					"No Author account exists yet: set blog.author.username and blog.author.password (AUTHOR_USERNAME / AUTHOR_PASSWORD) for the first start");
		}
		accounts.save(new Account(author.username(), passwordEncoder.encode(author.password()), Role.AUTHOR,
				clock.instant()));
	}
}
