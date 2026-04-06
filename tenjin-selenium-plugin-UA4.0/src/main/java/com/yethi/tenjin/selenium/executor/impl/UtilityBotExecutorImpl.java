package com.yethi.tenjin.selenium.executor.impl;

import java.util.List;

import com.yethi.tenjin.AppCredentials;
import com.yethi.tenjin.Function;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorBlock;
import com.yethi.tenjin.executor.ExecutorBlockOutput;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.sdk.adapter.CommonAttributes;
import com.yethi.tenjin.sdk.adapter.GenericArguments;
import com.yethi.tenjin.sdk.exceptions.ExecutorException;
import com.yethi.tenjin.selenium.executor.ActionsExecutor;
import com.yethi.tenjin.utilities.AgentCommonUtils;

/**
 * @author Virupaksha.VT
 *
 */

public class UtilityBotExecutorImpl {

	private ActionsExecutor botActionsExecutor;

	public UtilityBotExecutorImpl() {
		super();
	}

	public UtilityBotExecutorImpl(ActionsExecutor botActionsExecutor) {

		this.botActionsExecutor = botActionsExecutor;

	}

	public void login(AppCredentials credentials, Application application) throws ExecutorException {

		application.login(credentials.getUserName(), credentials.getPassword());

	}

	public ExecutorBlockOutput login(List<ExecutorAction> actions, Application application) throws ExecutorException {

		ExecutorBlock block = new ExecutorBlock();
		block.setActions(actions);
		return this.botActionsExecutor.executeActionSequence(application, block);

	}

	public void navigate(Function function, Application application) throws ExecutorException {

		GenericArguments args = GenericArguments.create();

		args.set(CommonAttributes.FUNCTION_CODE, function.getCode());
		args.set(CommonAttributes.MENU_PATH, function.getMenuPath());

		if (function.getUserDefinedValues() != null && !function.getUserDefinedValues().isEmpty()) {
			args.set(CommonAttributes.USERDEFINED_VALUES,
					AgentCommonUtils.processUserDefinedListofValuesToMap(function.getUserDefinedValues()));
		}

		application.navigateToFunction(args);

	}

	public void recovery(Application application) throws ExecutorException {

		application.recover();

	}

	public ExecutorBlockOutput recovery(List<ExecutorAction> actions, Application application)
			throws ExecutorException {

		ExecutorBlock block = new ExecutorBlock();
		block.setActions(actions);
		return this.botActionsExecutor.executeActionSequence(application, block);

	}

	public void logout(Application application) throws ExecutorException {

		application.logout();

	}

	public ExecutorBlockOutput logout(List<ExecutorAction> actions, Application application) throws ExecutorException {

		ExecutorBlock block = new ExecutorBlock();
		block.setActions(actions);
		return this.botActionsExecutor.executeActionSequence(application, block);

	}

}
