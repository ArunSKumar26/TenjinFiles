package com.yethi.tenjin.selenium.adapter.autolearner.legacy;

import com.yethi.tenjin.Location;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LocationLearningResult {
	private Location location;
	private LearningResult result;
	private String remarks;
	private int sequence;
}
