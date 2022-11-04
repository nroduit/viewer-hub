package org.weasis.manager.back.config.tenant;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.util.HashMap;
import java.util.Objects;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;
import org.springframework.stereotype.Component;
import org.weasis.manager.back.config.properties.ConnectorConfigurationProperties;
import org.weasis.manager.back.enums.ConnectorType;
import org.weasis.manager.back.model.property.ConnectorProperty;

@Component
public class TenantRoutingDatasource extends AbstractRoutingDataSource {

	private String weasisManagerDataSourceUrl;

	private String weasisManagerDataSourceUserName;

	private String weasisManagerDataSourcePassword;

	private String weasisManagerDataSourceDriverClassName;

	private String weasisManagerDataSourceHikariPoolName;

	private long weasisManagerDataSourceHikariIdleTimeout;

	private TenantIdentifierResolver tenantIdentifierResolver;

	private ConnectorConfigurationProperties connectorConfigurationProperties;

	@Autowired
	TenantRoutingDatasource(TenantIdentifierResolver tenantIdentifierResolver,
			ConnectorConfigurationProperties connectorConfigurationProperties,
			@Value("${spring.datasource.url}") String weasisManagerDataSourceUrl,
			@Value("${spring.datasource.username}") String weasisManagerDataSourceUserName,
			@Value("${spring.datasource.password}") String weasisManagerDataSourcePassword,
			@Value("${spring.datasource.driver-class-name}") String weasisManagerDataSourceDriverClassName,
			@Value("${spring.datasource.hikari.pool-name}") String weasisManagerDataSourceHikariPoolName,
			@Value("${spring.datasource.hikari.idle-timeout}") long weasisManagerDataSourceHikariIdleTimeout) {
		this.tenantIdentifierResolver = tenantIdentifierResolver;
		this.connectorConfigurationProperties = connectorConfigurationProperties;

		// Weasis manager database config
		this.weasisManagerDataSourceUrl = weasisManagerDataSourceUrl;
		this.weasisManagerDataSourceUserName = weasisManagerDataSourceUserName;
		this.weasisManagerDataSourcePassword = weasisManagerDataSourcePassword;
		this.weasisManagerDataSourceDriverClassName = weasisManagerDataSourceDriverClassName;
		this.weasisManagerDataSourceHikariPoolName = weasisManagerDataSourceHikariPoolName;
		this.weasisManagerDataSourceHikariIdleTimeout = weasisManagerDataSourceHikariIdleTimeout;

		// Set the weasis-manager application database
		setDefaultTargetDataSource(createWeasisManagerDataSource());

		// Set the different db connectors to the tenants routing
		fillTargetDataSourcesFromProperties(connectorConfigurationProperties);
	}

	// @PostConstruct
	private void fillTargetDataSourcesFromProperties(
			ConnectorConfigurationProperties connectorConfigurationProperties) {
		HashMap<Object, Object> targetDataSources = new HashMap<>();
		connectorConfigurationProperties.getConnectors().keySet().stream()
				.filter(k -> Objects.nonNull(connectorConfigurationProperties.getConnectors().get(k)) && Objects
						.equals(connectorConfigurationProperties.getConnectors().get(k).getType(), ConnectorType.DB))
				.forEach(kdb -> {
					ConnectorProperty connector = connectorConfigurationProperties.getConnectors().get(kdb);
					targetDataSources.put(kdb,
							createDataSource(connector.getDbConnector().getDriver(),
									connector.getDbConnector().getUri(), connector.getDbConnector().getUser(),
									connector.getDbConnector().getPassword(), kdb));
				});
		setTargetDataSources(targetDataSources);
	}

	@Override
	protected String determineCurrentLookupKey() {
		return tenantIdentifierResolver.resolveCurrentTenantIdentifier();
	}

	private DataSource createDataSource(String driverClassName, String jdbcUrl, String userName, String pwd,
			String poolName) {
		HikariConfig hikariConfig = new HikariConfig();
		hikariConfig.setDriverClassName(driverClassName);
		hikariConfig.setJdbcUrl(jdbcUrl);
		hikariConfig.setUsername(userName);
		hikariConfig.setPassword(pwd);
		hikariConfig.setPoolName(poolName);
		return new HikariDataSource(hikariConfig);
	}

	private DataSource createWeasisManagerDataSource() {
		HikariDataSource dataSource = (HikariDataSource) createDataSource(weasisManagerDataSourceDriverClassName,
				weasisManagerDataSourceUrl, weasisManagerDataSourceUserName, weasisManagerDataSourcePassword,
				weasisManagerDataSourceHikariPoolName);
		dataSource.setIdleTimeout(weasisManagerDataSourceHikariIdleTimeout);
		return dataSource;
	}

}