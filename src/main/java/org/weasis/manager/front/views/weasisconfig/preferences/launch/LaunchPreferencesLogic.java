package org.weasis.manager.front.views.weasisconfig.preferences.launch;

import java.io.Serializable;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.enums.TargetType;
import org.weasis.manager.back.model.LaunchPreference;
import org.weasis.manager.back.model.LaunchPreferencesData;
import org.weasis.manager.back.model.Message;
import org.weasis.manager.back.model.MessageFormat;
import org.weasis.manager.back.model.MessageLevel;
import org.weasis.manager.back.model.MessageType;
import org.weasis.manager.back.model.WeasisConfig;
import org.weasis.manager.back.service.LaunchPreferenceService;
import org.weasis.manager.back.service.TargetService;

@Service
public class LaunchPreferencesLogic implements Serializable {

	private static final long serialVersionUID = 2273320449460333304L;

	private static final String MSG_ERROR_READING_PREFERENCE_OWNERS = "Une erreur est survenue lors de la lecture des utilisateurs/hosts";

	private static final String MSG_ERROR_READING_WEASIS_CONFIG = "Une erreur est survenue lors de la lecture des configs Weasis";

	private static final String MSG_ERROR_READING_WEASIS_PREFERENCES = "Une erreur est survenue lors de la lecture des préférences Weasis";

	private static final String MSG_ERROR_UPDATING_LAUNCH_PREFERENCES = "Une erreur est survenue lors de la mise à jour des préférences de lancement";

	private static final String MSG_INFO_UPDATING_LAUNCH_PREFERENCES = "La mise à jour des préférences de lancement a réussi";

	// VIEW
	private LaunchPreferencesView view;

	// SERVICES
	private final TargetService targetService;

	private final LaunchPreferenceService launchPreferenceService;

	/**
	 * Autowired constructor with parameters
	 * @param targetService Target Service
	 * @param launchPreferenceService Launch Preference Service
	 */
	@Autowired
	public LaunchPreferencesLogic(TargetService targetService, LaunchPreferenceService launchPreferenceService) {
		this.targetService = targetService;
		this.launchPreferenceService = launchPreferenceService;
		this.view = null;
	}

	public void viewOpened() {
		try {
			List<WeasisConfig> weasisConfigs = launchPreferenceService.getAllWeasisConfig();
			view.loadLaunchPreferenceConfigs(weasisConfigs);
		}
		catch (Exception e) {
			Message message = new Message(MessageLevel.ERROR, MessageFormat.TEXT, MSG_ERROR_READING_WEASIS_CONFIG);
			view.displayMessage(message, MessageType.NOTIFICATION_MESSAGE);
		}
	}

	/**
	 * Depending on the target type selected, call the service in order to retrieve the
	 * list of targets selected and load them in the view
	 * @param targetTypeSelected Type of target
	 */
	public void targetTypeSelected(TargetType targetTypeSelected) {
		try {
			List<TargetEntity> targets;
			switch (targetTypeSelected) {
				case USER:
					targets = targetService.retrieveTargetsByType(TargetType.USER);
					break;
				case HOST:
					targets = targetService.retrieveTargetsByType(TargetType.HOST);
					break;
				case USER_GROUP:
					targets = targetService.retrieveTargetsByType(TargetType.USER_GROUP);
					break;
				case HOST_GROUP:
					targets = targetService.retrieveTargetsByType(TargetType.HOST_GROUP);
					break;
				default:
					targets = new ArrayList<>();
					break;
			}
			view.loadTargets(targets);
		}
		catch (Exception e) {
			Message message = new Message(MessageLevel.ERROR, MessageFormat.TEXT, MSG_ERROR_READING_PREFERENCE_OWNERS);
			view.displayMessage(message, MessageType.NOTIFICATION_MESSAGE);
		}
	}

	public void targetSelected(TargetEntity target) {
		try {
			List<WeasisConfig> weasisConfigs;
			weasisConfigs = launchPreferenceService.getAllWeasisConfig();
			view.loadConfigs(weasisConfigs);
		}
		catch (Exception e) {
			Message message = new Message(MessageLevel.ERROR, MessageFormat.TEXT, MSG_ERROR_READING_WEASIS_CONFIG);
			view.displayMessage(message, MessageType.NOTIFICATION_MESSAGE);
		}
	}

	public void weasisConfigSelected(TargetEntity target, WeasisConfig selectedWeasisConfig) {
		try {
			LaunchPreferencesData preferences = launchPreferenceService.getLaunchPreferences(target,
					selectedWeasisConfig);
			view.loadLaunchPreferences(preferences);
		}
		catch (SQLException e) {
			Message message = new Message(MessageLevel.ERROR, MessageFormat.TEXT, MSG_ERROR_READING_WEASIS_PREFERENCES);
			view.displayMessage(message, MessageType.NOTIFICATION_MESSAGE);
		}
	}

