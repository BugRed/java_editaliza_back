package com.editaliza.editaliza.controllers;

import java.util.HashMap;
import java.util.Map;

import com.editaliza.editaliza.models.Artist;
import com.editaliza.editaliza.repositories.ArtistRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import jakarta.transaction.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Classe de Teste de Integração para a ArtistController.
 * Testa os endpoints REST simulando requisições HTTP reais usando MockMvc.
 * O contexto do Spring Boot é totalmente carregado (SpringBootTest).
 */
@SpringBootTest // 1. Carrega o contexto completo da aplicação Spring Boot.
@AutoConfigureMockMvc // 2. Configura o MockMvc para simular as chamadas HTTP.
@Transactional // 3. Garante que cada teste execute em uma transação separada e faça rollback no final, isolando o estado do banco H2.
class ArtistControllerIntegrationTest {

    private static final Logger log = LoggerFactory.getLogger(ArtistControllerIntegrationTest.class);

    // IDs baseados no seu data.sql para facilitar a referência.
    private static final Long EXISTING_ARTIST_ID = 2L; 
    private static final Long TAG_ID_MUSICA_CLASSICA = 1L; 
    private static final Long TAG_ID_ARTES_VISUAIS = 2L; 

    @Autowired
    private MockMvc mockMvc; // Utilitário para simular requisições HTTP (o 'WHEN').

    @Autowired
    private ObjectMapper mapper; // Utilitário do Jackson para converter objetos Java para JSON (payload) e vice-versa.

    @Autowired
    private ArtistRepository artistRepository; // Repositório para validação direta no banco de dados (o 'THEN' final).

    private Artist artist; // Artista pré-existente, carregado para ser usado como base nos testes.

    /**
     * Configuração executada antes de cada teste.
     * Carrega uma entidade de Artist diretamente do banco de dados (H2) para garantir que
     * ela exista para operações de leitura, atualização e exclusão.
     */
    @BeforeEach
    void setup() {
        // Carrega o artista com ID 2 do H2, garantindo que o data.sql esteja populado corretamente.
        artist = artistRepository.findById(EXISTING_ARTIST_ID).orElseThrow(
                () -> new RuntimeException(
                        "Artista de teste (ID " + EXISTING_ARTIST_ID + ") não encontrado. Verifique o data.sql."));

        log.info("Testes usando Artist ID {} ('{}') pré-existente.", artist.getId(), artist.getName());
    }

    // ------------------- 1. Testes CRUD -------------------

    @Test
    @DisplayName("POST /api/artists → cria um novo artista no banco")
    void createArtist() throws Exception {
        // GIVEN: Prepara o payload com os dados de criação de um novo artista.
        Map<String, Object> artistPayload = new HashMap<>();
        String artistName = "Novo Artista Teste Log";
        
        artistPayload.put("name", artistName);
        artistPayload.put("email", "novo_" + System.currentTimeMillis() + "@teste.com"); // Email dinâmico para garantir exclusividade.
        artistPayload.put("password", "NovaSenha123!");
        artistPayload.put("imgUrl", "url_nova_img.jpg");
        artistPayload.put("cpf", "12345678909"); // CPF válido.

        String jsonPayload = mapper.writeValueAsString(artistPayload); // Converte o Map em String JSON.

        // WHEN: Executa a requisição POST para o endpoint de criação.
        MvcResult result = mockMvc.perform(post("/api/artists")
                .contentType(MediaType.APPLICATION_JSON) // Define o tipo de conteúdo do corpo da requisição.
                .content(jsonPayload) // Define o corpo da requisição.
        )
                // THEN (Verificação da Resposta HTTP): Espera status 201 Created.
                .andExpect(status().isCreated())
                // THEN (Verificação do Corpo JSON): Verifica se o campo 'name' no JSON de retorno tem o valor correto.
                .andExpect(jsonPath("$.name").value(artistName))
                .andReturn(); // Captura o resultado para extrair o ID.

        // Extrai o ID do artista criado para fins de log e rastreabilidade.
        Long createdId = mapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
        log.info("✅ POST /api/artists SUCCESS: Artista '{}' criado com ID {}.", 
                 artistName, createdId);

        // THEN (Verificação do Banco de Dados): Confirma que o número total de registros no H2 é 3 (2 do data.sql + 1 novo).
        assertEquals(3, artistRepository.count(),
                "Após criar novo artista, H2 deve conter 3 registros de Artista.");
    }

    @Test
    @DisplayName("GET /api/artists → deve retornar a lista de 2 artistas do data.sql")
    void getAllArtists() throws Exception {

        // WHEN: Executa a requisição GET para o endpoint de listagem.
        mockMvc.perform(get("/api/artists"))
                // THEN (Verificação da Resposta HTTP): Espera status 200 OK.
                .andExpect(status().isOk())
                // THEN (Verificação do Corpo JSON): Confirma que a lista retornada (array JSON) tem 2 elementos.
                .andExpect(jsonPath("$.length()").value(2));
        
        log.info("✅ GET /api/artists SUCCESS: Lista completa de artistas obtida.");
    }

    @Test
    @DisplayName("GET /api/artists/{id} → retorna o artista (Ana) do banco")
    void getArtistById() throws Exception {

        // WHEN: Executa a requisição GET usando o ID do artista pré-carregado.
        mockMvc.perform(get("/api/artists/" + artist.getId()))
                // THEN (Verificação da Resposta HTTP): Espera status 200 OK.
                .andExpect(status().isOk())
                // THEN (Verificação do Corpo JSON): Confirma o nome do artista retornado.
                .andExpect(jsonPath("$.name").value("Ana Beatriz Silva"));

        log.info("✅ GET /api/artists/{} SUCCESS: Artista '{}' encontrado.", 
                 artist.getId(), artist.getName());
    }

