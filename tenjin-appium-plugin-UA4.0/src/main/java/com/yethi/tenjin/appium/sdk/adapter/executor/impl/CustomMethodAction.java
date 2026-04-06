package com.yethi.tenjin.appium.sdk.adapter.executor.impl;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import com.yethi.tenjin.Action;
import com.yethi.tenjin.appium.sdk.adapter.Application;
import com.yethi.tenjin.appium.sdk.adapter.exception.CustomMethodException;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorActionOutput;
import com.yethi.tenjin.executor.TJNCustomMethod;

import lombok.extern.slf4j.Slf4j;

/**
 * @author yethi
 *
 */
@Slf4j
public class CustomMethodAction {

	private static final Map<String, HelperClass> cachedMethods = new HashMap<>(1);

	private static CustomMethodAction instance;

	/**
	 * 
	 */
	protected CustomMethodAction() {

	}

	/**
	 * 
	 * @return
	 */
	public static CustomMethodAction getInstance() {

		if (instance == null)
			instance = new CustomMethodAction();

		return instance;
	}

	/**
	 * 
	 * @param application
	 * @param action
	 * @return
	 */
	public ExecutorActionOutput executeCustomMethod(Application application, ExecutorAction action) {

		action.getElement().setLabel("Custom Method");

		action.setAction(Action.CUSTOM);

		ExecutorActionOutput output = this.customAnnotatedMethodHandler(application, action);

		if (output != null)
			return output;

		output = new ExecutorActionOutput();

		output.setAction(action);

		output.setRemarks("Failed to locate custom method.");

		output.setResult(ActionResult.F);

		return output;
	}

	/**
	 * 
	 * @param application
	 * @param action
	 * @return
	 * @throws CustomMethodException
	 */

	private ExecutorActionOutput customAnnotatedMethodHandler(Application application, ExecutorAction action)
			throws CustomMethodException {

		ExecutorActionOutput output = null;

		try {

			String[] val = action.getData().split("\\(");

			String methodName = val[0];

			try {

				action.setData((action.getData().split("\\("))[1].split("\\)")[0]);

			} catch (ArrayIndexOutOfBoundsException e1) {

				log.info("{} for this method data is not provided.", methodName);

			}

			if (cachedMethods.containsKey(methodName)) {

				HelperClass h = cachedMethods.get(methodName);

				output = this.invokeCustomMethod(h.getObj(), h.getMethod(), application, action);

			} else {

				output = this.findAndInvokeMethod(application, action, methodName);

			}

		} catch (NoSuchFieldException | SecurityException | IllegalArgumentException | IllegalAccessException e) {

			throw new CustomMethodException(e.getMessage());

		}

		return output;

	}

	/**
	 * 
	 * @param application
	 * @param action
	 * @param methodName
	 * @return
	 * @throws NoSuchFieldException
	 * @throws SecurityException
	 * @throws IllegalArgumentException
	 * @throws IllegalAccessException
	 */
	private ExecutorActionOutput findAndInvokeMethod(Application application, ExecutorAction action, String methodName)
			throws NoSuchFieldException, SecurityException, IllegalArgumentException, IllegalAccessException {

		ExecutorActionOutput output = null;

		Optional<Method> method;

		Set<String> classesList = this.findClassesInFile(application);

		Iterator<?> classIterator = classesList.iterator();

		while (classIterator.hasNext()) {

			Class<?> c = null;

			String fullName = classIterator.next().toString();

			try {

				c = application.getClass().getClassLoader().loadClass(fullName);

			} catch (Exception e) {

				throw new CustomMethodException(e.getMessage());

			}

			if (c != null) {

				method = Arrays.stream(c.getDeclaredMethods()).filter(m -> m.isAnnotationPresent(TJNCustomMethod.class))
						.filter(m1 -> m1.getAnnotation(TJNCustomMethod.class).name().equalsIgnoreCase(methodName))
						.findFirst();

				if (method.isPresent()) {

					log.info("Performing action on custom method {}", methodName);

					Object obj;

					try {

						obj = c.getDeclaredConstructor().newInstance();

						output = this.invokeCustomMethod(obj, method.get(), application, action);

						cachedMethods.put(methodName, new HelperClass(obj, method.get()));

						break;

					} catch (InstantiationException | IllegalAccessException | InvocationTargetException
							| NoSuchMethodException e) {

						log.error("Not able to invoke custom method because of {}", e.getMessage());

					}

					log.error("{} custom method is not implemented", methodName);

					throw new CustomMethodException(methodName + "custom method is not implemented.");
				}
			}
		}

		return output;

	}

