<#ftl output_format="XML"> 
<?xml version="1.0" encoding="UTF-8"?>
<weasisConfig>
	<javaOptions>
		<@show_marker/>

		<#-- Re assign variable without following characters [ - . : ] since they are interpreted by FreeMarker syntax if not escaped -->
		<#assign cdbExt= cdb\-ext! >
		<#assign cfgExt= cfg\-ext! >
		<#assign extCfg= ext\-cfg! >


		<#if ver?has_content>
			<#assign ver = ver?ensure_starts_with('-') >
		</#if>

		<#if extCfg?has_content>
			<#assign extCfg = extCfg?ensure_starts_with('-') >
		</#if>

		<#if extCfg == '-default'>
			<#assign extCfg = '' >
		</#if>

		<#if !(cdb?has_content) || assignFromTemplate??  >
			<#assign cdb = r'${svr}/weasis${ver!}'>
		</#if>

		<#if !(cfg?has_content) || assignFromTemplate??  >
<#--			<#assign cfg = r'${cdb}/conf/config.properties'>-->
<#--			<#assign cfg = r'${svr}/overrideConfig/properties/${configCacheKey!}'>-->
			<#assign cfg = r'${svr}/overrideConfig/properties?packageVersionId=${packageVersionId!}&launchConfigId=${launchConfigId!}&groupId=${groupId!}'>
		</#if>

		<#if !(cdbExt?has_content) || assignFromTemplate??  >
			<#assign cdbExt = r'${svr}/weasis-package/${packageVersion!}'>
		</#if>

		<#if !(cfgExt?has_content) || assignFromTemplate??  >
			<#assign cfgExt = r'${cdbExt}/conf/ext-config${extCfg!}.properties'>
		</#if>

		<#macro show_marker>
			<#if showMarker??>
			<!-- ########################## Template Markers : ##########################-->
			<!-- ${r'${ver}'} = weasis.version = '${ver!}' -->
			<!-- ${r'${ext-cfg}'} = ${r'${extCfg}'} = weasis.extended.configuration.name = '${extCfg!}' -->
			<!-- ${r'${svr}'} = weasis.server.url = '${svr!}' -->
			<!-- ${r'${cdb}'} = weasis.codebase.url = '${cdb!}' -->
			<!-- ${r'${cfg}'} = felix.config.properties = '${cfg!}'  -->
			<!-- ${r'${cdb-ext}'} = ${r'${cdbExt}'} = weasis.codebase.ext.url = '${cdbExt!}' -->
<#--			<!-- ${r'${cfg-ext}'} = ${r'${cfgExt}'} = felix.extended.config.properties = '${cfgExt!}' &ndash;&gt;-->
			<!-- ######################################################################## -->
			</#if>
		</#macro>

		<@show_marker/>

		<#-- Re interpret placeHolders for final assignment -->
		<@'<#assign cdb = "${cdb!?trim}">'?interpret />
		<@'<#assign cfg = "${cfg!?trim}">'?interpret />
		<@'<#assign cdbExt = "${cdbExt!?trim}">'?interpret />
		<@'<#assign cfgExt = "${cfgExt!?trim}">'?interpret />

		<@show_marker/>

		<#-- properties below can't be overloaded with their name-->

		<#assign "weasis.codebase.url" = cdb!>
		<#assign "weasis.codebase.ext.url" = cdbExt!>
		<#assign "felix.config.properties" = cfg!>
<#--		<#assign "felix.extended.config.properties" = cfgExt!>-->

		<#--note following interpret shouldn't be required -->
		<property name="weasis.codebase.url" value= "<@weasis\.codebase\.url?interpret/>" />
		<property name="felix.config.properties" value="<@felix\.config\.properties?interpret/>" />
		<property name="weasis.codebase.ext.url" value="<@weasis\.codebase\.ext\.url?interpret/>" />
<#--		<property name="felix.extended.config.properties" value="<@felix\.extended\.config\.properties?interpret/>" />-->

		<!--  -->

		<#if user?has_content >
			<property name="weasis.user" value="${user?trim}" />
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


