package com.yethi.tenjin.appium.sdk.adapter.executor;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.remote.RemoteWebDriver;

import com.yethi.tenjin.appium.device.model.MobileDevice;
import com.yethi.tenjin.appium.sdk.adapter.AppiumApplication;
import com.yethi.tenjin.appium.sdk.adapter.executor.impl.BlockExecutorImpl;
import com.yethi.tenjin.executor.ExecutionStatus;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorBlock;
import com.yethi.tenjin.executor.ExecutorBlockOutput;
import com.yethi.tenjin.executor.ExecutorLocation;
import com.yethi.tenjin.sdk.exceptions.ExecutorException;
import com.yethi.tenjin.sdk.tasks.TaskType;

/**
 * This class defined to provide methods for automation execution.
 * 
 * @see #initialize()
 * @see #preExecution()
 * @see #postExecution()
 * @see #processApplicationOperation()
 * @see #prePageExecution(ExecutorBlock block)
 * @see #postPageExecution(ExecutorBlock block)
 * @see #preSingleRecordPageAreaExecution(ExecutorBlock block)
 * @see #postSingleRecordPageAreaExecution(ExecutorBlock block)
 * @see #preMultiRecordPageAreaExecution(ExecutorBlock block)
 * @see #postMultiRecordPageAreaExecution(ExecutorBlock block)
 * @see #preFieldExecution(ExecutorLocation screen, ExecutorAction action)
 * @see #postFieldExecution(ExecutorLocation screen, ExecutorAction action)
 * @see #processIterationStatus()
 * @see #checkForErrorMessage()
 * 
 * @author Virupaksha.VT
 *
 */
public abstract class ExecutorTaskAbstract {

	protected RemoteWebDriver driver;

	protected MobileDevice mobileDevice;

	protected CommonMethods commonMethods;

	/**
	 * 
	 * @param application
	 * @param mobileDevice
	 * @param executorBlocks
	 * @return
	 */
	public List<ExecutorBlockOutput> execute(AppiumApplication application, MobileDevice mobileDevice,
			List<ExecutorBlock> executorBlocks) {

		this.driver = application.getDriver();

		this.mobileDevice = mobileDevice;

		this.initialize();

		BlockExecutorImpl executingBlock = new BlockExecutorImpl();

		application.getExecutorTaskAbstract().preExecution();

		List<ExecutorBlockOutput> blocksOutPut = new ArrayList<>(1);

		for (ExecutorBlock block : executorBlocks) {

			this.commonMethods.navigateToPage(block);

			if (application.getTask().equalsIgnoreCase(TaskType.EXTRACT.task)
					&& block.getScreen().isMultiRecordBlock()) {
				// Need to implement
			} else {
				ExecutorBlockOutput output = executingBlock.execute(application, block);
				blocksOutPut.add(output);
				if (output.isTerminateRun()) {
					break;
				}
			}
		}

		application.getExecutorTaskAbstract().postExecution();

		return blocksOutPut;

	}

	/**
	 * Initialize the classes here. There is difference here as for execution
	 * application value doesn't come while constructor but during method call.
	 * Following classes needs to be initialized here:-<br>
	 * this.commonMethods = new CommonMethodsImpl(driverContext);<br>
	 * this.executionMethods = new IosExecutionMethodsImpl(this.driverContext); <br>
	 */
	public abstract void initialize() throws ExecutorException;

	/**
	 * Add Required Logic before starting with execution.
	 */
	public abstract void preExecution() throws ExecutorException;

	/**
	 * Add Required Logic after completing execution.
	 */
	public abstract void postExecution() throws ExecutorException;

	/**
	 * Add Application Operation specific Logic here.
	 */
	public abstract void processApplicationOperation() throws ExecutorException;

	/**
	 * Add Required Logic before starting the execution for the page.
	 */
	public abstract void prePageExecution(ExecutorBlock block) throws ExecutorException;

	/**
	 * Add Required Logic after the execution for the page is completed.
	 */
	public abstract void postPageExecution(ExecutorBlock block) throws ExecutorException;

	/**
	 * Add Required Logic before starting the execution for the Single Record
	 * page.<br>
	 * <br>
	 * Only logic specific to Single Record Page should be added here.
	 */
	public abstract void preSingleRecordPageAreaExecution(ExecutorBlock block) throws ExecutorException;

	/**
	 * Add Required Logic after the execution for the Single Record page is
	 * completed.<br>
	 * <br>
	 * Only logic specific to Single Record Page should be added here.
	 */
	public abstract void postSingleRecordPageAreaExecution(ExecutorBlock block) throws ExecutorException;

	/**
	 * Add Required Logic before starting the execution for the Multi Record
	 * page.<br>
	 * <br>
	 * Only logic specific to Multi Record Page should be added here.
	 */
	public abstract void preMultiRecordPageAreaExecution(ExecutorBlock block) throws ExecutorException;

	/**
	 * Add Required Logic after the execution for the Multi Record page is
	 * completed.<br>
	 * <br>
	 * Only logic specific to Multi Record Page should be added here.
	 */
	public abstract void postMultiRecordPageAreaExecution(ExecutorBlock block) throws ExecutorException;

	/**
	 * Add Required Logic before starting the execution for the field.
	 */
	public abstract void preFieldExecution(ExecutorLocation screen, ExecutorAction action) throws ExecutorException;

	/**
	 * Add Required Logic after the execution for the field is completed.
	 */
	public abstract void postFieldExecution(ExecutorLocation screen, ExecutorAction action) throws ExecutorException;

	/**
	 * Build the ExecutionStatus Status here. Following things are mandatory to be
	 * setup here:-<br>
	 * setMessage(value);<br>
	 * setResult("S/F");<br>
	 */
	public abstract ExecutionStatus processIterationStatus() throws ExecutorException;

	/**
	 * This method will check that if the exception occurred is because of any valid
	 * error message. And get that if there.
	 */
	public abstract String checkForErrorMessage();

}
