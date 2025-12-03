package com.editaliza.editaliza.controllers;

import com.editaliza.editaliza.controllers.TagController;
import com.editaliza.editaliza.models.TagData;
import com.editaliza.editaliza.services.TagService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TagController.class)
class TagControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private TagService tagService;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void createTag_Test() throws Exception {
        System.out.println("LOG: Criando nova Tag ...");
        
        TagData tag = new TagData();
        tag.setName("name");
        when(tagService.createTag(any(TagData.class))).thenReturn(tag);

        mockMvc.perform(post("/api/tags")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(tag)))
                .andExpect(status().isCreated());

        System.out.println("LOG: Tag criada com sucesso.");
    }
}