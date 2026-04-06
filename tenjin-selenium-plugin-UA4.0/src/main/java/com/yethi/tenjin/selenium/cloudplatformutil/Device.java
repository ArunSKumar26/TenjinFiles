package com.yethi.tenjin.selenium.cloudplatformutil;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;

@Getter
@JsonIgnoreProperties
public class Device {

	private String platformName;
	private boolean cloudDevice;
	private boolean cloudBrowser;
	private String cloudProviderName;
	private String os;
	private String browser;
	private String browserVersion;

}
