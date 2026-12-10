/*
 *  Copyright (c) 2022-2026 Weasis Team and other contributors.
 *
 *  This program and the accompanying materials are made available under the terms of the Eclipse
 *  Public License 2.0 which is available at https://www.eclipse.org/legal/epl-2.0, or the Apache
 *  License, Version 2.0 which is available at https://www.apache.org/licenses/LICENSE-2.0.
 *
 *  SPDX-License-Identifier: EPL-2.0 OR Apache-2.0
 *
 */

package org.viewer.hub.front.views.weasis.preference.application;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.viewer.hub.back.enums.TargetType;
import org.viewer.hub.back.model.*;
import org.viewer.hub.back.service.ApplicationPreferenceService;
import org.viewer.hub.back.service.ModuleService;
import org.viewer.hub.back.service.ProfileService;
import org.viewer.hub.back.service.TargetService;
import org.viewer.hub.front.views.weasis.preference.application.component.NameEntry;

import java.io.Serial;
import java.io.Serializable;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ApplicationPreferencesLogic implements Serializable {

	@Serial
	private static final long serialVersionUID = -9186033345057468854L;

	// INFO/ERROR MESSAGES
	private static final String MSG_ERROR_READING_USERS = "An error occurred while reading the targets";

	private static final String MSG_ERROR_READING_WEASIS_PROFILES = "An error occurred while reading the Weasis profiles";

	private static final String MSG_ERROR_READING_WEASIS_MODULES = "An error occurred while reading the Weasis modules";

	private static final String MSG_ERROR_READING_WEASIS_PREFERENCES = "An error occurred while reading the Weasis preferences";

	private static final String PROFILE = "Profile";

	private static final String MODULE = "Module";

	// VIEW
	private ApplicationPreferencesView view;

	// SERVICES

	private final ProfileService profileService;

	private final ModuleService moduleService;

	private final ApplicationPreferenceService applicationPreferenceService;

	private final TargetService targetService;

	/**
	 * Autowired constructor with parameters
	 * @param applicationPreferenceService Application Preference Service
	 * @param moduleService Module Service
	 * @param profileService Launch Profile Service
	 * @param targetService Target service
	 */
	@Autowired
	public ApplicationPreferencesLogic(ApplicationPreferenceService applicationPreferenceService,
			ModuleService moduleService, ProfileService profileService, TargetService targetService) {
		this.profileService = profileService;
		this.moduleService = moduleService;
		this.applicationPreferenceService = applicationPreferenceService;
		this.targetService = targetService;
		this.view = null;
	}

	public List<NameEntry> loadTargets() {
		try {
			return this.targetService.retrieveTargetsByType(TargetType.USER)
				.stream()
				.map(t -> new NameEntry(t.getId(), t.getName()))
				.collect(Collectors.toCollection(ArrayList::new));
		}
		catch (RuntimeException e) {
			this.notify(MessageLevel.ERROR, MSG_ERROR_READING_USERS);
			return new ArrayList<>();
		}
	}

	/**
	 * Load the preferences of the triplet user/profile/module
	 * @param user User name
	 * @param profileName Profile name
	 * @param moduleName Module name
	 * @return the preferences found, null if none
	 */
	public String loadPreferences(String user, String profileName, String moduleName) {
		try {
			return this.applicationPreferenceService.readWeasisPreferences(user, profileName, moduleName, true);
		}
		catch (SQLException | RuntimeException e) {
			this.notify(MessageLevel.ERROR, MSG_ERROR_READING_WEASIS_PREFERENCES);
			return null;
		}
	}

	public ApplicationPreferencesView getView() {
		return this.view;
	}

	public List<NameEntry> loadProfiles() {
		try {
			return this.profileService.retrieveAllProfiles()
				.stream()
				.map(p -> new NameEntry(p.getId(), p.getName()))
				.collect(Collectors.toCollection(ArrayList::new));
		}
		catch (SQLException e) {
			this.notify(MessageLevel.ERROR, MSG_ERROR_READING_WEASIS_PROFILES);
			return new ArrayList<>();
		}
	}

	public List<NameEntry> loadModules() {
		try {
			return this.moduleService.retrieveAllModules()
				.stream()
				.map(m -> new NameEntry(m.getId(), m.getName()))
				.collect(Collectors.toCollection(ArrayList::new));
		}
		catch (RuntimeException e) {
			this.notify(MessageLevel.ERROR, MSG_ERROR_READING_WEASIS_MODULES);
			return new ArrayList<>();
		}
	}

	public boolean saveProfile(NameEntry entry, String name) {
		return this.save(PROFILE, entry, () -> {
			if (entry.isNew()) {
				this.profileService.createProfile(name);
			}
			else {
				this.profileService.updateProfile(entry.getId(), name);
			}
		}, name);
	}

	public boolean saveModule(NameEntry entry, String name) {
		return this.save(MODULE, entry, () -> {
			if (entry.isNew()) {
				this.moduleService.createModule(name);
			}
			else {
				this.moduleService.updateModule(entry.getId(), name);
			}
		}, name);
	}

	public boolean deleteProfile(NameEntry entry) {
		return this.delete(PROFILE, entry, () -> this.profileService.deleteProfile(entry.getId()));
	}

	public boolean deleteModule(NameEntry entry) {
		return this.delete(MODULE, entry, () -> this.moduleService.deleteModule(entry.getId()));
	}

	public long countProfilePreferences(NameEntry entry) {
		return this.profileService.countPreferences(entry.getId());
	}

	public long countModulePreferences(NameEntry entry) {
		return this.moduleService.countPreferences(entry.getId());
	}

	public boolean isProfileNameAlreadyUsed(String name, Long excludedId) {
		return this.profileService.isNameAlreadyUsed(name, excludedId);
	}

	public boolean isModuleNameAlreadyUsed(String name, Long excludedId) {
		return this.moduleService.isNameAlreadyUsed(name, excludedId);
	}

	private boolean save(String label, NameEntry entry, Runnable saving, String name) {
		try {
			saving.run();
			this.notify(MessageLevel.SUCCESS,
					"%s '%s' has been %s".formatted(label, name, entry.isNew() ? "created" : "updated"));
			return true;
		}
		catch (IllegalArgumentException e) {
			this.notify(MessageLevel.ERROR, e.getMessage());
		}
		catch (RuntimeException e) {
			this.notify(MessageLevel.ERROR, "%s '%s' has not been saved".formatted(label, name));
		}
		return false;
	}

	private boolean delete(String label, NameEntry entry, Runnable deletion) {
		try {
			deletion.run();
			this.notify(MessageLevel.SUCCESS, "%s '%s' has been deleted".formatted(label, entry.getName()));
			return true;
		}
		catch (IllegalStateException e) {
			this.notify(MessageLevel.WARN, e.getMessage());
		}
		catch (RuntimeException e) {
			this.notify(MessageLevel.ERROR, "%s '%s' has not been deleted".formatted(label, entry.getName()));
		}
		return false;
	}

	private void notify(MessageLevel level, String text) {
		this.view.displayMessage(new Message(level, MessageFormat.TEXT, text), MessageType.NOTIFICATION_MESSAGE);
	}

	public void setView(ApplicationPreferencesView view) {
		this.view = view;
	}

}
