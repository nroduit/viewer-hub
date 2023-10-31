package org.weasis.manager.front.components;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import org.weasis.manager.back.model.Message;
import org.weasis.manager.back.model.MessageLevel;
import org.weasis.manager.back.model.MessageType;

import java.io.Serial;

/**
 * Un MessageBox peut être affiché sous forme d'une notification ou alors dans une
 * fenêtre.
 */

@JsModule("@polymer/iron-icons/iron-icons.js")
@CssImport(value = "./styles/message-box.css")
public class MessageBox extends Composite<Div> {

	@Serial
	private static final long serialVersionUID = 8311860285796401834L;

	private static final String CLASSNAME_INFO = "info";

	private static final String CLASSNAME_SUCCESS = "success";

	private static final String CLASSNAME_WARN = "warn";

	private static final String CLASSNAME_ERROR = "error";

	private static final String ICONS_COLLECTION = "icons";

	private static final String INFO_OUTLINE_ICON = "info-outline";

	private static final String WARNING_ICON = "warning";

	private static final String ERROR_OUTLINE_ICON = "error-outline";

	public static final int DURATION_MSG_INFO_SUCCESS = 5000;

	public static final int DURATION_MSG_ERROR = 10000;

	// UI COMPONENTS
	private HorizontalLayout layout;

	private Div titleDiv;

	private Div contentDiv;

	private Icon icon;

	// DATA
	private Message message;

	private MessageType type;

	public MessageBox(MessageType type) {
		this.type = type;

		createMessageBox();
		createLayout();
		createTitleDiv();
		createContentDiv();

		layout.add(titleDiv, contentDiv);

		getContent().add(layout);
	}

	public MessageBox(Message message, MessageType type) {
		this.message = message;
		this.type = type;

		createMessageBox();
		createLayout();
		createTitleDiv();
		createContentDiv();

		layout.add(titleDiv, contentDiv);

		getContent().add(layout);
	}

	public void setMessage(Message message) {
		this.message = message;

		updateLayout();
		updateTitleDiv();
		updateContentDiv();
	}

	private void createMessageBox() {
		getContent().addClassName("message-box");
	}

	private void createLayout() {
		layout = new HorizontalLayout();
		layout.addClassName("message-box-layout");
		if (type == MessageType.EMBEDDED_MESSAGE) {
			layout.addClassName("message-box-layout-with-margin");
		}

		if (message != null) {
			if (MessageLevel.INFO == message.getLevel()) {
				layout.addClassName(CLASSNAME_INFO);
			}
			else if (MessageLevel.SUCCESS == message.getLevel()) {
				layout.addClassName(CLASSNAME_SUCCESS);
			}
			else if (MessageLevel.WARN == message.getLevel()) {
				layout.addClassName(CLASSNAME_WARN);
			}
			else if (MessageLevel.ERROR == message.getLevel()) {
				layout.addClassName(CLASSNAME_ERROR);
			}
		}
	}

	private void createTitleDiv() {
		titleDiv = new Div();
		titleDiv.addClassName("message-box-title");

		if (message != null) {
			if (MessageLevel.INFO == message.getLevel()) {
				titleDiv.addClassName(CLASSNAME_INFO);
			}
			else if (MessageLevel.SUCCESS == message.getLevel()) {
				titleDiv.addClassName(CLASSNAME_SUCCESS);
			}
			else if (MessageLevel.WARN == message.getLevel()) {
				titleDiv.addClassName(CLASSNAME_WARN);
			}
			else if (MessageLevel.ERROR == message.getLevel()) {
				titleDiv.addClassName(CLASSNAME_ERROR);
			}

			createIcon();
			titleDiv.add(icon);
		}
	}

	private void createContentDiv() {
		contentDiv = new Div();
		contentDiv.addClassName("message-box-content");

		if (message != null) {
			switch (message.getFormat()) {
				case TEXT:
					contentDiv.setText(message.getText());
					break;
				case HTML:
					contentDiv.removeAll();
					contentDiv.add(new Html("<span>" + message.getText() + "</span>"));
					break;
				default:
					break;
			}
		}
	}

	private void createIcon() {
		if (message != null) {
			if (MessageLevel.INFO == message.getLevel()) {
				icon = new Icon(ICONS_COLLECTION, INFO_OUTLINE_ICON);
			}
			else if (MessageLevel.SUCCESS == message.getLevel()) {
				icon = new Icon(ICONS_COLLECTION, INFO_OUTLINE_ICON);
			}
			else if (MessageLevel.WARN == message.getLevel()) {
				icon = new Icon(ICONS_COLLECTION, WARNING_ICON);
			}
			else if (MessageLevel.ERROR == message.getLevel()) {
				icon = new Icon(ICONS_COLLECTION, ERROR_OUTLINE_ICON);
			}
			else {
				icon = new Icon(ICONS_COLLECTION, INFO_OUTLINE_ICON);
			}
		}
	}

	private void updateLayout() {
		if (message != null) {
			if (MessageLevel.INFO == message.getLevel()) {
				layout.addClassName(CLASSNAME_INFO);
			}
			else if (MessageLevel.SUCCESS == message.getLevel()) {
				layout.addClassName(CLASSNAME_SUCCESS);
			}
			else if (MessageLevel.WARN == message.getLevel()) {
				layout.addClassName(CLASSNAME_WARN);
			}
			else if (MessageLevel.ERROR == message.getLevel()) {
				layout.addClassName(CLASSNAME_ERROR);
			}
			else {
				layout.addClassName(CLASSNAME_INFO);
			}
		}
	}

	private void updateTitleDiv() {
		if (message != null) {
			if (MessageLevel.INFO == message.getLevel()) {
				titleDiv.addClassName(CLASSNAME_INFO);
			}
			else if (MessageLevel.SUCCESS == message.getLevel()) {
				titleDiv.addClassName(CLASSNAME_SUCCESS);
			}
			else if (MessageLevel.WARN == message.getLevel()) {
				titleDiv.addClassName(CLASSNAME_WARN);
			}
			else if (MessageLevel.ERROR == message.getLevel()) {
				titleDiv.addClassName(CLASSNAME_ERROR);
			}

			createIcon();
			titleDiv.add(icon);
		}
	}

	private void updateContentDiv() {
		if (message != null) {
			switch (message.getFormat()) {
				case TEXT:
					contentDiv.setText(message.getText());
					break;
				case HTML:
					contentDiv.removeAll();
					contentDiv.add(new Html("<span>" + message.getText() + "</span>"));
					break;
				default:
					break;
			}
		}
	}

}
