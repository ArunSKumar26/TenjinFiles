package com.yethi.tenjin;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarInputStream;

import org.apache.tomcat.util.compat.JreCompat;

/**
 * @author Virupaksha.VT
 *
 */
public class TenjinClassLoader extends URLClassLoader {

	static {
		if (!JreCompat.isGraalAvailable()) {
			ClassLoader.registerAsParallelCapable();
		}
	}

	public TenjinClassLoader(ClassLoader classLoader) {
		super(new URL[] {}, classLoader);
	}

	public void loadExternalJars() throws IOException {

		String rootPath = System.getProperty("user.dir") + File.separator + "agent";

		String plugins = rootPath + File.separator + "plugins" + File.separator;

		this.loadJars(plugins);

		String adapters = rootPath + File.separator + "adapters" + File.separator;

		this.loadJars(adapters);

	}

	private void loadJars(String path) throws IOException {
		File folder = new File(path);
		if (folder.exists() && folder.isDirectory()) {
			File[] jarFiles = folder.listFiles((dir, name) -> name.endsWith(".jar"));
			if (jarFiles != null) {
				for (File jarFile : jarFiles) {
					this.loadNestedJars(jarFile);
					addURL(jarFile.toURI().toURL());
				}
			}
		}
	}

	@Override
	public URL getResource(String name) {
		URL resourceUrl = findResource(name);

		if (resourceUrl == null) {
			resourceUrl = super.getResource(name);
		}

		return resourceUrl;
	}

	private void loadNestedJars(File mainJarFile) throws IOException {

		String mainJarPath = mainJarFile.getAbsolutePath();
		String rootPath = System.getProperty("user.dir");

		String libPath = rootPath + File.separator + "lib";

		File libDir = new File(libPath);

		if (!libDir.exists()) {
			libDir.mkdirs();
			libDir.deleteOnExit();
		}

		List<File> nestedJarsDir = new ArrayList<>(1);

		try (JarInputStream jarInputStream = new JarInputStream(new FileInputStream(mainJarPath))) {
			JarEntry entry;
			while ((entry = jarInputStream.getNextJarEntry()) != null) {
				if (entry.getName().endsWith(".jar")) {
					String jarName = entry.getName();
					File outputFile = new File(libDir, jarName.substring(jarName.lastIndexOf("/") + 1));
					try (FileOutputStream fos = new FileOutputStream(outputFile)) {
						byte[] buffer = new byte[1024];
						int bytesRead;
						while ((bytesRead = jarInputStream.read(buffer)) != -1) {
							fos.write(buffer, 0, bytesRead);
						}
					}

					nestedJarsDir.add(outputFile);
				}
			}
		}

		this.loadNestedJars(nestedJarsDir);
	}

	private void loadNestedJars(List<File> nestedJarsDir) throws MalformedURLException {

		for (File jarFile : nestedJarsDir) {
			addURL(jarFile.toURI().toURL());
		}

	}

}
