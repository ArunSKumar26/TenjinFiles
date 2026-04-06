package com.yethi.tenjin;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.server.ConfigurableWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import com.yethi.tenjin.utilities.PathUtil;

import lombok.extern.slf4j.Slf4j;

/**
 * @author Virupaksha.VT
 *
 */

@Configuration
@PropertySource(value = "file:./agent.properties", ignoreResourceNotFound = true)
@Slf4j
public class ServerPortCustomizer implements WebServerFactoryCustomizer<ConfigurableWebServerFactory> {

	@Value("${agent.port:7777}")
	private int port;

	@Override
	public void customize(ConfigurableWebServerFactory factory) {

		factory.setPort(port);

		String key = "agent.port";
		String strPort = String.valueOf(port);

		this.verifyStartUpPort(key, strPort);
		this.verifyForExtension(key, strPort);

	}

	private void verifyStartUpPort(String key, String value) {

		String rootPath = PathUtil.getInstance().getRootPath() + File.separator + "agent.properties";
		File agentFile = new File(rootPath);
		Properties props = new Properties();

		if (!agentFile.exists()) {

			try (FileOutputStream fos = new FileOutputStream(agentFile);) {

				boolean status = agentFile.createNewFile();

				if (status || agentFile.exists()) {
					props.setProperty(key, value);
					props.store(fos, null);
				}

			} catch (IOException e) {
				log.error(e.getMessage());
			}
		}

	}

	private void verifyForExtension(String key, String value) {

		String extFilePath = PathUtil.getInstance().getExtensionPath() + File.separator + "tjn.properties";
		File extFile = new File(extFilePath);
		Properties props = new Properties();
		boolean flag = false;

		if (extFile.exists()) {

			try (FileInputStream fis = new FileInputStream(extFile);) {

				props.load(fis);

				if (value.equals(props.get(key))) {
					flag = true;
				}

			} catch (IOException e) {
				log.error(e.getMessage());
			}
		} else {
			try {
				extFile.createNewFile();
			} catch (IOException e) {
			}
		}

		if (!flag) {
			try (FileOutputStream fos = new FileOutputStream(extFile);) {

				if (extFile.exists()) {
					props.setProperty(key, value);
					props.store(fos, null);
				}

			} catch (IOException e) {
				log.error(e.getMessage());
			}
		}
	}
}
