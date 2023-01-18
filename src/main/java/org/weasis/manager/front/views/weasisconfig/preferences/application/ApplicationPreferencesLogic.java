package org.weasis.manager.front.views.weasisconfig.preferences.application;

import java.io.Serializable;
import java.sql.SQLException;
import java.util.List;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.model.Message;
import org.weasis.manager.back.model.MessageFormat;
import org.weasis.manager.back.model.MessageLevel;
import org.weasis.manager.back.model.MessageType;
import org.weasis.manager.back.model.WeasisModule;
import org.weasis.manager.back.model.WeasisProfile;
import org.weasis.manager.back.service.ApplicationPreferenceService;
import org.weasis.manager.back.service.ApplicationPreferenceUserService;
import org.weasis.manager.back.service.ModuleService;
import org.weasis.manager.back.service.ProfileService;

@Service
public class ApplicationPreferencesLogic implements Serializable {

	private static final long serialVersionUID = 1L;

	// INFO/ERROR MESSAGES
	private static final String MSG_ERROR_READING_USERS = "Une erreur est survenue lors de la lecture des utilisateurs Weasis";

	private static final String MSG_ERROR_READING_WEASIS_PROFILES = "Une erreur est survenue lors de la lecture des profils Weasis";

	private static final String MSG_ERROR_READING_WEASIS_MODULES = "Une erreur est survenue lors de la lecture des modules Weasis";

	private static final String MSG_ERROR_READING_WEASIS_PREFERENCES = "Une erreur est survenue lors de la lecture des préférences Weasis";

	// VIEW
	private ApplicationPreferencesView view;

	// SERVICES
	private final ApplicationPreferenceUserService applicationPreferenceUserService;

	private final ProfileService profileService;

	private final ModuleService moduleService;

	private final ApplicationPreferenceService applicationPreferenceService;

	/**
	 * Autowired constructor with parameters
	 * @param applicationPreferenceService Application Preference Service
	 * @param applicationPreferenceUserService User Service
	 * @param moduleService Module Service
	 * @param profileService Launch Profile Service
	 */
	@Autowired
	public ApplicationPreferencesLogic(ApplicationPreferenceService applicationPreferenceService,
			ApplicationPreferenceUserService applicationPreferenceUserService, ModuleService moduleService,
			ProfileService profileService) {
		this.applicationPreferenceUserService = applicationPreferenceUserService;
		this.profileService = profileService;
		this.moduleService = moduleService;
		this.applicationPreferenceService = applicationPreferenceService;
		this.view = null;
	}

	public void viewOpened() {
		try {
			List<TargetEntity> users = applicationPreferenceUserService.readAllUsers();
			view.displayUsersField(users);
		}
		catch (SQLException e) {
			Message message = new Message(MessageLevel.ERROR, MessageFormat.TEXT, MSG_ERROR_READING_USERS);
			view.displayMessage(message, MessageType.NOTIFICATION_MESSAGE);
		}
	}

	public void userSelection(@Valid TargetEntity user) {
		try {
			List<WeasisProfile> weasisProfiles = profileService.readProfiles(user.getName());
			view.displayWeasisProfilesField(weasisProfiles);
		}
		catch (SQLException e) {
			Message message = new Message(MessageLevel.ERROR, MessageFormat.TEXT, MSG_ERROR_READING_WEASIS_PROFILES);
			view.displayMessage(message, MessageType.NOTIFICATION_MESSAGE);
		}
	}

	public void weasisProfileSelection(@Valid TargetEntity user, WeasisProfile weasisProfile) {
		try {
			List<WeasisModule> weasisModules = moduleService.readWeasisModules(user.getName(), weasisProfile.getName());
			view.displayWeasisModulesField(weasisModules);
		}
		catch (SQLException e) {
			Message message = new Message(MessageLevel.ERROR, MessageFormat.TEXT, MSG_ERROR_READING_WEASIS_MODULES);
			view.displayMessage(message, MessageType.NOTIFICATION_MESSAGE);
		}
	}

	public void weasisModuleSelection(@Valid TargetEntity user, WeasisProfile weasisProfile,
			WeasisModule weasisModule) {
		try {
			String preferences = applicationPreferenceService.readWeasisPreferences(user.getName(),
					weasisProfile.getName(), weasisModule.getName(), true);

			if (preferences == null) {
				preferences = "No preferences found!";
			}

			view.displayPreferencesField(preferences);
		}
		catch (SQLException e) {
			Message message = new Message(MessageLevel.ERROR, MessageFormat.TEXT, MSG_ERROR_READING_WEASIS_PREFERENCES);
			view.displayMessage(message, MessageType.NOTIFICATION_MESSAGE);
		}
	}

	public ApplicationPreferencesView getView() {
		return view;
	}

	public void setView(ApplicationPreferencesView view) {
		this.view = view;
	}

}
