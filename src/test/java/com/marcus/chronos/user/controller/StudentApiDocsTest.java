package com.marcus.chronos.user.controller;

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
class StudentApiDocsTest {

    @Autowired
    private WebApplicationContext context;

    @Test
    void documentsStudentRegistrationRequest() throws Exception {
        String responses = "$.paths['/users/estudantes/solicitacoes'].post.responses";

        MockMvcBuilders.webAppContextSetup(context).build()
                .perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/users/estudantes/aprovacao-em-massa'].post.responses['200']").exists())
                .andExpect(jsonPath(responses + "['201']").exists())
                .andExpect(jsonPath(responses + "['400']").exists())
                .andExpect(jsonPath(responses + "['409']").exists())
                .andExpect(jsonPath(responses + "['500']").exists());
    }
}
