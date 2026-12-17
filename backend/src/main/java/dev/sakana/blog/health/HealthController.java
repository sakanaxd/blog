package dev.sakana.blog.health;

import java.time.Clock;
import java.time.Instant;

import org.flywaydb.core.Flyway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Liveness check for the stack: a 200 means the backend is up and connected to its database. */
@RestController
class HealthController {

	record Health(Instant time, String schemaVersion) {
	}

	private final Clock clock;
	private final Flyway flyway;

	HealthController(Clock clock, Flyway flyway) {
		this.clock = clock;
		this.flyway = flyway;
	}

	@GetMapping("/api/health")
	Health health() {
		return new Health(clock.instant(), schemaVersion());
	}

	private String schemaVersion() {
		var current = flyway.info().current();
		return current == null ? null : current.getVersion().getVersion();
	}
}
