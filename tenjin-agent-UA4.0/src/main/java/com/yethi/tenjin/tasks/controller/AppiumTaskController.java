package com.yethi.tenjin.tasks.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskRequest;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskResponse;
import com.yethi.tenjin.tasks.service.AppiumAutomationService;

import lombok.extern.slf4j.Slf4j;

/**
 * @author Virupaksha.VT
 *
 */
@CrossOrigin("*")
@RestController
@Slf4j
public class AppiumTaskController {

	private final AppiumAutomationService appiumAutomationService;

	public AppiumTaskController(AppiumAutomationService appiumAutomationService) {
		this.appiumAutomationService = appiumAutomationService;
	}

	@PostMapping("/api/devices")
	public ResponseEntity<ExecuteTaskResponse> connectedDevices(@RequestBody ExecuteTaskRequest request) {
		log.info("Recieved request for connected devices details.");
		return ResponseEntity.ok().body(appiumAutomationService.execute(request));
	}

	@PostMapping("/api/m/sessions")
	public ResponseEntity<ExecuteTaskResponse> startSession(@RequestBody Map<String, String> capabilities) {
		return ResponseEntity.ok().body(appiumAutomationService.launch(capabilities));
	}

	@DeleteMapping("/api/m/sessions/{sessionId}")
	public ResponseEntity<ExecuteTaskResponse> endSession(@PathVariable("sessionId") String sessionId) {
		return ResponseEntity.ok().body(appiumAutomationService.close(sessionId));
	}

	@GetMapping("/api/m/sessions/{sessionId}")
	public ResponseEntity<ExecuteTaskResponse> scan(@PathVariable("sessionId") String sessionId) {
		return ResponseEntity.ok().body(appiumAutomationService.scanScreen(sessionId));
	}
	
	/* Added for agent unification implementation starts */

	@PostMapping("api/mobile/session")
	public ResponseEntity<ExecuteTaskResponse> startSession(@RequestBody String jsonRequest) {
		return ResponseEntity.ok().body(appiumAutomationService.launch(jsonRequest));
	}

	@PostMapping("api/mobile/session/pagesource")
	public ResponseEntity<ExecuteTaskResponse> scanDevice(@RequestBody String jsonRequest) {
		return ResponseEntity.ok().body(appiumAutomationService.scanDeviceScreen(jsonRequest));
	}
	@PostMapping("api/mobile/installedapps")
	public ResponseEntity<ExecuteTaskResponse> getInstalledApps(@RequestBody String jsonRequest) {
		return ResponseEntity.ok().body(appiumAutomationService.getInstalledApps(jsonRequest));
	}

	/* Added for agent unification implementation ends */

}
