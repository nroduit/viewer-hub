@Library('dsi-pipeline@master') _
import ch.hcuge.dsi.jenkins.BuildImage;
springBootMavenPipeline(mavenImage: BuildImage.MVN_39_JDK25, useSemanticVersion: true, QGFailOnError: false, CheckstyleFailOnError: false)

// @Library('dsi-pipeline@v2') _
// import ch.hcuge.dsi.jenkins.BuildImage;
//
// pipelineSpringBootMaven(
//     buildImage: BuildImage.MVN_39_JDK25,
//     deployableType: "DOCKER",
//     versionStrategy: "MANUAL",
//     maven: [
//         'checkstyleFailOnError': false,
//         'archunitFailOnError': false,
//         'pomParentFailOnError': false
//     ],
//
//     bitbucket: [
//         'project': "HUGWEASIS",
//         'repository': "viewer-hub"
//     ],
//     jira: [
//         'projectKey': "WEASISMGR"
//     ],
//     sonar: [
//         'disableSonar': false,
//         'disableQG': false,
//         'disableQGSecurity': false,
//         'removeSonarSquid': false,
//         'QGSecurityFailOnError': false,
//         'QGFailOnError': false
//     ]
// )
