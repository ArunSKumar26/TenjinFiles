package com.yethi.tenjin.tasks.controller;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.yethi.tenjin.ApplicationUnderTest;
import com.yethi.tenjin.Function;
import com.yethi.tenjin.executor.ExecutorBlock;
import com.yethi.tenjin.executor.TestData;
import com.yethi.tenjin.sdk.plugins.PluginType;
import com.yethi.tenjin.sdk.tasks.TaskType;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskRequest;
import com.yethi.tenjin.tasks.model.WebCommandRequest;
import com.yethi.tenjin.tasks.service.TasksService;
import com.yethi.tenjin.utilities.AgentProperties;
import com.yethi.tenjin.utilities.JsonUtils;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@CrossOrigin("*")
@RestController
public class DesktopTaskController {

	private final TasksService tasksService;

	public DesktopTaskController(TasksService tasksService) {

		this.tasksService = tasksService;

	}

	@PostMapping("/api/desk/learn")
	public ResponseEntity<String> learn(@RequestBody String learneddata) {

		try {

			log.info("Assited learning initaited.");

			return ResponseEntity.ok().body(tasksService.handleLearnRequestFromDotNetServer(learneddata));

		} catch (Exception e) {

			log.error("Error in learn : ", e);

			return null;
		}

	}

}
