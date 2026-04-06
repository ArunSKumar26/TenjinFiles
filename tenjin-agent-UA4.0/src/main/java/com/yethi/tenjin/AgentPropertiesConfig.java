package com.yethi.tenjin;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

import com.yethi.tenjin.utilities.PathUtil;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AgentPropertiesConfig {

	private AgentPropertiesConfig() {
	}

	protected static void validateAgentPropertiesFile() {

		String rootPath = PathUtil.getInstance().getRootPath() + File.separator + "agent.properties";
		File agentFile = new File(rootPath);

		if (!agentFile.exists()) {

			String key = "agent.port";
			
			//default agent port
			String strPort = String.valueOf(7777);

			validateFileProperty(agentFile, key, strPort);

		}

	}

	protected static void validateFileProperty(File file, String key, String value) {

		try (FileOutputStream fos = new FileOutputStream(file);) {

			Properties props = new Properties();

			boolean status = file.createNewFile();

			if (status || file.exists()) {
				props.setProperty(key, value);
				props.store(fos, null);
			}

		} catch (IOException e) {
			log.error(e.getMessage());
		}
	}

}
