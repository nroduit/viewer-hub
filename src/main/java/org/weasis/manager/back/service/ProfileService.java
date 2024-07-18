package org.weasis.manager.back.service;

import org.weasis.manager.back.model.WeasisProfile;

import java.sql.SQLException;
import java.util.List;

public interface ProfileService {

	/**
	 * Returns the list of all Weasis Profiles for a User
	 * @param user User
	 * @return the list of all Weasis Profiles for a User
	 * @throws SQLException
	 */
	List<WeasisProfile> readProfiles(String user) throws SQLException;

	/**
	 * Get all profiles from DB and convert them into WeasisProfile object
	 * @return a List of WeasisProfile
	 * @throws SQLException
	 */
	List<WeasisProfile> getAllProfiles() throws SQLException;

}
