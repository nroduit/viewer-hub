package org.weasis.manager.back.service;

import org.weasis.manager.back.model.WeasisModule;

import java.sql.SQLException;
import java.util.List;

public interface ModuleService {

	/**
	 * Returns the list of all Weasis Modules found for a User and a Weasis Profile (name)
	 * @param user User
	 * @param profileName Profile Name
	 * @return the list of all Weasis Modules found for a User and a Weasis Profile
	 * @throws SQLException
	 */
	List<WeasisModule> readWeasisModules(String user, String profileName) throws SQLException;

}
