// package org.weasis.manager.back.controller;
//
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.mockito.Mockito;
// import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
// import org.springframework.boot.test.mock.mockito.MockBean;
// import org.springframework.http.MediaType;
// import org.springframework.security.test.context.support.WithMockUser;
// import org.springframework.test.context.junit.jupiter.SpringExtension;
// import org.springframework.test.web.servlet.MockMvc;
// import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
// import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
// import org.springframework.test.web.servlet.setup.MockMvcBuilders;
// import org.springframework.web.context.WebApplicationContext;
// import org.weasis.manager.back.config.s3.S3ClientConfigurationProperties;
// import org.weasis.manager.back.constant.EndPoint;
// import org.weasis.manager.back.entity.OverrideConfigEntity;
// import org.weasis.manager.back.service.OverrideConfigService;
//
// import static org.hamcrest.Matchers.containsString;
// import static org.mockito.ArgumentMatchers.anyLong;
//
// @WithMockUser
// @ExtendWith(SpringExtension.class)
// @WebMvcTest(controllers = OverrideConfigController.class)
// class OverrideConfigControllerTest {
//
// private MockMvc mockMvc;
//
// @MockBean
// private OverrideConfigService overrideConfigService;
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
// void given_validParams_when_retrievingConfigurationProperties_then_shouldBeOk() throws
// Exception {
// // Init data
// OverrideConfigEntity overrideConfig = new OverrideConfigEntity();
// overrideConfig.setWeasisName("weasisName");
//
// // Mock service
// Mockito.when(overrideConfigService.retrieveProperties(anyLong(), anyLong(), anyLong()))
// .thenReturn(overrideConfig);
//
// // Get and test results
// this.mockMvc
// .perform(MockMvcRequestBuilders.get(EndPoint.OVERRIDE_CONFIG_PATH + "/properties")
// .contentType(MediaType.TEXT_PLAIN_VALUE)
// .param("packageVersionId", "1")
// .param("launchConfigId", "1")
// .param("groupId", "1"))
// .andExpect(MockMvcResultMatchers.status().isOk())
// .andExpect(MockMvcResultMatchers.content().string(containsString("weasis.name=weasisName")));
// }
//
// }
