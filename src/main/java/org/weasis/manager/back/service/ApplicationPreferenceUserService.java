package org.weasis.manager.back.service;

import java.sql.SQLException;
import java.util.List;
import org.weasis.manager.back.entity.TargetEntity;

public interface ApplicationPreferenceUserService {

	List<TargetEntity> readAllUsers() throws SQLException;

}
