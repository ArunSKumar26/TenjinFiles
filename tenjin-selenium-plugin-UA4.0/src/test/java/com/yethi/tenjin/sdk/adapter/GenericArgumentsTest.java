package com.yethi.tenjin.sdk.adapter;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class GenericArgumentsTest {
	
	GenericArguments args = GenericArguments.create();

	@Test
	void testPutAndGet() {
		args.set(CommonAttributes.USERNAME, "sriram");
		Assertions.assertEquals("sriram", args.get(CommonAttributes.USERNAME));
	}
	
	@Test
	void testGetAsString() {
		args.set(CommonAttributes.MENU_PATH, 332L);
		
		Assertions.assertEquals("332", args.getAsString(CommonAttributes.MENU_PATH));
	}
	
}
