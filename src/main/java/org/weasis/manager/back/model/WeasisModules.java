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

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import java.util.List;
import java.util.Objects;

@JacksonXmlRootElement(localName = "weasisModules")
public class WeasisModules {

	@JacksonXmlProperty(localName = "weasisModule")
	@JacksonXmlElementWrapper(useWrapping = false)
	List<WeasisModule> weasisModules;

	public WeasisModules(List<WeasisModule> weasisModules) {
		this.weasisModules = weasisModules;
	}

	public List<WeasisModule> getWeasisModules() {
		return this.weasisModules;
	}

	public void setWeasisModules(List<WeasisModule> weasisModules) {
		this.weasisModules = weasisModules;
	}

	@Override
	public boolean equals(Object o) {

		if (this == o) {
			return true;
		}
		if (o == null || this.getClass() != o.getClass()) {
			return false;
		}
		WeasisModules that = (WeasisModules) o;
		return Objects.equals(this.weasisModules, that.weasisModules);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.weasisModules);
	}

}
