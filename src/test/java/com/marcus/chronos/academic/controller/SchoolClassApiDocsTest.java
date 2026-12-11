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
class SchoolClassApiDocsTest {

    @Autowired
    private WebApplicationContext context;

    @Test
    void documentsSchoolClassEndpoints() throws Exception {
        MockMvcBuilders.webAppContextSetup(context).build()
                .perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/turmas'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/turmas'].post.responses['400']").exists())
                .andExpect(jsonPath("$.paths['/turmas'].post.responses['404']").exists())
                .andExpect(jsonPath("$.paths['/turmas'].post.responses['409']").exists())
                .andExpect(jsonPath("$.paths['/turmas'].get.responses['200']").exists())
                .andExpect(jsonPath("$.paths['/turmas/{classId}/professores'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/turmas/{classId}/professores'].post.responses['404']").exists())
                .andExpect(jsonPath("$.paths['/turmas/{classId}/professores'].post.responses['409']").exists());
    }
}
