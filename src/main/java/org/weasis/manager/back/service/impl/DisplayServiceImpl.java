package org.weasis.manager.back.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;
import org.weasis.manager.back.constant.EndPoint;
import org.weasis.manager.back.model.SearchCriteria;
import org.weasis.manager.back.service.CacheService;
import org.weasis.manager.back.service.DisplayService;
import org.weasis.manager.back.service.ManifestService;
import org.weasis.manager.back.util.StringUtil;

@Service
@Slf4j
public class DisplayServiceImpl implements DisplayService {

	// Protocol for launching weasis
	public static final String LAUNCH_URL_WEASIS_COMMANDS_CONFIG = "weasis://%s %s";

	// Services
	private final CacheService cacheService;

	private final ManifestService manifestService;

	@Value("${weasis-manager.server.url}")
	private String weasisManagerServerUrl;

	@Autowired
	public DisplayServiceImpl(final CacheService cacheService, final ManifestService manifestService) {
		this.cacheService = cacheService;
		this.manifestService = manifestService;
	}

	@Override
	public String retrieveWeasisLaunchUrl(SearchCriteria searchCriteria) {
		// Hash parameters to build the key
		String key = cacheService.constructManifestKeyDependingOnSearchParameters(searchCriteria);

		// Check if key exists in the redis cache
		if (cacheService.getManifest(key) == null) {
			// If not existing build the manifest asynchronously
			manifestService.buildManifest(key, searchCriteria);
		}

		// Build the launch url
		return buildWeasisLaunchUrl(key, searchCriteria);
	}

	/**
	 * Build the launch url
	 * @param key corresponding to the id to retrieve the manifest in the cache
	 * @param searchCriteria Search criteria
	 * @return launch url built
	 */
	private String buildWeasisLaunchUrl(String key, SearchCriteria searchCriteria) {

		// TODO: mettre les autres parametres ?..cf pacs connector invokeWeasis
		// TODO: gzip
		// TODO: cdb et cdb-ext ? encore utile ? => géré par la futur implementation de la
		// version à faire ?
		// TODO: authorization ?

		// Retrieve weasis dicom get command: $dicom:get
		String dicomGetManifestCommand = retrieveDicomGetManifestCommand(key);

		// Retrieve weasis argument commands if existing: {{argumentCommand}}
		// {{argumentCommand}}..
		String argumentCommands = retrieveArgumentCommands(searchCriteria);

		// Retrieve weasis config command: $weasis:config
		String weasisConfigCommand = retrieveWeasisConfigCommand(searchCriteria);

		// Build launch url which will depend on argument command existence
		String launchUrl = argumentCommands == null
				? LAUNCH_URL_WEASIS_COMMANDS_CONFIG.formatted(dicomGetManifestCommand, weasisConfigCommand)
				: LAUNCH_URL_WEASIS_COMMANDS_CONFIG.formatted(argumentCommands, weasisConfigCommand);

		log.info("Launch Url:" + launchUrl);
		return launchUrl;
	}

	/**
	 * Retrieve arguments commands if existing: {{arg}} {{arg}}... Used for example for
	 * launching dicomizer: weasis://$acquire:patient + ext-cfg=dicomizer
	 * @param searchCriteria Search criteria
	 * @return weasis argument commands
	 */
	private String retrieveArgumentCommands(SearchCriteria searchCriteria) {
		return searchCriteria.getArg() != null && !searchCriteria.getArg().isEmpty()
				? String.join(StringUtil.SPACE, searchCriteria.getArg()) : null;
	}

	/**
	 * Retrieve weasis dicom get command: weasis://$dicom:get
	 * @param key Key used to build weasis dicom get command
	 * @return dicom get manifest command
	 */
	private String retrieveDicomGetManifestCommand(String key) {
		// Url to retrieve the manifest corresponding to the key
		UriComponentsBuilder uriBuilderRetrieveManifest = UriComponentsBuilder
				.fromHttpUrl("%s%s".formatted(weasisManagerServerUrl, EndPoint.MANIFEST_PATH))
				// Manifest key
				.queryParam("key", key);

		// Weasis dicom get command
		return "$dicom:get -w \"%s\"".formatted(uriBuilderRetrieveManifest.toUriString());
	}

