package com.yethi.tenjin;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;

/**
 * @author Virupaksha.VT
 *
 */
@Component
public class TenjinJarInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

	@Override
	public void initialize(ConfigurableApplicationContext applicationContext) {

		try {
			TenjinClassLoader classLoader = new TenjinClassLoader(Thread.currentThread().getContextClassLoader());
			classLoader.loadExternalJars();
			Thread.currentThread().setContextClassLoader(classLoader);
		} catch (Exception e) {
			throw new IllegalStateException("Failed to load external dependecies", e);
		}

	}

}
