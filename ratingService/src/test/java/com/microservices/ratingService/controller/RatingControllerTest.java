package com.microservices.ratingService.controller;

import com.microservices.ratingService.repository.RatingRepository;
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
class RatingControllerTest {

    @Autowired MockMvc mvc;
    @Autowired RatingRepository repository;

    private final RequestPostProcessor admin = jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"));
    private static final String BODY = "{\"userId\":1,\"hotelId\":2,\"rating\":8}";

    @BeforeEach
    void clean() {
        repository.deleteAll();
    }

    @Test
    void createListUpdateDelete() throws Exception {
        String body = mvc.perform(post("/rating").with(admin).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andReturn().getResponse().getContentAsString();
        String id = body.replaceAll(".*\"ratingId\":(\\d+).*", "$1");

        mvc.perform(get("/rating").with(admin)).andExpect(jsonPath("$.totalElements").value(1));
        mvc.perform(get("/rating/user/1").with(admin)).andExpect(jsonPath("$[0].hotelId").value(2));
        mvc.perform(get("/rating/hotel/2").with(admin)).andExpect(jsonPath("$[0].userId").value(1));
        mvc.perform(put("/rating/" + id).with(admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":1,\"hotelId\":2,\"rating\":5}"))
                .andExpect(jsonPath("$.rating").value(5));
        mvc.perform(delete("/rating/" + id).with(admin)).andExpect(status().isNoContent());
        mvc.perform(get("/rating/" + id).with(admin))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void ratingMustBeInRange() throws Exception {
        mvc.perform(post("/rating").with(admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":1,\"hotelId\":2,\"rating\":11}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.rating").exists());
        mvc.perform(post("/rating").with(admin).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.userId").exists());
    }

    @Test
    void requiresLogin() throws Exception {
        mvc.perform(get("/rating/user/1")).andExpect(status().isUnauthorized());
    }
}
