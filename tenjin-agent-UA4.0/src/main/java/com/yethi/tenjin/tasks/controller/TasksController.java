package com.yethi.tenjin.tasks.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskRequest;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskResponse;
import com.yethi.tenjin.tasks.TaskInitializedResponse;
import com.yethi.tenjin.tasks.service.TasksService;

import lombok.extern.slf4j.Slf4j;

@CrossOrigin("*")
@RestController
@Slf4j
public class TasksController {

	private final TasksService agentTaskService;

	public TasksController(TasksService agentTaskService) {
		this.agentTaskService = agentTaskService;
	}

	@GetMapping("/health")
	public ResponseEntity<Void> healthCheck() {
		log.info("Agent health check request recieved...");
		return ResponseEntity.ok().build();
	}

	@PostMapping("/task")
	public ResponseEntity<TaskInitializedResponse> executeTask(@RequestBody ExecuteTaskRequest taskRequest) {
		log.info("Recieved task request");
		return ResponseEntity.ok().body(agentTaskService.runTask(taskRequest));
	}

	@DeleteMapping("/sessions")
	public ResponseEntity<ExecuteTaskResponse> deleteSession(@RequestBody ExecuteTaskRequest request) {
		log.info("Session end request accepted.");
		return ResponseEntity.ok().body(agentTaskService.abortTask(request));
	}

}
