package dev.sakana.blog.status;

import java.time.Clock;
import java.time.Instant;

import org.flywaydb.core.Flyway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class StatusController {

	record Status(String status, Instant time, String schemaVersion) {
	}

	private final Clock clock;
	private final Flyway flyway;

	StatusController(Clock clock, Flyway flyway) {
		this.clock = clock;
		this.flyway = flyway;
	}

	@GetMapping("/api/status")
	Status status() {
		var current = flyway.info().current();
		return new Status("ok", clock.instant(), current == null ? null : current.getVersion().getVersion());
	}
}
