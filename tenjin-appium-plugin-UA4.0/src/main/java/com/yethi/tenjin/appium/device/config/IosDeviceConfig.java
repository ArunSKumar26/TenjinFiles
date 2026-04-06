package com.yethi.tenjin.appium.device.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;

import org.apache.commons.io.IOUtils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yethi.tenjin.appium.sdk.adapter.exception.DeviceScanException;
import com.yethi.tenjin.appium.util.ToolsPathUtil;

/**
 * To configure the ios Device for the automation
 * 
 * @author yethi
 *
 */

public class IosDeviceConfig {

	public Iterator<JsonNode> getDevices() throws DeviceScanException, JsonProcessingException {

		String devices = this
				.runDeviceCommand(new String[] { ToolsPathUtil.getInstance().getIosConfigApp(), "list", "--json" });

		ObjectMapper mapper = new ObjectMapper();

		JsonNode jsonNode = mapper.readTree(devices);

		return jsonNode.elements();
	}

	/**
	 * 
	 * @param udid
	 * @return
	 * @throws DeviceScanException
	 * @throws JsonProcessingException
	 */
	
	public JsonNode getDeviceNode(String udid) throws DeviceScanException, JsonProcessingException {

		String device = this.runDeviceCommand(
				new String[] { ToolsPathUtil.getInstance().getIosConfigApp(), "--udid", udid, "info", "--json" });

		ObjectMapper mapper = new ObjectMapper();

		return mapper.readTree(device);
	}

	/**
	 * 
	 * @param command
	 * @return
	 * @throws DeviceScanException
	 */
	
	public String runDeviceCommand(String[] command) throws DeviceScanException {

		ProcessBuilder pb = new ProcessBuilder();
		
		pb.command(command);

		String stdOut;
		
		String stdError;
		
		Process proc = null;
		
		try {
			
			proc = pb.start();
			
			stdOut = IOUtils.toString(proc.getInputStream(), StandardCharsets.UTF_8);
			
			stdError = IOUtils.toString(proc.getErrorStream(), StandardCharsets.UTF_8);
	
		} catch (IOException e) {
		
			throw new DeviceScanException(e.getMessage());
		
		} finally {
		
			if (proc != null)
				proc.destroy();
		}

		if (!stdError.isEmpty())
			throw new DeviceScanException(stdError);

		return stdOut;

	}

}
