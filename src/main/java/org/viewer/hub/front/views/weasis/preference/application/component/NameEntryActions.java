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

package org.viewer.hub.front.views.weasis.preference.application.component;

import java.io.Serializable;
import java.util.List;

/**
 * Actions performed by a {@link NameEntryGridCard} on its backing table. The modification
 * methods are only used by editable cards.
 */
public interface NameEntryActions extends Serializable {

	/**
	 * @return all the entries of the table
	 */
	List<NameEntry> load();

	/**
	 * Called when the selection of the grid changes
	 * @param entry Entry selected, null when deselected
	 */
	void select(NameEntry entry);

	/**
	 * Create (id null) or rename an entry
	 * @param entry Entry to save
	 * @param name New name
	 * @return true if saved
	 */
	default boolean save(NameEntry entry, String name) {
		throw new UnsupportedOperationException();
	}

	/**
	 * Delete an entry
	 * @param entry Entry to delete
	 * @return true if deleted
	 */
	default boolean delete(NameEntry entry) {
		throw new UnsupportedOperationException();
	}

	/**
	 * @param entry Entry
	 * @return number of preferences using the entry
	 */
	default long countPreferences(NameEntry entry) {
		throw new UnsupportedOperationException();
	}

	/**
	 * @param name Name to check
	 * @param excludedId Id of the entry to exclude (null for a new entry)
	 * @return true if another entry already has this name
	 */
	default boolean isNameAlreadyUsed(String name, Long excludedId) {
		throw new UnsupportedOperationException();
	}

}
