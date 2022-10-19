package org.weasis.manager.back.model.property;

import java.util.Objects;

public class DbConnectorProperty {

	private String user;

	private String password;

	private String uri;

	private String driver;

	private DbConnectorQueryProperty query;

	public DbConnectorProperty(String user, String password, String uri, String driver,
			DbConnectorQueryProperty query) {
		this.user = user;
		this.password = password;
		this.uri = uri;
		this.driver = driver;
		this.query = query;
	}

	public String getUser() {
		return user;
	}

	public void setUser(String user) {
		this.user = user;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getUri() {
		return uri;
	}

	public void setUri(String uri) {
		this.uri = uri;
	}

	public String getDriver() {
		return driver;
	}

	public void setDriver(String driver) {
		this.driver = driver;
	}

	public DbConnectorQueryProperty getQuery() {
		return query;
	}

	public void setQuery(DbConnectorQueryProperty query) {
		this.query = query;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		DbConnectorProperty that = (DbConnectorProperty) o;
		return Objects.equals(user, that.user) && Objects.equals(password, that.password)
				&& Objects.equals(uri, that.uri) && Objects.equals(driver, that.driver)
				&& Objects.equals(query, that.query);
	}

	@Override
	public int hashCode() {
		return Objects.hash(user, password, uri, driver, query);
	}

}
