package com.yethi.tenjin.appium.device.model;

import java.io.BufferedReader;
import java.util.List;

import lombok.Data;

@Data
public class ShellCommandResponse {
	
	BufferedReader reader;
	List<String> result;

}