	/**
	 * 
	 * @param application
	 * @return
	 */
	private Set<String> findClassesInFile(Application application) {

		String packageName = application.getClass().getPackage().getName();

		try {

			Set<String> classes = new HashSet<>();

			URL[] urls = null;

			try {

				urls = ((URLClassLoader) application.getClass().getClassLoader()).getURLs();

				for (URL url : urls) {

					if (url.toString().startsWith("file:")) {

						String path = url.toString();

						URL jar = new URL(path);

						try (ZipInputStream zip = new ZipInputStream(jar.openStream());) {

							ZipEntry entry;

							while ((entry = zip.getNextEntry()) != null) {

								String className = entry.getName().replaceAll("[$].*", "").replaceAll("[.]class", "")
										.replace('/', '.');

								if (className.startsWith(packageName) && entry.getName().endsWith(".class")) {

									classes.add(className);

								}
							}
						}
					}
				}
			} catch (Exception e1) {

				log.debug("Couldn't get classes from files");

			}

			if (classes.isEmpty()) {

				classes = this.getClassesInPackage(application, packageName);

			}

			return classes;

		} catch (Exception e) {

			throw new CustomMethodException(e.getMessage());

		}

	}

	/**
	 * 
	 * @param application
	 * @param packageName
	 * @return
	 * @throws IOException
	 * @throws URISyntaxException
	 */
	private Set<String> getClassesInPackage(Application application, String packageName)
			throws IOException, URISyntaxException {

		Set<String> classes = new HashSet<>();

		try {

			URL resource = application.getClass().getClassLoader()
					.getResource(packageName.replace(".", File.separator));

			if (resource.getProtocol().equals("file")) {

				Path path = Paths.get(resource.toURI());

				try (Stream<Path> stream = Files.walk(path);) {

					stream.filter(p -> p.toString().endsWith(".class")).forEach(p -> {
						String className = packageName + "."
								+ path.relativize(p).toString().replace(File.separatorChar, '.').replace(".class", "");

						classes.add(className);

					});
				}
			}

		} catch (URISyntaxException e) {

			throw new CustomMethodException(e.getMessage());

		} catch (IOException e) {

			throw new CustomMethodException(e.getMessage());

		}

		return classes;
	}

	/**
	 * 
	 * @param obj
	 * @param method
	 * @param application
	 * @param action
	 * @return
	 */
	private ExecutorActionOutput invokeCustomMethod(Object obj, Method method, Application application,
			ExecutorAction action) {

		try {

			ExecutorActionOutput output = (ExecutorActionOutput) method.invoke(obj, application, action);

			if (output != null)
				return output;

			output = new ExecutorActionOutput();

			output.setAction(action);

			output.setRemarks("Method should be return ExecutorActionOutput");

			output.setResult(ActionResult.S);

			return output;

		} catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException e) {

			log.error("Could not able to call {} method.", e.getMessage());

			ExecutorActionOutput output = new ExecutorActionOutput();

			output.setAction(action);

			output.setRemarks(e.getMessage());

			output.setResult(ActionResult.F);

			return output;
		}
	}

	/**
	 * 
	 * @author yethi
	 *
	 */
	class HelperClass {
		private Object obj;
		private Method method;

		HelperClass(Object obj, Method method) {
			this.obj = obj;
			this.method = method;
		}

		/**
		 * @return the obj
		 */
		public Object getObj() {
			return obj;
		}

		/**
		 * @param obj the obj to set
		 */
		public void setObj(Object obj) {
			this.obj = obj;
		}

		/**
		 * @return the method
		 */
		public Method getMethod() {
			return method;
		}

		/**
		 * @param method the method to set
		 */
		public void setMethod(Method method) {
			this.method = method;
		}

	}
}
