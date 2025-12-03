package com.editaliza.editaliza.controllers;

import com.editaliza.editaliza.controllers.ProposerController;
import com.editaliza.editaliza.models.Proposer;
import com.editaliza.editaliza.services.ProposerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProposerController.class)
class ProposerControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private ProposerService proposerService;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void createProposer_Test() throws Exception {
        System.out.println("LOG: Testando endpoint POST /api/proposers");

        Proposer proposer = new Proposer();
        when(proposerService.createProposer(any(Proposer.class))).thenReturn(proposer);

        mockMvc.perform(post("/api/proposers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(proposer)))
                .andExpect(status().isCreated());
                
        System.out.println("LOG: Proponente criado com sucesso.");
    }

    @Test
    void deleteProposer_Test() throws Exception {
        System.out.println("LOG: Testando endpoint DELETE /api/proposers/{id}");

        // Para delete não precisamos configurar retorno (é void), o padrão do Mockito já é não fazer nada.
        
        mockMvc.perform(delete("/api/proposers/{id}", 1L))
                .andExpect(status().isNoContent()); // Espera 204
                
        System.out.println("LOG: Sucesso! Proponente deletado.");
    }
}