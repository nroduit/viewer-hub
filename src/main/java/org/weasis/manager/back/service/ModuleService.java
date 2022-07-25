package org.weasis.manager.back.service;

import java.sql.SQLException;
import java.util.List;
import org.weasis.manager.back.model.WeasisModule;

public interface ModuleService {

	List<WeasisModule> readWeasisModules(String user, String profileName) throws SQLException;

}
