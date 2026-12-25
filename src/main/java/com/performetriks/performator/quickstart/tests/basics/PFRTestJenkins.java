package com.performetriks.performator.quickstart.tests.basics;

import java.time.Duration;

import com.performetriks.performator.base.PFRConfig;
import com.performetriks.performator.base.PFRTest;
import com.performetriks.performator.executors.PFRExecStandard;
import com.performetriks.performator.quickstart.globals.Globals;
import com.performetriks.performator.quickstart.globals.Globals.Environment;
import com.performetriks.performator.quickstart.usecase.UsecaseExampleHSR;
import com.performetriks.performator.quickstart.usecase.UsecaseExampleSLA;
import com.xresch.hsr.base.HSRConfig;
import com.xresch.xrutils.annotation.XRDiscoverable;

import ch.qos.logback.classic.Level;

/***************************************************************************
 * This example a basic test with two standard scenarios
 * 
 * Copyright Owner: Performetriks GmbH, Switzerland
 * License: MIT License
 * 
 * @author Reto Scheiwiller
 * 
 ***************************************************************************/
@XRDiscoverable
public class PFRTestJenkins extends PFRTest {

	private static final String LOG_LEVEL = "LogLevel";
	private static final String DO_EXAMPLE = "doExample";
	private static final String DURATION = "Duration";
	private static final String LOAD_PERCENT = "LoadPercent";
	private static final String ENVIRONMENT = "environment";
	private static final String MYUSER = "MYUSER";

	public PFRTestJenkins() {
		

		//-----------------------------------------------------
    	// Define Parameters for this Test
		// These parameters will read their value from different
		// source, what allows for flexible definition as needed.
		// Priority:
		// Param Value >> CLI Argument >> Env Variable >> Default Value >> XRValue.newNull()
		PFRConfig.addParamText(MYUSER, null, "Name of the user.");
		PFRConfig.addParamText(ENVIRONMENT, "DEV", "Environment to run the test against.");
		PFRConfig.addParamNumber(LOAD_PERCENT, 10, "Load multiplier in percentage, '100' is '100%'.");
		PFRConfig.addParamNumber(DURATION, 2, "Test Duration in minutes.");
		PFRConfig.addParamBoolean(DO_EXAMPLE, true, "Example boolean parameter.");
		PFRConfig.addParamSelect(LOG_LEVEL, "INFO", "Test Duration in minutes.")
						.addOption("TRACE")
						.addOption("INFO")
						.addOption("WARN")
						.addOption("ERROR")
						.addOption("OFF")
						;
		
		//--------------------------------------
    	// Read the Parameters
		String myUser = PFRConfig.paramAsString(MYUSER);
        int percent = PFRConfig.paramAsInt(LOAD_PERCENT);
        int durationMinutes = PFRConfig.paramAsInt(DURATION);

        String logLevelString = PFRConfig.paramAsString(LOG_LEVEL);
        Level logLevel = Level.toLevel(logLevelString);
        
        String environmentString = PFRConfig.paramAsString(ENVIRONMENT);
        Environment environment = Environment.valueOf(environmentString);
		
		//--------------------------------------
    	// Alternative: Read Environment Variables
		// directly
		//String myUser = System.getenv("MYUSER");

		//--------------------------------------
    	// Alternative: Read System Properties directly
//        int percent = Integer.getInteger("LoadPercent", 10);
//        int durationMinutes = Integer.getInteger("Duration", 2);
//
//        String logLevelString = System.getProperty("LogLevel", "INFO");
//        Level logLevel = Level.toLevel(logLevelString);
//        
//        String environmentString = System.getProperty("Environment", "DEV");
//        Environment environment = Environment.valueOf(environmentString);
		
        //--------------------------------------
    	// Add HSR Properties
        HSRConfig.addProperty("[Jenkins] myUser", myUser);
        HSRConfig.addProperty("[Jenkins] percent", ""+ percent);
        HSRConfig.addProperty("[Jenkins] durationMinutes", ""+ durationMinutes);
        HSRConfig.addProperty("[Jenkins] logLevel", logLevelString);
        HSRConfig.addProperty("[Jenkins] environmentString", environmentString);
        
    	//--------------------------------------
    	// Print Parameters

        System.out.println("============== Jenkins Parameters ==============");
        System.out.println("myUser:       " 	 + myUser);
        System.out.println("Environment:       " + environment);
        System.out.println("Workload Percent:  " + percent);
        System.out.println("Duration Minutes:  " + durationMinutes);
        System.out.println("Log Level:         " + logLevel);
        System.out.println("================================================");
        
    	//--------------------------------------
    	// Setup and Run Test

		Globals.jenkinsInitialization(true, environment);
		HSRConfig.setLogLevelRoot(logLevel);

		this.add(new PFRExecStandard(UsecaseExampleHSR.class, 50, 12000, 0, 5).percent(percent) );
		this.add(new PFRExecStandard(UsecaseExampleSLA.class)
						.users(5)
						.execsHour(2000)
						.rampUp(2) 
						.offset(20)
						.percent(percent)
					);
		
		this.maxDuration(Duration.ofMinutes(durationMinutes));
		this.gracefulStop(Duration.ofMinutes(1));
		
	}

}