    @Test
    @DisplayName("PUT /api/artists/{id} → atualiza o nome da Ana no banco real")
    void updateArtist() throws Exception {

        // GIVEN: Cria um novo objeto Artist com os detalhes para a atualização.
        Artist updatedDetails = new Artist();
        String newName = "Ana Editada";
        updatedDetails.setName(newName);
        // Cópia dos campos obrigatórios do objeto original para um PUT completo.
        updatedDetails.setEmail(artist.getEmail());
        updatedDetails.setPassword(artist.getPassword());
        updatedDetails.setCpf(artist.getCpf());
        updatedDetails.setImgUrl(artist.getImgUrl());

        // WHEN: Executa a requisição PUT para o endpoint de atualização.
        mockMvc.perform(put("/api/artists/" + artist.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(updatedDetails))) // Serializa o objeto atualizado.
                // THEN (Verificação da Resposta HTTP): Espera status 200 OK.
                .andExpect(status().isOk())
                // THEN (Verificação do Corpo JSON): Confirma que o nome no retorno é o novo nome.
                .andExpect(jsonPath("$.name").value(newName));
        
        log.info("✅ PUT /api/artists/{} SUCCESS: Artista atualizado para '{}'.", 
                 artist.getId(), newName);

        // THEN (Verificação do Banco de Dados): Busca o artista novamente no H2 para garantir que a alteração foi persistida.
        assertEquals(newName,
                artistRepository.findById(artist.getId()).get().getName(),
                "Nome tem que ter sido alterado no banco");
    }

    @Test
    @DisplayName("DELETE /api/artists/{id} → remove o artista do banco")
    void deleteArtist() throws Exception {

        // WHEN: Executa a requisição DELETE para o ID do artista.
        mockMvc.perform(delete("/api/artists/" + artist.getId()))
                // THEN (Verificação da Resposta HTTP): Espera status 204 No Content (remoção bem-sucedida).
                .andExpect(status().isNoContent());

        log.info("✅ DELETE /api/artists/{} SUCCESS: Artista '{}' removido.", 
                 artist.getId(), artist.getName());

        // THEN (Verificação do Banco de Dados): Confirma que o número de registros diminuiu para 1.
        assertEquals(1, artistRepository.count(),
                "Após deletar um artista, banco deve ter 1 registro restante.");
    }

    // ------------------- 2. Testes de Tags -------------------

    @Test
    @DisplayName("POST /api/artists/{artistId}/tags/{tagId} → adiciona uma tag (Artes Visuais) ao Artista (Ana)")
    void addTagToArtist() throws Exception {
        // GIVEN: O artista Ana (ID 2) tem 2 tags (1 e 3) no data.sql.

        // WHEN: Executa a requisição POST para adicionar uma tag existente (ID 2: Artes Visuais).
        mockMvc.perform(post("/api/artists/{artistId}/tags/{tagId}", artist.getId(), TAG_ID_ARTES_VISUAIS))
                // THEN (Verificação da Resposta HTTP): Espera status 200 OK.
                .andExpect(status().isOk())
                // THEN (Verificação do Corpo JSON): Confirma que a lista de tags no retorno agora tem 3 elementos.
                .andExpect(jsonPath("$.listTags.length()").value(3));

        log.info("✅ POST TAG SUCCESS: Tag {} adicionada ao Artist {}.", TAG_ID_ARTES_VISUAIS, artist.getId());

        // THEN (Verificação do Banco de Dados): Verifica diretamente no repositório o tamanho da coleção de tags.
        Artist artistNoBanco = artistRepository.findById(artist.getId()).get();
        assertEquals(3, artistNoBanco.getTags().size(),
                "Artist deve ter 3 tags associadas no banco de dados real após a adição.");
    }

    @Test
    @DisplayName("DELETE /api/artists/{artistId}/tags/{tagId} → remove uma tag (Música Clássica) do Artista (Ana)")
    void removeTagFromArtist() throws Exception {
        // GIVEN: O artista Ana (ID 2) tem 2 tags (1 e 3) no data.sql.

        // WHEN: Executa a requisição DELETE para remover uma tag existente (ID 1: Música Clássica).
        mockMvc.perform(delete("/api/artists/{artistId}/tags/{tagId}", artist.getId(), TAG_ID_MUSICA_CLASSICA))
                // THEN (Verificação da Resposta HTTP): Espera status 200 OK.
                .andExpect(status().isOk())
                // THEN (Verificação do Corpo JSON): Confirma que a lista de tags no retorno agora tem 1 elemento (apenas a tag 3 restante).
                .andExpect(jsonPath("$.listTags.length()").value(1));

        log.info("✅ DELETE TAG SUCCESS: Tag {} removida do Artist {}.", TAG_ID_MUSICA_CLASSICA, artist.getId());

        // THEN (Verificação do Banco de Dados): Verifica diretamente no repositório o tamanho da coleção de tags.
        Artist artistNoBanco = artistRepository.findById(artist.getId()).get();
        assertEquals(1, artistNoBanco.getTags().size(),
                "Artist deve ter 1 tag associada no banco de dados real após a remoção.");
    }
}