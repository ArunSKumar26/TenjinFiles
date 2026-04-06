package com.yethi.tenjin.tasks.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.yethi.tenjin.sdk.plugin.database.bot.models.SdkBotDBConnModule;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskRequest;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskResponse;
import com.yethi.tenjin.tasks.service.DataBaseAutomationService;

import lombok.extern.slf4j.Slf4j;

/**
 * @author Virupaksha.VT
 *
 */
@CrossOrigin("*")
@RestController
@Slf4j
public class DataBaseTaskController {

	private final DataBaseAutomationService dataBaseAutomationService;

	public DataBaseTaskController(DataBaseAutomationService dataBaseAutomationService) {
		this.dataBaseAutomationService = dataBaseAutomationService;
	}

	@PostMapping("/task/test")
	public ResponseEntity<ExecuteTaskResponse> testConnection(@RequestBody ExecuteTaskRequest request) {
		log.info("Database connection test initaited");
		return ResponseEntity.ok().body(dataBaseAutomationService.testConnection(request));
	}

	/* Implemented for TenjinOnline request handling for agent unification starts */

//	@PostMapping("/command/dbstatus")
	@PostMapping(value = "/command/dbstatus", consumes = { "multipart/form-data" })
	public ResponseEntity<String> testDBconnection(@ModelAttribute SdkBotDBConnModule request) {
		log.info("Database connection test initaited");
		return ResponseEntity.ok().body(dataBaseAutomationService.testDBconnection(request));
	} 

	@PostMapping("/command/dbcolumns")
	public ResponseEntity<String> getAllColumnName(@RequestBody String request) {
		log.info("Fetching all column name task initiated");
		return ResponseEntity.ok().body(dataBaseAutomationService.getAllColumnName(request));
	}

	/* Implemented for TenjinOnline request handling for agent unification ends */

}
