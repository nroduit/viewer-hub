package org.weasis.manager.back.entity.properties;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serial;
import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.persistence.Embedded;

@Embeddable
public class Weasis implements Serializable {

	@Serial
	private static final long serialVersionUID = -8059463409229610090L;

	@JsonProperty("name")
	@Column(name = "weasis_name")
	private String name;

	@JsonProperty("version")
	@Column(name = "weasis_version")
	private String version;

	@JsonProperty("profile")
	@Column(name = "weasis_profile")
	private String profile;

	@JsonProperty("aet")
	@Column(name = "weasis_aet")
	private String aet;

	@JsonProperty("releasenotes")
	@Column(name = "weasis_release_notes")
	private String releaseNotes;

	@JsonProperty("copyrights")
	@Column(name = "weasis_copyrights")
	private String copyrights;

	@JsonProperty("update.release")
	@Column(name = "weasis_update_release")
	private String updateRelease;

	@Embedded
	private Main main;

	@Embedded
	private Resources resources;

	@Embedded
	private Help help;

//	@Embedded
//	private Look look;
	// TODO to fix for value only look

	@Embedded
	private ContextMenu contextMenu;

	@Embedded
	private Min min;

	@Embedded
	private Clean clean;

	@Embedded
	private Portable portable;

	@Embedded
	private All all;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getVersion() {
		return version;
	}

	public void setVersion(String version) {
		this.version = version;
	}

	public String getProfile() {
		return profile;
	}

	public void setProfile(String profile) {
		this.profile = profile;
	}

	public String getAet() {
		return aet;
	}

	public void setAet(String aet) {
		this.aet = aet;
	}

	public String getReleaseNotes() {
		return releaseNotes;
	}

	public void setReleaseNotes(String releaseNotes) {
		this.releaseNotes = releaseNotes;
	}

	public String getCopyrights() {
		return copyrights;
	}

	public void setCopyrights(String copyrights) {
		this.copyrights = copyrights;
	}

	public Main getMain() {
		return main;
	}

	public void setMain(Main main) {
		this.main = main;
	}

	public Resources getResources() {
		return resources;
	}

	public void setResources(Resources resources) {
		this.resources = resources;
	}

	public Help getHelp() {
		return help;
	}

	public void setHelp(Help help) {
		this.help = help;
	}

//	public Look getLook() {
//		return look;
//	}
//
//	public void setLook(Look look) {
//		this.look = look;
//	}

	public ContextMenu getContextMenu() {
		return contextMenu;
	}

	public void setContextMenu(ContextMenu contextMenu) {
		this.contextMenu = contextMenu;
	}

	public Min getMin() {
		return min;
	}

	public void setMin(Min min) {
		this.min = min;
	}

	public Clean getClean() {
		return clean;
	}

	public void setClean(Clean clean) {
		this.clean = clean;
	}

	public Portable getPortable() {
		return portable;
	}

	public void setPortable(Portable portable) {
		this.portable = portable;
	}

	public All getAll() {
		return all;
	}

	public void setAll(All all) {
		this.all = all;
	}

	public String getUpdateRelease() {
		return updateRelease;
	}

	public void setUpdateRelease(String updateRelease) {
		this.updateRelease = updateRelease;
	}
}
