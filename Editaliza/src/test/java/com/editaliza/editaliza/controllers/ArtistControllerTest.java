package com.editaliza.editaliza.controllers;

import com.editaliza.editaliza.controllers.ArtistController;
import com.editaliza.editaliza.models.Artist;
import com.editaliza.editaliza.services.ArtistService;
import com.fasterxml.jackson.databind.ObjectMapper; // Converte Java <-> JSON
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

// Importações estáticas para facilitar a leitura dos testes
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ArtistController.class)
class ArtistControllerTest{

    @Autowired private MockMvc mockMvc; // O "Navegador" falso para fazer requisições
    @MockitoBean private ArtistService artistService; // O Service "Falso"
    @Autowired private ObjectMapper objectMapper;

    @Test
    void createArtist_Test() throws Exception {
        System.out.println("LOG: Iniciando teste de CRIAÇÃO de Artista...");

        // 1. Prepara o dado falso
        Artist artist = new Artist();
        artist.setName("João");
        artist.setCpf("12345678901");
        artist.setEmail("email@email.com");
        artist.setPassword("password");
        
        // 2. Ensina o Mock a responder "sim"
        when(artistService.createArtist(any(Artist.class))).thenReturn(artist);
        System.out.println("LOG: Mock configurado para retornar um Artista vazio.");
        
        // 3. Executa a requisição POST
        mockMvc.perform(post("/api/artists")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(artist))) // Envia JSON
        .andExpect(status().isCreated()); // Espera status 201
        
        System.out.println("LOG: Teste de CRIAÇÃO finalizado com sucesso (Status 201).");
    }
    
    @Test
    void getAllArtists_Test() throws Exception {
        
        System.out.println("LOG: Iniciando teste de LISTAGEM de Artistas...");

        when(artistService.findAllArtists()).thenReturn(List.of(new Artist()));

        mockMvc.perform(get("/api/artists"))
                .andExpect(status().isOk()); // Espera status 200

        System.out.println("LOG: Teste de LISTAGEM finalizado com sucesso.");
    }
}