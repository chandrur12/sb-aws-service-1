package com.example.controller;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.security.Principal;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.security.UserPrincipal;

@RestController
@RequestMapping("/sbservice1")
public class SBService1Controller {

	@Autowired
	private Environment environment;

	@PostMapping("/save")
	public ResponseEntity<String> save(@RequestBody Map<String, Object> request,
			@RequestHeader(value = "X-Auth-User", required = false) String username,
			@RequestHeader(value = "X-Auth-Role", required = false) String role) {
		String port = environment.getProperty("local.server.port");

		System.out.println("Request received in SBService1Controller: " + request + " -- "
				+ "Handled by sb-aws-service1 on port: " + port + " -- Username: " + username + " -- Role: " + role);

		return ResponseEntity.ok(request.toString() + " -- " + "Handled by sb-aws-service1 on port: " + port);
	}

	@GetMapping("/get-token")
	public ResponseEntity<String> getData(@RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader) {
		String token = authHeader.substring(7);
		return ResponseEntity.ok("Received valid token in service1: " + token);
	}

	// Inject UserPrincipal directly to access username + custom claims
	@GetMapping("/get-profile")
	public ResponseEntity<Map<String, Object>> getProfile(UserPrincipal userPrincipal) {
		return ResponseEntity.ok(Map.of("username", userPrincipal.getName(), "role", userPrincipal.getRole()

		));
	}

	@GetMapping("/profile")
	public ResponseEntity<Map<String, Object>> getProfile(Principal principal) {
		UserPrincipal userPrincipal = (UserPrincipal) principal;
		return ResponseEntity.ok(Map.of("username", userPrincipal.getName(), "role", userPrincipal.getRole()));
	}

	// Or inject standard java.security.Principal and cast if needed
	@GetMapping("/username")
	public ResponseEntity<String> getUsername(Principal principal) {
		return ResponseEntity.ok("Username: " + principal.getName());
	}

	@GetMapping("/pod-info")
	public String getPodInfo() throws UnknownHostException {
		return "Handled by Pod: " + InetAddress.getLocalHost().getHostName();
	}

}
