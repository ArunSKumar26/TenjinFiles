package com.yethi.tenjin.appium.sdk.adapter.session.models;

import java.util.List;

import com.yethi.tenjin.ApplicationUnderTest;

import lombok.Data;

@Data
public class MobileSessionModel {

	ApplicationUnderTest app;
	List<Capability> cap;
	boolean isWebView;
}
