package com.yethi.tenjin.tasks;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

import com.yethi.tenjin.plugins.SamplePlugin;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;

import com.yethi.tenjin.sdk.exceptions.BridgeException;
import com.yethi.tenjin.sdk.tasks.Task;
import com.yethi.tenjin.tasks.exception.PluginException;

import lombok.extern.slf4j.Slf4j;

/**
 * @author Sriram Sridharan
 * @author Virupaksha.Vt
 *
 */
@Component
@Slf4j
public class PluginFactory {

	private static final String ERROR_INITIATING_PLUGIN = "Error initiating plugin {} --> {}";

	private final ConfigurableApplicationContext applicationContext;

	public PluginFactory(ConfigurableApplicationContext applicationContext) {
		this.applicationContext = applicationContext;
	}

	/**
	 * Returns an implementation of {@link Task} for the specified plugin
	 * 
	 * @param plugin Fully qualified class name for the {@link Task} implementation.
	 *               For Ex: (com.abc.xyz.TaskImpl)
	 * @return the implementation of {@link Task}
	 */
	public Task getPlugin(String plugin) {

		if("SamplePlugin".equals(plugin)) {
			return new SamplePlugin();
		}

		try {

			Class<?> pluginClass = applicationContext.getClassLoader().loadClass(plugin);

			Constructor<?> constructor = pluginClass.getConstructor();
			return (Task) constructor.newInstance();

		} catch (ClassNotFoundException | NoSuchMethodException | InvocationTargetException e) {
			log.error(ERROR_INITIATING_PLUGIN, plugin, e.getMessage());
			throw new PluginException(
					"Could not initialize the required plugin. Please ensure the plugin is installed properly.");
		} catch (SecurityException | InstantiationException | IllegalAccessException | IllegalArgumentException e) {
			log.error(ERROR_INITIATING_PLUGIN, plugin, e.getMessage());
			throw new BridgeException(
					"Could not initialize the required plugin due to an internal error. Please contact support.");
		}

	}

}