	/**
	 * Retrieve weasis config command: $weasis:config
	 * @param searchCriteria Search criteria
	 * @return weasis config command
	 */
	private String retrieveWeasisConfigCommand(SearchCriteria searchCriteria) {
		UriComponentsBuilder uriBuilderLaunchConfig = UriComponentsBuilder
				.fromHttpUrl("%s%s".formatted(weasisManagerServerUrl, EndPoint.LAUNCH_CONFIG_PATH));
		// Preference Url
		// TODO: pas nécessaire? déja géré dans endpoint launch config?
		// .queryParam("pro", "weasis.pref.url+" + weasisManagerServerUrl +
		// EndPoint.PREFERENCES_PATH);

		// Add additional params if existing in initial request
		// Properties
		if (!searchCriteria.getPro().isEmpty()) {
			uriBuilderLaunchConfig.queryParam("pro", searchCriteria.getPro());
		}
		// User
		if (searchCriteria.getUser() != null && !searchCriteria.getUser().isBlank()) {
			uriBuilderLaunchConfig.queryParam("user", searchCriteria.getUser());
		}
		// Host
		if (searchCriteria.getHost() != null && !searchCriteria.getHost().isBlank()) {
			uriBuilderLaunchConfig.queryParam("host", searchCriteria.getHost());
		}
		// Ext-cfg
		if (searchCriteria.getExtCfg() != null && !searchCriteria.getExtCfg().isBlank()) {
			uriBuilderLaunchConfig.queryParam("ext-cfg", searchCriteria.getExtCfg());
		}

		// Weasis config command
		return "$weasis:config wcfg=\"%s\"".formatted(uriBuilderLaunchConfig.toUriString());
	}

	// weasis://$dicom:get -r "http://localhost:8081/manifest?id=-425475461"
	// $weasis:config
	// wcfg="http://localhost:8081/weasisconfig/ws/launchConfig?pro=weasis.pref.url+http://localhost:8081/weasisconfig/ws/preferences"
	// weasis://$dicom:get -w "http://localhost:8081/manifest?id=-425475461"
	// $weasis:config wcfg=”http://localhost:8081/weasisconfig/ws/launchConfig?user=jdcs”
	// weasis://$dicom:get -w "http://localhost:8081/manifest?id=-425475461"
	// $weasis:config wcfg="http://localhost:8081/weasisconfig/ws/launchConfig"
	// "weasis://$dicom:get -w \"%s%s?id=%s\"".formatted(weasisManagerServerUrl,
	// EndPoint.MANIFEST_PATH, id)

}
// weasis://$dicom:get -w "http://localhost:8081/display/weasis?patientID=97005400"

// dicom:get -w "http://localhost:8081/manifest?id=-425475461" $weasis:config
// wcfg="http://localhost:8081/weasisconfig/ws/launchConfig?pro=weasis.pref.url+http://localhost:8081/weasisconfig/ws/preferences"

// http://pacsconnector-dev.hcuge.ch/pacsconnector/weasis?user=jdcs&host=pc-13850.huge.ad.hcuge.ch&ext-cfg=dicomizer&arg=$acquire:patient
// -s
// H4sIAAAAAAAAAIWRb2vCMBCHv4r0vSatrqZwRhzdH8emg-pbIaY3G2gTl6TDffu1YisTxvLu7nn4JbmD-akqB19onTJ6FoQjGgxQS5MrfZgF283jkAVzDl4cHId34RVqv0x5MqX0bkIpkGuvwytRIU_ral9ibizuFuW-dr14pp16r6wvUuGRhwmLaUTHvXdFnZzhib_1vK1gfUQrvLHucqcs0GncvRgtfCE0kN8CLKRE1_501TwPLaftiSaMTeMQyC2FpXM12vXHDcjws25m1OS9GinKNtodhcQH7ZX_biYRx2wcxQmQPziQf5MzX-et-rx9GvZxXRPIeR8_br-Sm7wBAAA=

// weasis://$acquire:patient -s
// H4sIAAAAAAAAAIWRb2vCMBCHv4r0vSatrqZwRhzdH8emg-pbIaY3G2gTl6TDffu1YisTxvLu7nn4JbmD-akqB19onTJ6FoQjGgxQS5MrfZgF283jkAVzDl4cHId34RVqv0x5MqX0bkIpkGuvwytRIU_ral9ibizuFuW-dr14pp16r6wvUuGRhwmLaUTHvXdFnZzhib_1vK1gfUQrvLHucqcs0GncvRgtfCE0kN8CLKRE1_501TwPLaftiSaMTeMQyC2FpXM12vXHDcjws25m1OS9GinKNtodhcQH7ZX_biYRx2wcxQmQPziQf5MzX-et-rx9GvZxXRPIeR8_br-Sm7wBAAA=
