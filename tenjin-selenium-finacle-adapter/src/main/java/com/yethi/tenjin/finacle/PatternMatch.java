package com.yethi.tenjin.finacle;

public class PatternMatch {
	
	public boolean matchString(String stringToMatch, String pattern) {
		return matchString(stringToMatch, pattern, false);
	}

	public boolean matchString(String stringToMatch, String pattern,
			boolean ignoreCase) {

		if (pattern.equals("%")) {
			return true;
		}
		if (ignoreCase) {
			stringToMatch = stringToMatch.toLowerCase();
			pattern = pattern.toLowerCase();
		}

		String[] arrayPattern = pattern.split("%");

		if (pattern.endsWith("%")) {
			arrayPattern = addEmptyElementToArray(arrayPattern);
		}

		boolean result = true;

		for (int i = 0; i < arrayPattern.length; i++) {

			String currentPatter = arrayPattern[i];

			if (i != arrayPattern.length - 1) {

				if (stringToMatch.startsWith(currentPatter)) {
					currentPatter = currentPatter.replace("[", "\\[");
					currentPatter = currentPatter.replace("]", "\\]");
					stringToMatch = stringToMatch.replaceFirst(currentPatter,
							"");

					String nextPattern = arrayPattern[i + 1];
					if (!nextPattern.equals("")) {
						if (stringToMatch.contains(nextPattern)) {
							int indexOfPattern = stringToMatch
									.indexOf(nextPattern);
							stringToMatch = stringToMatch
									.substring(indexOfPattern);
						} else {
							result = false;
							break;
						}
					}

				} else {
					result = false;
					break;
				}
			} else {
				if (!pattern.endsWith("%")) {
					if (!stringToMatch.equals(currentPatter)) {
						result = false;
						break;
					}
				}
			}

		}

		return result;

	}

	private String[] addEmptyElementToArray(String[] arrayPattern) {
		int length = arrayPattern.length;
		String[] tempArray = new String[length + 1];

		for (int i = 0; i < arrayPattern.length; i++) {
			tempArray[i] = arrayPattern[i];
		}
		tempArray[length] = "";

		arrayPattern = tempArray;
		return arrayPattern;
	}

}
