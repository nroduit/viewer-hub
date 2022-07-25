package org.weasis.manager.back.util;

import java.time.Duration;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;
import org.weasis.manager.back.constant.MDCConstants;
import org.weasis.manager.back.constant.MDCMessages;

public class MDCUtil {

	private static final String MDC_LOGTYPE_APP = "APP"; // Log of type Application

	private static final String MDC_LOGTYPE_WSCALL = "WS"; // Log of type Call External
															// Web Service

	private static final String MDC_LOGTYPE_DATABASE = "DB"; // Log of type Database
																// Operation

	private static final String MDC_LOGTYPE_FILESYSTEM = "FS"; // Log of type File System
																// Operation

	private static final String MDC_LOGTYPE_DICOM = "DICOM"; // Log of type Dicom Network
																// Operation

	private static final Marker FATAL = MarkerFactory.getMarker("FATAL");

	private static final int MAX_PARAMETERS = 10;

	private MDCUtil() {
	}

	// APPLICATION LEVEL
	// --------------------------------------------------------------------------

	// APPLICATION START LOGGING
	public static void startApplicationInitLogging() {
		putLogTypeInMDC(MDC_LOGTYPE_APP);
		putServiceInMDC("Application Start");
	}

	public static void endApplicationInitLogging(Instant tStart, boolean isSuccessful, Logger logger, Throwable e) {
		putDurationInMDC(tStart);
		log(logger, isSuccessful, MDCMessages.MSG_APPLICATION_START_SUCCEEDED, MDCMessages.MSG_APPLICATION_START_FAILED,
				e, true);
		MDC.clear();
	}

	// APPLICATION STOP LOGGING
	public static void startApplicationStopLogging() {
		putLogTypeInMDC(MDC_LOGTYPE_APP);
		putServiceInMDC("Application Stop");
	}

	public static void endApplicationStopLogging(Instant tStart, boolean isSuccessful, Logger logger, Throwable e) {
		putDurationInMDC(tStart);
		log(logger, isSuccessful, MDCMessages.MSG_APPLICATION_STOP_SUCCEEDED, MDCMessages.MSG_APPLICATION_STOP_FAILED,
				e, false);
		MDC.clear();
	}

	// APPLICATION WS LOGGING
	public static void startWSLogging(String service, String clientIP, String callingComponent, String... parameters) {
		putLogTypeInMDC(MDC_LOGTYPE_APP);
		putServiceInMDC(service);
		putClientInMDC(clientIP);
		putComponentInMDC(callingComponent);
		putParametersInMDC(parameters);
	}

	public static void endWSLogging(Instant tStart, boolean isSuccessful, Logger logger, String errorMsg, Throwable e) {
		putDurationInMDC(tStart);
		log(logger, isSuccessful, MDCMessages.MSG_WS_SUCCEEDED, MDCMessages.MSG_WS_FAILED + " (" + errorMsg + ")", e,
				false);
		MDC.clear();
	}

	// OTHER LEVELS
	// -------------------------------------------------------------------------------

	// CALLS TO EXTERNAL WEB SERVICES
	public static void startWSCallLogging(String service, String... parameters) {
		putLogTypeInMDC(MDC_LOGTYPE_WSCALL);
		putSubServiceInMDC(service);
		putParametersInMDC(parameters);
	}

	public static void endWSCallLogging(Instant tStart, boolean isSuccessful, Logger logger, String errorMsg,
			Throwable e) {
		putDurationInMDC(tStart);
		log(logger, isSuccessful, MDCMessages.MSG_WS_CALL_SUCCEEDED,
				MDCMessages.MSG_WS_CALL_FAILED + " (" + errorMsg + ")", e, false);

		removeSubServiceInMDC();
		// parameters
	}

	// DATABASE OPERATIONS
	public static void startDBOperationLogging(String service, String... parameters) {
		putLogTypeInMDC(MDC_LOGTYPE_DATABASE);
		putSubServiceInMDC(service);
		putParametersInMDC(parameters);
	}

	public static void endDBOperationLogging(Instant tStart, boolean isSuccessful, Logger logger, Throwable e) {
		putDurationInMDC(tStart);
		log(logger, isSuccessful, MDCMessages.MSG_DB_OPERATION_SUCCEEDED, MDCMessages.MSG_DB_OPERATION_FAILED, e,
				false);

		putLogTypeInMDC(MDC_LOGTYPE_APP);
		removeSubServiceInMDC();
		// parameters
	}

	// DATABASE POOL INIT
	public static void startDBPoolInitLogging() {
		putLogTypeInMDC(MDC_LOGTYPE_DATABASE);
		putSubServiceInMDC("Database pool initialisation");
	}

