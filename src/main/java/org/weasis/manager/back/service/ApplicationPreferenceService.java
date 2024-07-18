package org.weasis.manager.back.service;

import org.weasis.manager.back.enums.OperationType;

import java.sql.SQLException;

public interface ApplicationPreferenceService {

	/**
	 * Add new Weasis Preferences
	 * @param user User identifier
	 * @param profileName Weasis Profile
	 * @param moduleName Weasis Module
	 * @param preferences Preferences
	 * @throws SQLException
	 */
	void createWeasisPreferences(String user, String profileName, String moduleName, String preferences)
			throws SQLException;

	/**
	 * Returns the Preferences for a User, a Weasis Profile and a Weasis Module OR null if
	 * no preferences is found If no module name is transmitted then we assume that the
	 * request concerns the Weasis Application (module=weasis)
	 * @param user User identifier
	 * @param profileName Weasis Profile
	 * @param moduleName Weasis Module
	 * @param prettyPrint Pretty Print flag
	 * @return the Preferences for a User, a Weasis Profile and a Weasis Module OR null if
	 * no preferences is found
	 * @throws SQLException
	 */
	String readWeasisPreferences(String user, String profileName, String moduleName, boolean prettyPrint)
			throws SQLException;

	String readWeasisPreferences(String user, String profileName, String moduleName) throws SQLException;

	/**
	 * Updates Weasis Preferences If no module name is transmitted then we assume that the
	 * request concerns the Weasis Application (module=weasis) If User doesn't exists in
	 * the DB, preferences are inserted in the DB under this new user If Profile doesn't
	 * exists in the DB, If Module doesn't exists in the DB,
	 * @param user User identifier
	 * @param profileName Weasis Profile
	 * @param moduleName Weasis Module
	 * @param preferences
	 * @throws SQLException
	 */
	OperationType updateWeasisPreferences(String user, String profileName, String moduleName, String preferences)
			throws SQLException;

}
