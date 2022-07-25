package org.weasis.manager.back.service;

import java.sql.SQLException;
import org.weasis.manager.back.enums.OperationType;

public interface ApplicationPreferenceService {

	void createWeasisPreferences(String user, String profileName, String moduleName, String preferences)
			throws SQLException;

	String readWeasisPreferences(String user, String profileName, String moduleName, boolean prettyPrint)
			throws SQLException;

	String readWeasisPreferences(String user, String profileName, String moduleName) throws SQLException;

	OperationType updateWeasisPreferences(String user, String profileName, String moduleName, String preferences)
			throws SQLException;

}
