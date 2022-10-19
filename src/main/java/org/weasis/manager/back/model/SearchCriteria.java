package org.weasis.manager.back.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.weasis.manager.back.model.validator.ExistingConnector;
import org.weasis.manager.back.util.StringUtil;

@ExistingConnector
public abstract class SearchCriteria {

	private List<String> pro = new ArrayList<>();

	private String user;

	private String host;

	private String extCfg;

	private String arg;

	private Set<String> archive = new HashSet<>();

	public Set<String> getArchive() {
		return archive;
	}

	public void setArchive(Set<String> archive) {
		this.archive = StringUtil.splitCommaSeparatedValuesToList(archive);
	}

	public String getArg() {
		return arg;
	}

	public void setArg(String arg) {
		this.arg = arg;
	}

	public String getExtCfg() {
		return extCfg;
	}

	public void setExtCfg(String extCfg) {
		this.extCfg = extCfg;
	}

	public String getHost() {
		return host;
	}

	public void setHost(String host) {
		this.host = host;
	}

	public String getUser() {
		return user;
	}

	public void setUser(String user) {
		this.user = user;
	}

	public List<String> getPro() {
		return pro;
	}

	public void setPro(List<String> pro) {
		this.pro = pro;
	}

	// private Optional<String> gzip;
	//
	// public Optional<String> getGzip() {
	// return gzip;
	// }
	//
	// public void setGzip(Optional<String> gzip) {
	// this.gzip = gzip;
	// }

}
