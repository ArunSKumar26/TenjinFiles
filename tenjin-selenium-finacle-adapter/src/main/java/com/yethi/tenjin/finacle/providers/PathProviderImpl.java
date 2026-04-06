package com.yethi.tenjin.finacle.providers;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import com.yethi.tenjin.Location;
import com.yethi.tenjin.agent.learner.StandardLocationType;
import com.yethi.tenjin.finacle.generic.GenericMethods;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.sdk.providers.PathProvider;
import com.yethi.tenjin.sdk.providers.impl.DefaultPathProvider;
import lombok.extern.slf4j.Slf4j;
import java.util.ArrayList;
import java.util.List;
@Slf4j
public class PathProviderImpl extends DefaultPathProvider implements PathProvider{
	
	//PreviosLocation preciousloc= new PreviosLocation();
		List<String> previous = new ArrayList<String>();
		
		String screentitle;

		public PathProviderImpl(Application application) {

			super(application);

		}

		@Override
		public List<Location> getPathsFrom(Location currentLocation) {
		    
			List<Location> locs = new ArrayList<Location>();
			List<WebElement> tabPage = null;
			if (currentLocation.getType().equalsIgnoreCase("page") && !currentLocation.getType().equalsIgnoreCase("tab")) {
				try {
					tabPage = application.getDriver().findElements(By.xpath(".//td[@class='activetab1']/a|.//td[@class='activetab2']/a"));
					if (tabPage.size() != 0) {
						for (int i = 0; i < tabPage.size(); i++) {
							WebElement tab = tabPage.get(i);
							screentitle = tab.getText();
							if(currentLocation.getName().equalsIgnoreCase(screentitle)) {
								break;
							}
							Location loc = new Location();
							loc.setType("tab");
							loc.setTitle(screentitle);
							loc.setIndexLocation(false);
							locs.add(loc);
						}

					} else if(GenericMethods.tabToLearn.toLowerCase().startsWith("@@newpage")){
						Thread.sleep(5000);
						GenericMethods.tabToLearn = "";
						GenericMethods.MRBNumber=0;
						//GenericMethods.switchToFrame(application.getDriver());
						Location loc = new Location();
						loc.setType(StandardLocationType.PAGE.toString());
						String  screenTitle  = application.getDriver().findElement(By.className("page-heading")).getText();
						loc.setTitle(screenTitle);
						loc.setIndexLocation(false);
						locs.add(loc);
					}
				} catch (Exception e) {
					
				}

			}
			else if(GenericMethods.tabToLearn.toLowerCase().startsWith("@@newpage")){
				//Thread.sleep(5000);
				GenericMethods.tabToLearn = "";
				GenericMethods.MRBNumber=0;
				//GenericMethods.switchToFrame(application.getDriver());
				Location loc = new Location();
				loc.setType(StandardLocationType.PAGE.toString());
				String  screenTitle  = application.getDriver().findElement(By.className("page-heading")).getText();
				loc.setTitle(screenTitle);
				loc.setIndexLocation(false);
				locs.add(loc);
			}
			
			else if (currentLocation.getType().equalsIgnoreCase("tab")) {
				try {
					tabPage = application.getDriver().findElements(By.xpath(".//td[@class='activetab2']/a|.//td[@class='activetab1']/a"));
				} catch (Exception e) {
	            }
				if (tabPage.size() != 0) {
					for (int i = 0; i < tabPage.size(); i++) {
						WebElement tab = tabPage.get(i);
						screentitle = tab.getText();
						if(currentLocation.getName().equalsIgnoreCase(screentitle)) {     //cmnted out on 07/12/2023
							break;
						}
						Location loc = new Location();
						loc.setType("tab");
						loc.setTitle(screentitle);
						loc.setIndexLocation(false);
						//	if (!previous.contains(screentitle))
						locs.add(loc);

					}

				} 
			}else if(currentLocation.getType().equalsIgnoreCase("wizard")) {
				String  screenTitle  = application.getDriver().findElement(By.className("page-heading")).getText();
				Location loc = new Location();
				loc.setType("wizard");
				loc.setTitle(screenTitle);
				if(!currentLocation.getName().equalsIgnoreCase(screenTitle.trim())) {
					loc.setIndexLocation(true);
					locs.add(loc);
				}
			}
			return locs;
		}

		@Override
		public void navigateToPath(Location path) {
			if(path.getType().equalsIgnoreCase("tab")) {
				GenericMethods.MRBNumber=0;
			}
		}

	
}
