package org.jsp.jsp_gram.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class HealthController {

	private final JdbcTemplate jdbcTemplate;

	@GetMapping("/")
	public ResponseEntity<String> home() {
		return ResponseEntity.ok("JSPGram backend is running");
	}

	@GetMapping("/health")
	public ResponseEntity<String> healthCheck() {
		jdbcTemplate.queryForObject("SELECT 1", Integer.class);
		return ResponseEntity.ok("OK");
	}
}
