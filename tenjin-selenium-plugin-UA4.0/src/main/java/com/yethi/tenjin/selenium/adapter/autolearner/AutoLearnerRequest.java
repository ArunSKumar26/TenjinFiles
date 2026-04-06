package com.yethi.tenjin.selenium.adapter.autolearner;

import java.util.List;

import com.yethi.tenjin.AppCredentials;
import com.yethi.tenjin.ApplicationUnderTest;
import com.yethi.tenjin.Function;

import lombok.Data;

@Data
public class AutoLearnerRequest {
	private ApplicationUnderTest application;
	private Function function;
	private AppCredentials credentials;
	private List<AutoLearningBlocks> blocks;
}
