package com.marcus.chronos.academic.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "springdoc.api-docs.enabled=true")
@ActiveProfiles("test")
class SubjectApiDocsTest {

    @Autowired
    private WebApplicationContext context;

    @Test
    void documentsSubjectEndpoints() throws Exception {
        MockMvcBuilders.webAppContextSetup(context).build()
                .perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/materias'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/materias'].post.responses['400']").exists())
                .andExpect(jsonPath("$.paths['/materias'].post.responses['409']").exists())
                .andExpect(jsonPath("$.paths['/materias'].get.responses['200']").exists());
    }
}
