package com.yethi.tenjin.selenium.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;

import com.yethi.tenjin.utilities.MathOperationActions;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ActionExecutorImpl_util {

	public String getDataValueProcessed(String data) throws Exception {

		data = stepRuntimeValueSubstitutor(data);

		if (!StringUtils.isBlank(data)) {
			if (data.startsWith("==")) {
				return new MathOperationActions().mathExpressionEvaluator(data.replace("==", ""));

			} else if (data.toLowerCase().startsWith("@@math(")) {

				MathOperationActions mathOperationActions = new MathOperationActions();

				String expression = mathOperationActions.removeMathWrappers(data);
				return mathOperationActions.mathExpressionEvaluator(expression);
			}
		}

		return data;

	}

	private String stepRuntimeValueSubstitutor(String expression) {

//	Pattern pattern = Pattern.compile("<<(.*?)>>");
		Pattern pattern = Pattern.compile("<<([^<>]*)>>");
		Matcher matcher = pattern.matcher(expression);

		List<String> values = new ArrayList<>();

		while (matcher.find()) {
			values.add(matcher.group(1));
		}

		if (!values.isEmpty()) {
			for (String value : values) {

				String referencevalue = StepRuntimeValues.getRunTimeValue(value);

				if (!StringUtils.isEmpty(referencevalue)) {
					expression = expression.replaceFirst(Pattern.quote(value),
							Matcher.quoteReplacement(referencevalue));
				} else {
					return null;
				}
			}

			expression = expression.replaceAll("<<([^<>]*)>>", "$1");
		}

		return expression;

	}

}
