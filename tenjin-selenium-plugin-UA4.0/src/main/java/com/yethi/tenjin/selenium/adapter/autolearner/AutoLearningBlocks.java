package com.yethi.tenjin.selenium.adapter.autolearner;

import java.util.List;

import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorLocation;

import lombok.Data;

@Data
public class AutoLearningBlocks {
	private ExecutorLocation screen; 
	private List<ExecutorAction> actions;
}
