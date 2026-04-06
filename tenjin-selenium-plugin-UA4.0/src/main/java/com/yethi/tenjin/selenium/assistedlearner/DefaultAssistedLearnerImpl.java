package com.yethi.tenjin.selenium.assistedlearner;

import com.yethi.tenjin.agent.executor.ExecutionStatus;
import com.yethi.tenjin.sdk.adapter.GenericArguments;
import com.yethi.tenjin.sdk.exceptions.ExecutorException;
import com.yethi.tenjin.sdk.selenium.SeleniumApplication;

/**
 * @author Virupaksha.VT
 *
 */
public class DefaultAssistedLearnerImpl extends SeleniumApplication {


	@Override
	public void login(String username, String password, GenericArguments args) {
		/* Default implementation */
	}

	@Override
	public void navigateToFunction(GenericArguments args) {
		/* Default implementation */
	}

	@Override
	public ExecutionStatus postExecution() throws ExecutorException {
		return null;
	}

	@Override
	public void recover(GenericArguments args) {
		/* Default implementation */
	}

	@Override
	public void logout(GenericArguments args) {
		/* Default implementation */
	}

	@Override
	protected void registerCustomElementTypes() {
		/* Default implementation */
	}

}
