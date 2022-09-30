package org.weasis.manager.back.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.weasis.manager.back.constant.EndPoint;
import org.weasis.manager.back.model.manifest.Manifest;
import org.weasis.manager.back.service.ManifestService;

@RestController
@RequestMapping(EndPoint.MANIFEST_PATH)
@Tag(name = "Manifest", description = "API Endpoints for Manifest")
@Slf4j
@Validated
public class ManifestController {

  private final ManifestService manifestService;

  @Autowired
  public ManifestController(final ManifestService manifestService) {
    this.manifestService = manifestService;
  }

  @GetMapping(produces = MediaType.APPLICATION_XML_VALUE)
  public /*String*/ Manifest retrieveXmlManifest(@Valid @NotBlank String id)  {
    return /*manifestService.transformManifestToXml(*/manifestService.retrieveManifest(id)/*)*/;
  }


}
