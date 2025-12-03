package com.editaliza.editaliza.controllers;

import com.editaliza.editaliza.controllers.CommentController;
import com.editaliza.editaliza.dtos.CommentCreationRequest;
import com.editaliza.editaliza.models.CommentData;
import com.editaliza.editaliza.models.Edital;
import com.editaliza.editaliza.models.UserData;
import com.editaliza.editaliza.services.CommentService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.editaliza.editaliza.models.Artist;

@WebMvcTest(CommentController.class)
class CommentControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private CommentService commentService;
    @Autowired private ObjectMapper objectMapper;

@Test
void createComment_Test() throws Exception {

    Artist artist = new Artist();
    artist.setName("name");
    artist.setId(2L);

    Edital edital = new Edital();
    edital.setId(1L);

    CommentData comentario = new CommentData();
    comentario.setContent("hello");
    comentario.setAuthorName(artist.getName());
    comentario.setContent("content");
    comentario.setEdital(edital);


    CommentCreationRequest request = new CommentCreationRequest();
    request.setAuthorId(artist.getId());
    request.setEditalId(edital.getId());
    request.setComment(comentario);
    

    when(commentService.createComment(
        any(CommentData.class),
        eq(1L),
        eq(2L)
    )).thenReturn(new CommentData());

    mockMvc.perform(post("/api/comments")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isCreated());

                
    System.out.println("LOG: Comentário criado com sucesso. (status=201)");
    
}

    @Test
    void deleteComment_Test() throws Exception {
        System.out.println("LOG: Deletando Comentário ID 1...");
        
        mockMvc.perform(delete("/api/comments/{id}", 1L))
                .andExpect(status().isNoContent());

        System.out.println("LOG: Comentário deletado.");
    }
}