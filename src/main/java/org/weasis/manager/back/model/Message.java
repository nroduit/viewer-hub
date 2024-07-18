/*
 *
 *  * Copyright (c) 2022-2024 Weasis Team and other contributors.
 *  *
 *  * This program and the accompanying materials are made available under the terms of the Eclipse
 *  * Public License 2.0 which is available at https://www.eclipse.org/legal/epl-2.0, or the Apache
 *  * License, Version 2.0 which is available at https://www.apache.org/licenses/LICENSE-2.0.
 *  *
 *  * SPDX-License-Identifier: EPL-2.0 OR Apache-2.0
 *
 */

package org.weasis.manager.back.model;

import java.io.Serial;
import java.io.Serializable;

public class Message implements Serializable {

	@Serial
	private static final long serialVersionUID = -6985321657421271943L;

	private MessageLevel level;

	private MessageFormat format;

	private String text;

	public Message(MessageLevel level, MessageFormat format, String text) {
		this.level = level;
		this.format = format;
		this.text = text;
	}

	public MessageLevel getLevel() {
		return this.level;
	}

	public void setLevel(MessageLevel level) {
		this.level = level;
	}

	public MessageFormat getFormat() {
		return this.format;
	}

	public void setFormat(MessageFormat format) {
		this.format = format;
	}

	public String getText() {
		return this.text;
	}

	public void setText(String text) {
		this.text = text;
	}

}
