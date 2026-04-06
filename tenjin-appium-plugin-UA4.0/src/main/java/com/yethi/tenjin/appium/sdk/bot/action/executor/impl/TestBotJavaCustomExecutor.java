/**
 * 
 */
package com.yethi.tenjin.appium.sdk.bot.action.executor.impl;

import java.io.FileWriter;
import java.io.IOException;

import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

import lombok.extern.slf4j.Slf4j;

/**
 * @author yethi
 *
 */

@Slf4j
public class TestBotJavaCustomExecutor {

	private void saveCodeToFile(String code, String fileName) throws IOException {
		try (FileWriter fileWriter = new FileWriter(fileName)) {
			fileWriter.write(code);
		}
	}

	private void compileCode(String fileName) {
		JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
		int compilationResult = compiler.run(null, null, null, fileName);

		if (compilationResult == 0) {
			log.info("Compilation is successful.");
		} else {
			log.info("Compilation failed.");
		}
	}

}
