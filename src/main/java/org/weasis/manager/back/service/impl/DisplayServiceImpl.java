package org.weasis.manager.back.service.impl;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;
import org.weasis.manager.back.constant.CommandName;
import org.weasis.manager.back.constant.EndPoint;
import org.weasis.manager.back.constant.ParamName;
import org.weasis.manager.back.model.SearchCriteria;
import org.weasis.manager.back.model.manifest.Manifest;
import org.weasis.manager.back.service.CacheService;
import org.weasis.manager.back.service.DisplayService;
import org.weasis.manager.back.service.ManifestService;
import org.weasis.manager.back.util.StringUtil;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@Service
@Slf4j
public class DisplayServiceImpl implements DisplayService {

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
    public String retrieveWeasisLaunchUrl(@Valid SearchCriteria searchCriteria, Authentication authentication) {
        // Hash parameters to build the key
        String key = cacheService.constructManifestKeyDependingOnSearchParameters(searchCriteria);

        // Retrieve Manifest in cache if existing else null
        Manifest manifest = cacheService.getManifest(key);
        // Check if a build of the manifest is in progress for this key
        boolean isBuildInProgress = manifest != null && manifest.isBuildInProgress();

        // If no build of manifest in progress for this key
        if (!isBuildInProgress) {
            // Case no manifest built yet: build the manifest asynchronously
            if (manifest == null) {
                manifestService.buildManifest(key, searchCriteria, authentication);
            }
            // Case manifest already built and in the cache: reset structured arguments
            // for monitoring
            else {
                manifest.setStartManifestRequest(LocalDateTime.now());
                manifest.setBuildDuration(0);
                cacheService.putManifest(key, manifest);
            }
        }

        // Build the launch url
        return buildWeasisLaunchUrl(key, searchCriteria);
    }

    /**
     * Build the launch url
     *
     * @param key            corresponding to the id to retrieve the manifest in the cache
     * @param searchCriteria Search criteria
     * @return launch url built
     */
    private String buildWeasisLaunchUrl(String key, SearchCriteria searchCriteria) {

        // TODO: mettre les autres parametres ?..cf pacs connector invokeWeasis
        // TODO: gzip
        // TODO: authorization ?

        // Retrieve weasis dicom get command: $dicom:get
        String dicomGetManifestCommand = retrieveDicomGetManifestCommand(key);

        // Retrieve weasis argument commands if existing: {{argumentCommand}}
        // {{argumentCommand}}..
        String argumentCommands = retrieveArgumentCommands(searchCriteria);

        // Retrieve weasis config command: $weasis:config
        String weasisConfigCommand = retrieveWeasisConfigCommand(searchCriteria);

        // Build launch url which will depend on argument command existence
        // TODO: to test not working with mac
//        String launchUrl = argumentCommands == null
//                ? CommandName.LAUNCH_URL_WEASIS_COMMANDS_CONFIG2.formatted(dicomGetManifestCommand, weasisConfigCommand)
//                : CommandName.LAUNCH_URL_WEASIS_COMMANDS_CONFIG2.formatted(argumentCommands, weasisConfigCommand);
        // TODO: to test working with mac
        String launchUrl = argumentCommands == null
                ? buildWeasisProtocolCommand(dicomGetManifestCommand, weasisConfigCommand)
                : buildWeasisProtocolCommand(argumentCommands, weasisConfigCommand);

        // + TODO: modify unit tests

        LOG.info("[LAUNCH URL]\n " + launchUrl + " \n[SEARCH CRITERIA] " + searchCriteria);
        return launchUrl;
    }

    /**
     * Build encoded weasis protocol url with dicomGet or arguments command + weasisConfig command
     *
     * @param dicomGetOrArgumentCommand dicomGet or arguments command
     * @param weasisConfigCommand       WeasisConfig command
     * @return weasis protocol encoded url built
     */
    private String buildWeasisProtocolCommand(String dicomGetOrArgumentCommand, String weasisConfigCommand) {
        return CommandName.LAUNCH_URL_WEASIS_COMMANDS_CONFIG.formatted(
                URLEncoder.encode("%s %s".formatted(dicomGetOrArgumentCommand, weasisConfigCommand), StandardCharsets.UTF_8));
    }

    /**
     * Retrieve arguments commands if existing: {{arg}} {{arg}}... Used for example for
     * launching dicomizer: weasis://$acquire:patient + ext-cfg=dicomizer
     *
     * @param searchCriteria Search criteria
     * @return weasis argument commands
     */
    private String retrieveArgumentCommands(SearchCriteria searchCriteria) {
        return searchCriteria.getArg() != null && !searchCriteria.getArg().isEmpty()
                ? String.join(StringUtil.SPACE, searchCriteria.getArg()) : null;
    }

    /**
     * Retrieve weasis dicom get command: weasis://$dicom:get
     *
     * @param key Key used to build weasis dicom get command
     * @return dicom get manifest command
     */
    private String retrieveDicomGetManifestCommand(String key) {
        // Url to retrieve the manifest corresponding to the key
        UriComponentsBuilder uriBuilderRetrieveManifest = UriComponentsBuilder
                .fromHttpUrl("%s%s".formatted(weasisManagerServerUrl, EndPoint.MANIFEST_PATH))
                // Manifest key
                .queryParam(ParamName.KEY, key);

        // Weasis dicom get command
        return "%s \"%s\"".formatted(CommandName.WEASIS_DICOM_GET_COMMAND, uriBuilderRetrieveManifest.toUriString());
    }

    /**
     * Retrieve weasis config command: $weasis:config
     *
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
            uriBuilderLaunchConfig.queryParam(ParamName.PRO, searchCriteria.getPro());
        }
        // User
        if (searchCriteria.getUser() != null && !searchCriteria.getUser().isBlank()) {
            uriBuilderLaunchConfig.queryParam(ParamName.USER, searchCriteria.getUser());
        }
        // Host
        if (searchCriteria.getHost() != null && !searchCriteria.getHost().isBlank()) {
            uriBuilderLaunchConfig.queryParam(ParamName.HOST, searchCriteria.getHost());
        }
        // Ext-cfg
        if (searchCriteria.getExtCfg() != null && !searchCriteria.getExtCfg().isBlank()) {
            uriBuilderLaunchConfig.queryParam(ParamName.EXT_CFG, searchCriteria.getExtCfg());
        }
        // Config
        if (searchCriteria.getConfig() != null && !searchCriteria.getConfig().isBlank()) {
            uriBuilderLaunchConfig.queryParam(ParamName.CONFIG, searchCriteria.getConfig());
        }

        // Weasis config command
        return "%s\"%s\"".formatted(CommandName.WEASIS_CONFIG_COMMAND, uriBuilderLaunchConfig.toUriString());
    }

}
