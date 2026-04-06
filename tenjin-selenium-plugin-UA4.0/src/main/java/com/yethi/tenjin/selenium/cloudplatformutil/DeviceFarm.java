package com.yethi.tenjin.selenium.cloudplatformutil;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Setter
@JsonIgnoreProperties
@Getter
public class DeviceFarm {
	

   private int id;
   private String deviceFarmId ;
   private String  providerName; 
   private String userName; 
   private String apiKey ;
   private String projectId ;
   private String projectKey;

}
