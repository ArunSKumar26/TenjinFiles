package com.yethi.tenjin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.yethi.tenjin.utilities.AgentProperties;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@SpringBootApplication
@EnableScheduling
public class TenjinAgentApplication {

	public static void main(String[] args) {
		log.info("\r\n" + "  _______         _ _                                  _   \r\n"
				+ " |__   __|       (_|_)           /\\                   | |  \r\n"
				+ "    | | ___ _ __  _ _ _ __      /  \\   __ _  ___ _ __ | |_ \r\n"
				+ "    | |/ _ \\ '_ \\| | | '_ \\    / /\\ \\ / _` |/ _ \\ '_ \\| __|\r\n"
				+ "    | |  __/ | | | | | | | |  / ____ \\ (_| |  __/ | | | |_ \r\n"
				+ "    |_|\\___|_| |_| |_|_| |_| /_/    \\_\\__, |\\___|_| |_|\\__|\r\n"
				+ "                _/ |                   __/ |               \r\n"
				+ "               |__/                   |___/                \r\n" + "");

		log.info("Tenjin Agent is getting started for you. Please wait...");

		if (!isOkayToStartup()) {
			log.error("tenjin.host and tenjin.automation.token properties are not set. Please set "
					+ "these properties in agent.properties file before starting the Agent. tenjin.host is the Tenjin URI and you can generate tenjin.automation.token while configuring your agent in Tenjin application.");
			System.exit(1); // Exit the application to indicate startup failure
		}

		SpringApplication.run(TenjinAgentApplication.class, args);
		log.info("Tenjin Agent successfully started..");
	}

	private static boolean isOkayToStartup() {

		AgentPropertiesConfig.validateAgentPropertiesFile();

		boolean pollingEnabled = Boolean.parseBoolean(AgentProperties.getProperty("polling.enabled"));
		if(pollingEnabled) {

			String token = AgentProperties.getProperty("tenjin.automation.token");
			String hostName = AgentProperties.getProperty("tenjin.host");
			
			return token != null && hostName != null;
		}

		return true;
	}

}