	public void saveLaunchPreferences(LaunchPreferencesData previousLaunchPreferencesData,
			LaunchPreferencesData launchPreferencesData) {
		try {
			if (launchPreferencesData.getPreferenceLaunch() != previousLaunchPreferencesData.getPreferenceLaunch()) {
				String launchPreferenceName = LaunchPreference.LAUNCH_PREFERENCE_NAME_LAUNCH;
				Long launchPreferenceId = launchPreferenceService.getLaunchPreferedId(launchPreferenceName);
				if ((previousLaunchPreferencesData.getPreferenceLaunch() == null)
						&& (launchPreferencesData.getPreferenceLaunch() != null)) {
					// Create
					String launchPreferenceValue = launchPreferencesData.getPreferenceLaunch().getValue();
					LaunchPreference launchPreference = new LaunchPreference(launchPreferenceId, launchPreferenceName,
							launchPreferenceValue);
					launchPreferenceService.createLaunchPreference(launchPreferencesData.getTarget(),
							launchPreferencesData.getWeasisConfig(), launchPreference);
				}
				else if ((previousLaunchPreferencesData.getPreferenceLaunch() != null)
						&& (launchPreferencesData.getPreferenceLaunch() == null)) {
					// Delete
					launchPreferenceService.deleteLaunchPreference(previousLaunchPreferencesData.getTarget(),
							previousLaunchPreferencesData.getWeasisConfig(), launchPreferenceId);
				}
				else {
					// Update
					String launchPreferenceValue = launchPreferencesData.getPreferenceLaunch().getValue();
					LaunchPreference launchPreference = new LaunchPreference(launchPreferenceId, launchPreferenceName,
							launchPreferenceValue);
					launchPreferenceService.updateLaunchPreference(launchPreferencesData.getTarget(),
							launchPreferencesData.getWeasisConfig(), launchPreference);
				}
			}

			if (launchPreferencesData.getPreferenceConfig() != previousLaunchPreferencesData.getPreferenceConfig()) {
				String launchPreferenceName = LaunchPreference.LAUNCH_PREFERENCE_NAME_EXT_CONFIG;
				Long launchPreferenceId = launchPreferenceService.getLaunchPreferedId(launchPreferenceName);
				if ((previousLaunchPreferencesData.getPreferenceConfig() == null)
						&& (launchPreferencesData.getPreferenceConfig() != null)) {
					// Create
					String launchPreferenceValue = launchPreferencesData.getPreferenceConfig().getName();
					LaunchPreference launchPreference = new LaunchPreference(launchPreferenceId, launchPreferenceName,
							launchPreferenceValue);
					launchPreferenceService.createLaunchPreference(launchPreferencesData.getTarget(),
							launchPreferencesData.getWeasisConfig(), launchPreference);
				}
				else if ((previousLaunchPreferencesData.getPreferenceConfig() != null)
						&& (launchPreferencesData.getPreferenceConfig() == null)) {
					// Delete
					launchPreferenceService.deleteLaunchPreference(previousLaunchPreferencesData.getTarget(),
							previousLaunchPreferencesData.getWeasisConfig(), launchPreferenceId);
				}
				else {
					// Update
					String launchPreferenceValue = launchPreferencesData.getPreferenceConfig().getName();
					LaunchPreference launchPreference = new LaunchPreference(launchPreferenceId, launchPreferenceName,
							launchPreferenceValue);
					launchPreferenceService.updateLaunchPreference(launchPreferencesData.getTarget(),
							launchPreferencesData.getWeasisConfig(), launchPreference);
				}
			}

			if (!launchPreferencesData.getPreferenceVersion()
					.equals(previousLaunchPreferencesData.getPreferenceVersion())) {
				String launchPreferenceName = LaunchPreference.LAUNCH_PREFERENCE_NAME_VERSION;
				Long launchPreferenceId = launchPreferenceService.getLaunchPreferedId(launchPreferenceName);
				if ((previousLaunchPreferencesData.getPreferenceVersion() == null
						|| previousLaunchPreferencesData.getPreferenceVersion().isEmpty())
						&& (launchPreferencesData.getPreferenceVersion() != null
								&& !launchPreferencesData.getPreferenceVersion().isEmpty())) {
					// Create
					String launchPreferenceValue = launchPreferencesData.getPreferenceVersion();
					LaunchPreference launchPreference = new LaunchPreference(launchPreferenceId, launchPreferenceName,
							launchPreferenceValue);
					launchPreferenceService.createLaunchPreference(launchPreferencesData.getTarget(),
							launchPreferencesData.getWeasisConfig(), launchPreference);
				}
				else if ((previousLaunchPreferencesData.getPreferenceVersion() != null
						&& !previousLaunchPreferencesData.getPreferenceVersion().isEmpty())
						&& (launchPreferencesData.getPreferenceVersion() == null
								|| launchPreferencesData.getPreferenceVersion().isEmpty())) {
					// Delete
					launchPreferenceService.deleteLaunchPreference(previousLaunchPreferencesData.getTarget(),
							previousLaunchPreferencesData.getWeasisConfig(), launchPreferenceId);
				}
				else {
					// Update
					String launchPreferenceValue = launchPreferencesData.getPreferenceVersion();
					LaunchPreference launchPreference = new LaunchPreference(launchPreferenceId, launchPreferenceName,
							launchPreferenceValue);
					launchPreferenceService.updateLaunchPreference(launchPreferencesData.getTarget(),
							launchPreferencesData.getWeasisConfig(), launchPreference);
				}
			}

			Message message = new Message(MessageLevel.INFO, MessageFormat.TEXT, MSG_INFO_UPDATING_LAUNCH_PREFERENCES);
			view.displayMessage(message, MessageType.NOTIFICATION_MESSAGE);
		}
		catch (SQLException e) {
			Message message = new Message(MessageLevel.ERROR, MessageFormat.TEXT,
					MSG_ERROR_UPDATING_LAUNCH_PREFERENCES);
			view.displayMessage(message, MessageType.NOTIFICATION_MESSAGE);
		}
	}

	public LaunchPreferencesView getView() {
		return view;
	}

	public void setView(LaunchPreferencesView view) {
		this.view = view;
	}

}
