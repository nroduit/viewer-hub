package org.weasis.manager.front.views.i18n;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.contextmenu.GridContextMenu;
import com.vaadin.flow.component.grid.contextmenu.GridMenuItem;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.dom.DomEventListener;
import com.vaadin.flow.router.Route;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.weasis.manager.back.entity.I18nEntity;
import org.weasis.manager.back.model.Message;
import org.weasis.manager.back.model.MessageFormat;
import org.weasis.manager.back.model.MessageLevel;
import org.weasis.manager.back.model.MessageType;
import org.weasis.manager.front.layouts.MainLayout;
import org.weasis.manager.front.views.AbstractView;
import org.weasis.manager.front.views.i18n.component.I18nFileUpload;
import org.weasis.manager.front.views.i18n.component.I18nGrid;
import org.weasis.manager.front.views.i18n.component.I18nUpload;

import java.io.Serial;
import java.util.Set;

import static org.weasis.manager.back.constant.PropertiesFileName.I18N_PATTERN_NAME;

/**
 * View managing I18n versions
 */
@Route(value = I18nView.ROUTE, layout = MainLayout.class)
@Secured({ "ROLE_admin" })
@Getter
public class I18nView extends AbstractView {

	@Serial
	private static final long serialVersionUID = -2338629200185539985L;

	public static final String ROUTE = "i18n";

	public static final String VIEW_NAME = "Translation";

	// Logic
	private final transient I18nLogic i18nLogic;

	// UI components
	private Button refreshGridButton;

	private I18nGrid i18nGrid;

	private final I18nDataProvider<I18nEntity> i18nDataProvider;

	private I18nUpload i18nUpload;

	@Autowired
	public I18nView(final I18nLogic i18nLogic, final I18nDataProvider<I18nEntity> i18nDataProvider) {
		this.i18nLogic = i18nLogic;
		this.i18nDataProvider = i18nDataProvider;

		// Set the view in the service
		this.i18nLogic.setI18nView(this);

		// Build components
		buildComponents();

		// Add components in the view
		addComponentsView();

		// Add events listeners
		addEventListeners();
	}

	/**
	 * Event listeners:
	 */
	private void addEventListeners() {
		// Upload i18n
		uploadI18nVersionListener();
	}

	/**
	 * Handle upload of translation i18n
	 */
	private void uploadI18nVersionListener() {
		I18nFileUpload i18nFileUpload = i18nUpload.getI18nFileUpload();
		// Manage the upload of the i18n version to add
		i18nFileUpload.addSucceededListener(event -> {
			if (event.getFileName() != null && event.getFileName().contains(I18N_PATTERN_NAME)) {
				i18nLogic.handleUploadI18n(i18nFileUpload.getMemoryBuffer().getInputStream(), event.getFileName());
			}

		});
	}

	/**
	 * Build components
	 */
	private void buildComponents() {
		// Upload component
		i18nUpload = new I18nUpload();

		// Grid + data provider + right click context menu
		i18nGrid = new I18nGrid(i18nDataProvider);
		i18nDataProvider.setFilter(i18nGrid.getI18nFilter());
		i18nGrid.setDataProvider(i18nDataProvider);
		createI18nGridContextMenu();

		// Refresh button
		refreshGridButton = new Button("Refresh", new Icon(VaadinIcon.REFRESH));
		refreshGridButton.addClickListener(buttonClickEvent -> i18nDataProvider.refreshAll());
		refreshGridButton.setMinWidth("50%");
	}

	/**
	 * Handle right click event on the grid
	 */
	private void createI18nGridContextMenu() {
		GridContextMenu<I18nEntity> ctxMenu = i18nGrid.addContextMenu();
		i18nGrid.getElement()
			.addEventListener("vaadin-context-menu-before-open", i18nGridContextMenuEventListener(ctxMenu));
	}

	/**
	 * Right-click on the grid
	 * @param ctxMenu Context menu
	 * @return DomEventListener
	 */
	@NotNull
	private DomEventListener i18nGridContextMenuEventListener(GridContextMenu<I18nEntity> ctxMenu) {
		return e -> {
			Set<I18nEntity> items = i18nGrid.getSelectedItems();
			ctxMenu.removeAll();
			if (items.isEmpty()) {
				ctxMenu.addItem("Please select a version in the grid");
			}
			else {
				// Dynamically populate the ctx menu
				buildDeleteItemContextMenu(ctxMenu, items);
			}
		};
	}

	/**
	 * Delete context menu
	 * @param ctxMenu context menu
	 * @param items Items
	 */
	private void buildDeleteItemContextMenu(GridContextMenu<I18nEntity> ctxMenu, Set<I18nEntity> items) {
		for (I18nEntity i : items) {
			String itemSelected = "%s%s".formatted(i.getVersionNumber(),
					i.getQualifier() == null ? "" : i.getQualifier());
			GridMenuItem<I18nEntity> deleteContextMenuItem = ctxMenu.addItem("Delete %s ?".formatted(itemSelected));
			deleteContextMenuItem.addComponentAsFirst(VaadinIcon.TRASH.create());
			deleteContextMenuItem.addMenuItemClickListener(ev -> ev.getItem().ifPresent(ov -> {
				try {
					// Delete version in volume
					i18nLogic.deleteVersion(ov);
					// Refresh grid
					i18nDataProvider.refreshAll();
					// Display message
					displayMessage(
							new Message(MessageLevel.INFO, MessageFormat.TEXT, "%s deleted".formatted(itemSelected)),
							MessageType.NOTIFICATION_MESSAGE);
				}
				catch (Exception e) {
					displayMessage(new Message(MessageLevel.ERROR, MessageFormat.TEXT,
							"%s not deleted".formatted(itemSelected)), MessageType.NOTIFICATION_MESSAGE);
				}
			}));
		}
	}

	/**
	 * Add components in the view
	 */
	private void addComponentsView() {
		// Upload
		add(i18nUpload);
		// Grid
		add(i18nGrid);
		// Buttons
		HorizontalLayout buttonLayout = new HorizontalLayout(refreshGridButton);
		buttonLayout.setWidthFull();

		add(buttonLayout);
		setSizeFull();
		setWidthFull();
	}

}
