package com.microservices.mivroservices.controller;

import com.microservices.mivroservices.dto.RatingView;
import com.microservices.mivroservices.entity.User;
import com.microservices.mivroservices.external.services.HotelService;
import com.microservices.mivroservices.external.services.RatingService;
import com.microservices.mivroservices.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerTest {

    @Autowired MockMvc mvc;
    @Autowired UserRepository repository;
    @MockitoBean RatingService ratingService;
    @MockitoBean HotelService hotelService;

    private final RequestPostProcessor admin = jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"));

    @BeforeEach
    void clean() {
        repository.deleteAll();
    }

    private Long savedUser() {
        return repository.save(new User(null, "Asha", "asha@example.com")).getId();
    }

    @Test
    void createListUpdateDelete() throws Exception {
        String body = mvc.perform(post("/user").with(admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"user_name\":\"Asha\",\"user_email\":\"asha@example.com\"}"))
                .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andReturn().getResponse().getContentAsString();
        String id = body.replaceAll(".*\"user_id\":(\\d+).*", "$1");

        mvc.perform(get("/user").with(admin)).andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].rating").doesNotExist())
                .andExpect(jsonPath("$.content[0].ratingsAvailable").doesNotExist());
        mvc.perform(put("/user/" + id).with(admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"user_name\":\"Asha K\",\"user_email\":\"asha@example.com\"}"))
                .andExpect(jsonPath("$.user_name").value("Asha K"));
        mvc.perform(delete("/user/" + id).with(admin)).andExpect(status().isNoContent());
        mvc.perform(get("/user/" + id).with(admin))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void emailIsValidated() throws Exception {
        mvc.perform(post("/user").with(admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"user_name\":\"Asha\",\"user_email\":\"nope\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.user_email").exists());
    }

    @Test
    void hotelServiceDownKeepsRatings() throws Exception {
        Long id = savedUser();
        when(ratingService.getAllRating(id)).thenReturn(List.of(new RatingView(1L, id, 5L, 7, null)));
        when(hotelService.getHotels(any())).thenThrow(new RuntimeException("down"));

        mvc.perform(get("/user/" + id).with(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rating[0].rating").value(7))
                .andExpect(jsonPath("$.ratingsAvailable").value(true));
    }

    @Test
    void ratingServiceDownKeepsUser() throws Exception {
        Long id = savedUser();
        when(ratingService.getAllRating(id)).thenThrow(new RuntimeException("down"));

        mvc.perform(get("/user/" + id).with(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user_name").value("Asha"))
                .andExpect(jsonPath("$.ratingsAvailable").value(false));
    }

    @Test
    void requiresLogin() throws Exception {
        mvc.perform(get("/user")).andExpect(status().isUnauthorized());
    }
}
