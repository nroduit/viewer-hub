<#ftl output_format="XML" auto_esc=true>
<?xml version="1.0" encoding="UTF-8"?>
<weasisConfig>
	<javaOptions>
		<@show_marker/>

		<#if ver?has_content>
			<#assign ver = ver?ensure_starts_with('-') >
		</#if>

		<#if !(cdb?has_content) || assignFromTemplate??  >
			<#assign cdb = r'${svr}/weasis${ver!}'>
		</#if>

		<#if !(cfg?has_content) || assignFromTemplate??  >
			<#assign cfg = r'${svr}/overrideConfig/properties?packageVersionId=${packageVersionId!}&launchConfigId=${launchConfigId!}&groupId=${groupId!}'>
		</#if>

		<#macro show_marker>
			<#if showMarker??>
				<!-- ########################## Template Markers : ##########################-->
				<!-- ${r'${ver}'} = weasis.version = '${ver!}' -->
				<!-- ${r'${svr}'} = weasis.server.url = '${svr!}' -->
				<!-- ${r'${cdb}'} = weasis.codebase.url = '${cdb!}' -->
				<!-- ${r'${cfg}'} = felix.config.properties = '${cfg!}'  -->
				<!-- ${r'${cfg5}'} = weasis.config.properties = '${cfg5!}'  -->
				<!-- ######################################################################## -->
			</#if>
		</#macro>

		<@show_marker/>

		<#-- Re interpret placeHolders for final assignment -->
		<@'<#assign cdb = "${cdb!?trim}">'?interpret />
		<@'<#assign cfg = "${cfg!?trim}">'?interpret />
		<@'<#assign cfg5 = "${cfg5!?trim}">'?interpret />

		<@show_marker/>

		<#-- properties below can't be overloaded with their name-->

		<#-- No package for this client (the reason is among the properties): no codebase, the client runs its installed package -->
		<#if !(packageRefused??)>
		<#assign "weasis.codebase.url" = cdb!>
		<#-- Weasis 5 reads weasis.config.properties at a path ending with base.json, the 4.x clients felix.config.properties -->
		<#assign "felix.config.properties" = (configPropertyName?? && configPropertyName == "weasis.config.properties")?then(cfg5!, cfg!)>

		<#--note following interpret shouldn't be required -->
		<property name="weasis.codebase.url" value= "<@weasis\.codebase\.url?interpret/>" />
		<property name="${configPropertyName!'felix.config.properties'}" value="<@felix\.config\.properties?interpret/>" />
		</#if>

		<!-- weasis user property -->
		<#if user?has_content >
		<property name="weasis.user" value="${user?trim}" />
		</#if>

		<!-- i18n: the translations a Weasis 5 package carries (those its signed integrity list names), else the uploaded distribution -->
		<#if i18nBundled?? && !(packageRefused??)>
		<property name="weasis.i18n" value="${cdb!?trim}/bundle-i18n" />
		<#elseif i18nVersion?has_content && !(packageRefused??)>
		<property name="weasis.i18n" value="${viewerHubServerUrl}/weasis/i18n/${i18nVersion!?trim}" />
		</#if>

		<#macro setProperty property>
			<@'<#assign interpretedProperty = "${property?trim}">'?interpret/>
			<#local propertyName = interpretedProperty?keep_before(' ')>
			<#local propertyValue= interpretedProperty?keep_after(' ')?no_esc>
		<property name="${propertyName}" value="${propertyValue}"/>
		</#macro>

		<#list pro as property>
			<@setProperty property />
		</#list>

	</javaOptions>

	<#if arg?? >
	<arguments>
		<#list arg as argument>
		<argument>${argument}</argument>
		</#list>
	</arguments>
	</#if>

</weasisConfig>


