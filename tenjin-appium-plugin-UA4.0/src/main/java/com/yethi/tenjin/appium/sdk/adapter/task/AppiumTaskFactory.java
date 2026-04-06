package com.yethi.tenjin.appium.sdk.adapter.task;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.reflections.Reflections;
import org.reflections.util.ConfigurationBuilder;
import com.yethi.tenjin.appium.sdk.adapter.AppiumApplication;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

/**
 * This class is to get and configure the respective adapter for the automation.
 */

@Slf4j
public class AppiumTaskFactory {

	private static List<TaskFactoryHelper> list;

	private AppiumTaskFactory() {
	}

	public static AppiumApplication createLauncherInstance(String adapter) {

		try {

			if (list != null) {

				Optional<TaskFactoryHelper> h = list.stream().filter(a -> a.getPackageName().endsWith(adapter))
						.findFirst();

				if (h.isPresent()) {

					return h.get().getAppiumApplication();

				}

			} else {

				list = new ArrayList<>(1);

			}

			Reflections reflections = new Reflections(new ConfigurationBuilder().forPackages("com", "org", "net")
					.addClassLoaders(Thread.currentThread().getContextClassLoader()));

			Set<Class<? extends AppiumApplication>> subTypes = reflections.getSubTypesOf(AppiumApplication.class);

			for (Class<? extends AppiumApplication> type : subTypes) {

				log.info(type.getName());

				String[] typeNameArray = type.getName().split("\\.");

				String finalPackageName = typeNameArray[typeNameArray.length - 2];

				if (finalPackageName.toLowerCase().endsWith(adapter.toLowerCase())) {

					Constructor<?> constructor = type.getConstructor();

					AppiumApplication instance = (AppiumApplication) constructor.newInstance();

					TaskFactoryHelper helper = new TaskFactoryHelper();

					helper.setAppiumApplication(instance);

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

	/**
	 * 
	 */
	public static void configAutAdapters() {
		try {

			if (list == null)
				list = new ArrayList<>(1);

			Reflections reflections = new Reflections(
					new ConfigurationBuilder().addClassLoaders(Thread.currentThread().getContextClassLoader()));

			Set<Class<? extends AppiumApplication>> subTypes = reflections.getSubTypesOf(AppiumApplication.class);
			
			for (Class<? extends AppiumApplication> type : subTypes) {
			
				log.info(type.getName());
				
				String[] typeNameArray = type.getName().split("\\.");
				
				String finalPackageName = typeNameArray[typeNameArray.length - 2];
				
				Constructor<?> constructor = type.getConstructor();
				
				AppiumApplication instance = (AppiumApplication) constructor.newInstance();
				
				TaskFactoryHelper helper = new TaskFactoryHelper();
				
				helper.setAppiumApplication(instance);
				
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
		
		private AppiumApplication appiumApplication;
		
		private String packageName;
	
	}

}
