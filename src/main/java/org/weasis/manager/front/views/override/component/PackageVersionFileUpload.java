package org.weasis.manager.front.views.override.component;

import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;

public class PackageVersionFileUpload extends Upload {

	private MemoryBuffer memoryBuffer;

	public PackageVersionFileUpload() {
		super();
		this.memoryBuffer = new MemoryBuffer();
		this.setReceiver(this.memoryBuffer);
		this.setDropLabel(new Span(
				"Drag and drop your file here: weasis-native.zip for importing a new package version (please fill version on the left), weasis-i18n-dist-X.X.X-SNAPSHOT.zip for importing i18n"));
	}

	public MemoryBuffer getMemoryBuffer() {
		return memoryBuffer;
	}

	public void setMemoryBuffer(MemoryBuffer memoryBuffer) {
		this.memoryBuffer = memoryBuffer;
	}

}
