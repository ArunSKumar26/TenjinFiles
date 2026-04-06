package com.yethi.tenjin.selenium.tasks;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.reflections.Reflections;
import org.reflections.util.ConfigurationBuilder;

import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.sdk.selenium.SeleniumApplication;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SeleniumTaskFactory {

	private static List<TaskFactoryHelper> list;

	private SeleniumTaskFactory() {
	}

	public static Application createLauncherInstance(String adapter) {

		if (StringUtils.isEmpty(adapter)) {
			log.warn("No adapter specified. Default adapter will be used");
			return null;
		}

		try {

			if (list == null) {
				list = new ArrayList<>(1);
			} else {

				Optional<TaskFactoryHelper> h = list.stream().filter(a -> a.getPackageName().endsWith(adapter))
						.findFirst();

				if (h.isPresent()) {

					return h.get().getSeleniumApplication();

				}
			}

			Reflections reflections = new Reflections(new ConfigurationBuilder().forPackages("com", "org", "net")
					.addClassLoaders(Thread.currentThread().getContextClassLoader()));

			Set<Class<? extends SeleniumApplication>> subTypes = reflections.getSubTypesOf(SeleniumApplication.class);
			for (Class<? extends SeleniumApplication> type : subTypes) {
				log.info(type.getName());
				String[] typeNameArray = type.getName().split("\\.");
				String finalPackageName = typeNameArray[typeNameArray.length - 2];
				if (finalPackageName.toLowerCase().endsWith(adapter.toLowerCase())) {
					Constructor<?> constructor = type.getConstructor();
					SeleniumApplication instance = (SeleniumApplication) constructor.newInstance();
					TaskFactoryHelper helper = new TaskFactoryHelper();
					helper.setSeleniumApplication(instance);
					helper.setPackageName(finalPackageName);
					list.add(helper);
					return instance;
				}
			}

		} catch (Exception e) {
			log.error("ERROR initializing [{}] adapter", e);
			log.info("Could not initialize adapter for Automation Engine. Please contact support");
		}
		return null;
	}

	public static void configAutAdapters() {

		try {

			if (list == null)
				list = new ArrayList<>(1);

			Reflections reflections = new Reflections(
					new ConfigurationBuilder().addClassLoaders(Thread.currentThread().getContextClassLoader()));

			Set<Class<? extends SeleniumApplication>> subTypes = reflections.getSubTypesOf(SeleniumApplication.class);
			for (Class<? extends SeleniumApplication> type : subTypes) {
				log.info(type.getName());
				String[] typeNameArray = type.getName().split("\\.");
				String finalPackageName = typeNameArray[typeNameArray.length - 2];
				Constructor<?> constructor = type.getConstructor();
				SeleniumApplication instance = (SeleniumApplication) constructor.newInstance();
				TaskFactoryHelper helper = new TaskFactoryHelper();
				helper.setSeleniumApplication(instance);
				helper.setPackageName(finalPackageName);
				list.add(helper);
			}

		} catch (Exception e) {
			log.error("ERROR configuring [{}] adapters", e);
			log.info(
					"Could not configure adapters on bootstrap of agent for Automation Engine. Please contact support");
		}
	}

	@Data
	public static class TaskFactoryHelper {
		private SeleniumApplication seleniumApplication;
		private String packageName;
	}

}