	public static void endDBPoolInitLogging(Instant tStart, boolean isSuccessful, Logger logger, Throwable e) {
		putDurationInMDC(tStart);
		log(logger, isSuccessful, MDCMessages.MSG_DB_POOL_INITIALISATION_SUCCEEDED,
				MDCMessages.MSG_DB_POOL_INITIALISATION_FAILED, e, true);

		putLogTypeInMDC(MDC_LOGTYPE_APP);
		removeSubServiceInMDC();
	}

	// DATABASE POOL CLOSE
	public static void startDbPoolCloseLogging() {
		putLogTypeInMDC(MDC_LOGTYPE_DATABASE);
		putSubServiceInMDC("Database pool close");
	}

	public static void endDBPoolCloseLogging(Instant tStart, boolean isSuccessful, Logger logger, Throwable e) {
		putDurationInMDC(tStart);
		log(logger, isSuccessful, MDCMessages.MSG_DB_POOL_CLOSED, MDCMessages.MSG_DB_FREEING_DB_POOL_ERROR, e, false);

		putLogTypeInMDC(MDC_LOGTYPE_APP);
		removeSubServiceInMDC();
	}

	// PROPERTIES LOADING
	public static void startPropertiesLoadingLogging() {
		putLogTypeInMDC(MDC_LOGTYPE_FILESYSTEM);
		putSubServiceInMDC("Properties loading");
	}

	public static void endPropertiesLoadingLogging(Instant tStart, boolean isSuccessful, Logger logger, Throwable e) {
		putDurationInMDC(tStart);
		log(logger, isSuccessful, MDCMessages.MSG_PROPERTIES_LOADING_SUCCEEDED,
				MDCMessages.MSG_PROPERTIES_LOADING_FAILED, e, true);

		putLogTypeInMDC(MDC_LOGTYPE_APP);
		removeSubServiceInMDC();
	}

	// DICOM NETWORK OPERATION LOGGING
	public static void startDicomNetworkLogging(String service, String... parameters) {
		putLogTypeInMDC(MDC_LOGTYPE_DICOM);
		putSubServiceInMDC(service);
		putParametersInMDC(parameters);
	}

	public static void endDicomNetworkLogging(Instant tStart, boolean isSuccessful, Logger logger, String errorMsg,
			Throwable e) {
		putDurationInMDC(tStart);
		log(logger, isSuccessful, MDCMessages.MSG_DICOM_NETWORK_OP_SUCCEEDED,
				MDCMessages.MSG_DICOM_NETWORK_OP_FAILED + " (" + errorMsg + ")", e, false);

		putLogTypeInMDC(MDC_LOGTYPE_APP);
		removeSubServiceInMDC();
		// parameters
	}

	private static void putLogTypeInMDC(String logType) {
		if (logType != null) {
			MDC.put(MDCConstants.MDC_LOGTP, logType);
		}
	}

	private static void putServiceInMDC(String service) {
		if (service != null) {
			MDC.put(MDCConstants.MDC_SERVICE, service);
		}
	}

	private static void putSubServiceInMDC(String subService) {
		if (subService != null) {
			MDC.put(MDCConstants.MDC_SUBSERVICE, subService);
		}
	}

	private static void putClientInMDC(String client) {
		if (client != null) {
			MDC.put(MDCConstants.MDC_CLIENT, client);
		}
	}

	private static void putComponentInMDC(String component) {
		if (component != null) {
			MDC.put(MDCConstants.MDC_COMPONENT, component);
		}
	}

	private static void putDurationInMDC(Instant tStart) {
		MDC.put(MDCConstants.MDC_DURATION, Long.toString(Duration.between(tStart, Instant.now()).toMillis()));
	}

	private static void putParametersInMDC(String... parameters) {
		int index = 0;
		for (String parameter : parameters) {
			if (index < MAX_PARAMETERS) {
				if (parameter != null) {
					MDC.put(MDCConstants.MDC_PARAMS[index], parameter);
				}
				index++;
			}
		}
	}

	private static void removeSubServiceInMDC() {
		MDC.remove(MDCConstants.MDC_SUBSERVICE);
	}

	private static void log(Logger logger, boolean isSuccessful, String successMessage, String errorMessage,
			Throwable e, boolean isFatal) {
		if (isSuccessful) {
			logger.info(successMessage);
		}
		else {
			if (isFatal) {
				logger.error(FATAL, errorMessage, e);
			}
			else {
				logger.error(errorMessage, e);
			}
		}
	}

}
