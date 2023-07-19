// package org.weasis.manager.back.controller;
//
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.mockito.Mockito;
// import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
// import org.springframework.boot.test.mock.mockito.MockBean;
// import org.springframework.security.test.context.support.WithMockUser;
// import org.springframework.test.context.junit.jupiter.SpringExtension;
// import org.springframework.test.web.servlet.MockMvc;
// import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
// import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
// import org.springframework.test.web.servlet.setup.MockMvcBuilders;
// import org.springframework.web.context.WebApplicationContext;
// import org.weasis.manager.back.config.s3.S3ClientConfigurationProperties;
// import org.weasis.manager.back.constant.EndPoint;
// import org.weasis.manager.back.constant.ParamName;
// import org.weasis.manager.back.model.manifest.Manifest;
// import org.weasis.manager.back.service.ManifestService;
//
// @WithMockUser
// @ExtendWith(SpringExtension.class)
// @WebMvcTest(controllers = ManifestController.class)
// class ManifestControllerTest {
//
// private MockMvc mockMvc;
//
// @MockBean
// private ManifestService manifestService;
//
// @MockBean
// private S3ClientConfigurationProperties s3ClientConfigurationProperties;
//
// @BeforeEach
// public void setUp(WebApplicationContext wac) {
// this.mockMvc = MockMvcBuilders.webAppContextSetup(wac).build();
// }
//
// @Test
// void when_retrieveXmlManifest_with_validData_should_beOk() throws Exception {
// // Get and test results
// retrieveXmlManifestShouldBeOk("key");
// }
//
// @Test
// void when_retrieveXmlManifest_with_key_blank_should_beBadRequest() throws Exception {
// // Get and test results
// retrieveXmlManifestShouldBeBadRequest(" ");
// }
//
// @Test
// void when_retrieveXmlManifest_with_key_null_should_beBadRequest() throws Exception {
// // Get and test results
// retrieveXmlManifestShouldBeBadRequest(null);
// }
//
// private void retrieveXmlManifestShouldBeBadRequest(String key) throws Exception {
// // Mock service
// Mockito.when(manifestService.retrieveManifest(Mockito.anyString())).thenReturn(new
// Manifest());
// // Call controller and check status
// this.mockMvc.perform(MockMvcRequestBuilders.get(EndPoint.MANIFEST_PATH).param(ParamName.KEY,
// key))
// .andExpect(MockMvcResultMatchers.status().isBadRequest());
// }
//
// private void retrieveXmlManifestShouldBeOk(String key) throws Exception {
// // Mock service
// Mockito.when(manifestService.retrieveManifest(Mockito.anyString())).thenReturn(new
// Manifest());
// // Call controller and check status
// this.mockMvc.perform(MockMvcRequestBuilders.get(EndPoint.MANIFEST_PATH).param(ParamName.KEY,
// key))
// .andExpect(MockMvcResultMatchers.status().isOk());
// }
//
// }
