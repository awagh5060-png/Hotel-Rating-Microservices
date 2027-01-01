package com.microservices.hotelService.controller;

import com.microservices.hotelService.repository.HotelRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class HotelControllerTest {

    @Autowired MockMvc mvc;
    @Autowired HotelRepository repository;

    private final RequestPostProcessor admin = jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"));
    private final RequestPostProcessor user = jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"));
    private static final String BODY = "{\"hotel_name\":\"Taj\",\"hotel_address\":\"Pune\"}";

    @BeforeEach
    void clean() {
        repository.deleteAll();
    }

    @Test
    void createReturns201AndIgnoresClientSuppliedId() throws Exception {
        String first = mvc.perform(post("/hotel").with(admin).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.startsWith("/hotel/")))
                .andReturn().getResponse().getContentAsString();
        String id = first.replaceAll(".*\"hotel_id\":(\\d+).*", "$1");

        mvc.perform(post("/hotel").with(admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"hotel_id\":" + id + ",\"hotel_name\":\"X\",\"hotel_address\":\"Y\"}"))
                .andExpect(status().isCreated());

        mvc.perform(get("/hotel/" + id).with(user)).andExpect(jsonPath("$.hotel_name").value("Taj"));
        mvc.perform(get("/hotel?size=1").with(user))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content.length()").value(1));
        mvc.perform(get("/hotel/batch?ids=" + id + ",999999").with(user))
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void updateAndDelete() throws Exception {
        String body = mvc.perform(post("/hotel").with(admin).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andReturn().getResponse().getContentAsString();
        String id = body.replaceAll(".*\"hotel_id\":(\\d+).*", "$1");

        mvc.perform(put("/hotel/" + id).with(admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"hotel_name\":\"New\",\"hotel_address\":\"Pune\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.hotel_name").value("New"));
        mvc.perform(delete("/hotel/" + id).with(admin)).andExpect(status().isNoContent());
        mvc.perform(get("/hotel/" + id).with(user))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void errorsShareOneFormat() throws Exception {
        mvc.perform(post("/hotel").with(admin).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.fieldErrors.hotel_name").exists());
        mvc.perform(get("/hotel?size=1000").with(user))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.success").value(false));
        mvc.perform(get("/hotel/abc").with(user))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void requiresLoginAndAdminForWrites() throws Exception {
        mvc.perform(get("/hotel")).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.success").value(false));
        mvc.perform(post("/hotel").with(user).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void badParametersAreNamed() throws Exception {
        mvc.perform(get("/hotel?size=1000").with(user))
                .andExpect(jsonPath("$.fieldErrors.size").exists());
        mvc.perform(get("/hotel?page=100000000").with(user))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.page").exists());
        mvc.perform(get("/hotel/abc").with(user))
                .andExpect(jsonPath("$.message").value("Invalid value for 'id'"));
    }

    @Test
    void readOnlyUserMayUseHead() throws Exception {
        mvc.perform(head("/hotel").with(user)).andExpect(status().isOk());
    }

    @Test
    void apiDocsArePublic() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
    }
}
