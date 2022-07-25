package org.weasis.manager.back.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.weasis.manager.back.constant.EndPoint;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.enums.TargetType;
import org.weasis.manager.back.model.ErrorMessage;
import org.weasis.manager.back.service.GroupService;
import org.weasis.manager.back.service.LaunchPreferenceService;
import org.weasis.manager.back.service.TargetService;
import org.weasis.manager.back.util.MDCUtil;
import org.weasis.manager.back.util.SpringDocUtil;

/**
 * End points for targets
 */
@RestController
@RequestMapping(EndPoint.TARGET_PATH)
@Tag(name = "Target", description = "API Endpoints for Target")
public class TargetController {

	private static final Logger LOGGER = LoggerFactory.getLogger(TargetController.class);

	// Params
	private final String PARAM_TARGET_NAME = "targetName";

	// Result
	private static final String RESULT_GROUP_ASSOCIATION_TARGET_DELETED = "Group associations and target deleted";

	// Services
	private final TargetService targetService;

	private final LaunchPreferenceService launchPreferenceService;

	private final GroupService groupService;

	/**
	 * Autowired constructor
	 * @param targetService Target service
	 * @param launchPreferenceService Launch Preference service
	 * @param groupService Group service
	 */
	@Autowired
	public TargetController(final TargetService targetService, final LaunchPreferenceService launchPreferenceService,
			final GroupService groupService) {
		this.targetService = targetService;
		this.launchPreferenceService = launchPreferenceService;
		this.groupService = groupService;
	}

	@Operation(summary = "Create targets", description = SpringDocUtil.descriptionCreateTarget, tags = "Target")
	@io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
			array = @ArraySchema(schema = @Schema(type = "array", implementation = TargetEntity.class)),
			examples = @ExampleObject(value = SpringDocUtil.exObjValReqBodyTargets)))
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Creation has been done",
					content = @Content(
							array = @ArraySchema(schema = @Schema(type = "array", implementation = TargetEntity.class)),
							examples = @ExampleObject(value = SpringDocUtil.exObjValRespTargets))),
			@ApiResponse(responseCode = "400", description = "Bad request",
					content = @Content(schema = @Schema(implementation = ErrorMessage.class))) })
	/**
	 * Create targets: take the json body of the request which corresponds to the list of
	 * target entities
	 * <p>
	 * Example: <pre>
	 * [
	 *     {
	 *         "name":"name of the target 1",
	 *         "type":"HOST"
	 *     },
	 *     {
	 *         "name":"name of the target 2",
	 *         "type":"HOSTGROUP"
	 *     }
	 * ]
	 * </pre>
	 * @param targets Targets to create with name: name of the target, type: code of the
	 * enum TargetType (HOST, HOSTGROUP, USER, USERGROUP)
	 * @return Created targets with theirs created ids
	 */
	@PostMapping(consumes = { MediaType.APPLICATION_JSON_VALUE }, produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<Object> createTarget(@RequestBody List<TargetEntity> targets) {
		Instant tStart = Instant.now();
		MDCUtil.startWSLogging("TargetController -> createTarget", null, null, targets.toString());

		ResponseEntity<Object> response;
		if (targets.isEmpty() || targets.stream().anyMatch(t -> t.getName() == null || t.getType() == null)) {
			// case there is an error in the request body or empty list
			response = ResponseEntity.badRequest().body(new ErrorMessage("Targets not created: wrong parameters"));
		}
		else {
			try {
				// save in database
				response = ResponseEntity.ok().body(targetService.createTargets(targets));
				MDCUtil.endWSLogging(tStart, true, LOGGER, null, null);
			}
			catch (DataIntegrityViolationException e) {
				// case one of the target is already saved in database
				response = ResponseEntity.badRequest()
						.body(new ErrorMessage(
								"Targets not created: name of the target is empty or is already saved in database => "
										+ e.getMessage()));
				MDCUtil.endWSLogging(tStart, false, LOGGER, e.getMessage(), e);
			}
			catch (Exception e) {
				response = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
						.body(new ErrorMessage("Targets not created: Internal server error => " + e.getMessage()));
				MDCUtil.endWSLogging(tStart, false, LOGGER, e.getMessage(), e);
			}
		}
		return response;
	}

	@Operation(summary = "Delete selected target", description = SpringDocUtil.descriptionDeleteTarget, tags = "Target")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Delete has been done",
					content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
							examples = @ExampleObject(value = RESULT_GROUP_ASSOCIATION_TARGET_DELETED))),
			@ApiResponse(responseCode = "400", description = "Bad request",
					content = @Content(schema = @Schema(implementation = ErrorMessage.class))) })
	/**
	 * Delete selected target:
	 * <p>
	 * - check target name has been filled - check target exist - check target not
	 * associated to a launch entity
	 * <p>
	 * - delete group associations - delete target
	 * @param targetName target name to delete
	 * @return RESULT_GROUP_ASSOCIATION_TARGET_DELETED if ok or error message otherwise
	 */
	@DeleteMapping(produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<Object> deleteTarget(@RequestParam(value = PARAM_TARGET_NAME) String targetName) {
		Instant tStart = Instant.now();
		MDCUtil.startWSLogging("TargetController -> deleteTarget", null, null, targetName);

		// Check target name: exists and not associated to a launch entity
		ResponseEntity<Object> response = targetService.checkParametersDeleteTarget(targetName, tStart);

		if (response == null) {
			// Check target not associated to a launch entity
			if (launchPreferenceService.hasLaunchWithTargetName(targetName)) {
				// case there is a launch associated to the target:
				response = ResponseEntity.badRequest().body(new ErrorMessage(
						"Delete not done: a launch is associated to the target. Please remove launch before deleting target."));
				MDCUtil.endWSLogging(tStart, false, LOGGER, null, null);
			}
			else {
				// If no error in the input
				try {
					// Retrieve the target to delete
					TargetEntity target = targetService.retrieveTargetByName(targetName);

					// Delete group associations
					if (Objects.equals(TargetType.USER_GROUP, target.getType())
							|| Objects.equals(TargetType.HOST_GROUP, target.getType())) {
						groupService.deleteGroupAssociation(target);
					}
					else {
						groupService.deleteMemberAssociation(target);
					}

					// Delete target
					targetService.deleteTarget(target);

					// Ok response
					response = ResponseEntity.ok().body(RESULT_GROUP_ASSOCIATION_TARGET_DELETED);

					MDCUtil.endWSLogging(tStart, true, LOGGER, null, null);
				}
				catch (Exception e) {
					response = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
							new ErrorMessage("Delete target not done: Internal server error => " + e.getMessage()));
					MDCUtil.endWSLogging(tStart, false, LOGGER, e.getMessage(), e);
				}
			}
		}

		return response;
	}

}
