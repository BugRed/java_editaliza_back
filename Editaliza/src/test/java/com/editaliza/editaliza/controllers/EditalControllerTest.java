package com.editaliza.editaliza.controllers;

import com.editaliza.editaliza.controllers.EditalController;
import com.editaliza.editaliza.dtos.EditalCreationRequest;
import com.editaliza.editaliza.models.Edital;
import com.editaliza.editaliza.services.EditalService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EditalController.class)
class EditalControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private EditalService editalService;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void createEdital_Test() throws Exception {
        System.out.println("LOG: Iniciando criação de Edital...");

        // Precisamos do DTO pois o Controller verifica if (request.getEdital() == null)
        EditalCreationRequest request = new EditalCreationRequest();
        request.setEdital(new Edital()); // Preenche para não dar null
        request.setProposerId(1L);       // Preenche para não dar null

        when(editalService.createEdital(any(Edital.class), eq(1L))).thenReturn(new Edital());

        mockMvc.perform(post("/api/editais")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        System.out.println("LOG: Edital não criado (Validou DTO e retornou 201).");
    }

    @Test
    void getAllPublishedEditals_Test() throws Exception {
        System.out.println("LOG: Buscando Editais publicados...");

        when(editalService.findAllPublishedEditals()).thenReturn(List.of(new Edital()));

        mockMvc.perform(get("/api/editais"))
                .andExpect(status().isOk());

        System.out.println("LOG: Busca realizada com sucesso.");
    }
}