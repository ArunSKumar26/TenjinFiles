package com.yethi.tenjin.selenium.adapter.autolearner;

import java.util.ArrayList;
import java.util.List;

import com.yethi.tenjin.AppCredentials;
import com.yethi.tenjin.Function;
import com.yethi.tenjin.Location;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.sdk.adapter.CommonAttributes;
import com.yethi.tenjin.sdk.adapter.ErrorMessages;
import com.yethi.tenjin.sdk.adapter.GenericArguments;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskResponse;
import com.yethi.tenjin.selenium.utils.SwitchToLatestWindow;
import com.yethi.tenjin.utilities.AgentCommonUtils;
import com.yethi.tenjin.utilities.JsonUtils;

import lombok.extern.slf4j.Slf4j;

/**
 * @author Virupaksha.VT
 * 
 */
@Slf4j
public class AutoLearner {

	public ExecuteTaskResponse learn(AutoLearnerRequest request, Application application) {

		log.info("Auto learning initiated...");
		ExecuteTaskResponse response = new ExecuteTaskResponse();
		AppCredentials credentials = request.getCredentials();
		Function function = request.getFunction();

		GenericArguments args = GenericArguments.create();
		args.set(CommonAttributes.FUNCTION_CODE, function.getCode());
		args.set(CommonAttributes.MENU_PATH, function.getMenuPath());
		if (function.getUserDefinedValues() != null && !function.getUserDefinedValues().isEmpty()) {
			args.set(CommonAttributes.USERDEFINED_VALUES,
					AgentCommonUtils.processUserDefinedListofValuesToMap(function.getUserDefinedValues()));
		}

		List<AutoLearningBlocks> learnerBlocks = request.getBlocks();

		try {

			application.login(credentials.getUserName(), credentials.getPassword());

		} catch (Exception e) {
			log.error(e.getMessage());
			response.setResult(ActionResult.E);
			response.setRemarks(e.getMessage());
		}

		List<Location> locations = null;

		if (!Application.abortRun.get()) {

			locations = new ArrayList<>();

			try {

				application.navigateToFunction(args);

				AutoLearnActionExecutor executor = new AutoLearnActionExecutor();

				for (AutoLearningBlocks block : learnerBlocks) {

					Location loc = executor.executeAction(application, block);

					if (loc != null) {
						loc.setAppId(request.getApplication().getAppId());
						locations.add(loc);
					}

				}

			} catch (Exception e) {
				log.error(e.getMessage());
				response.setResult(ActionResult.E);
				response.setRemarks(ErrorMessages.INTERNAL_ERROR_MSG);
			}

		}

		try {

			application.recover();
			application.logout();
			application.destroy();

			if (Application.abortRun.get()) {
				response.setResult(ActionResult.A);
				response.setRemarks("Internal error please contact tenjin support.");
			} else {
				response.setResult(ActionResult.S);
				String outputData = JsonUtils.toJson(locations);
				response.setData(outputData);
			}

		} catch (Exception e) {
			log.error(e.getMessage());
			application.destroy();
			response.setResult(ActionResult.E);
			response.setRemarks("Internal error please contact tenjin support.");
		}

		SwitchToLatestWindow.clearWindowStack();
		Application.abortRun.set(false);

		return response;
	}

}
