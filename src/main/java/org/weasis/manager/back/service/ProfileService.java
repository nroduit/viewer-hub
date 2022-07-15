package org.weasis.manager.back.service;

import java.sql.SQLException;
import java.util.List;
import org.weasis.manager.back.model.WeasisProfile;

public interface ProfileService {

	List<WeasisProfile> readProfiles(String user) throws SQLException;

	List<WeasisProfile> getAllProfiles() throws SQLException;

}
