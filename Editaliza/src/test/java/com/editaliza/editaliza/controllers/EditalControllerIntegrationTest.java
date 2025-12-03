package com.editaliza.editaliza.controllers;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import com.editaliza.editaliza.models.Edital;
import com.editaliza.editaliza.models.EditalStatus;
import com.editaliza.editaliza.models.Proposer;
import com.editaliza.editaliza.repositories.EditalRepository;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static com.editaliza.editaliza.models.EditalStatus.PUBLISHED;

import jakarta.transaction.Transactional;

/**
 * Classe de Teste de Integração para a EditalController.
 * Simula requisições HTTP para testar a camada de Controller junto com as camadas Service e Repository.
 */
@SpringBootTest // 1. Carrega o contexto completo da aplicação Spring Boot.
@AutoConfigureMockMvc // 2. Configura e injeta o MockMvc para simular as chamadas HTTP.
@Transactional // 3. Garante que cada teste execute em uma transação e faça rollback, isolando o estado do banco de dados (H2).
class EditalControllerIntegrationTest {

        // Logger para observabilidade e rastreamento dos testes.
        private static final Logger log = LoggerFactory.getLogger(EditalControllerIntegrationTest.class);

        // IDs fixos baseados no data.sql para referência.
        private static final Long EXISTING_PROPOSER_ID = 1L;
        private static final Long EXISTING_EDITAL_ID = 1L;
        private static final Long TAG_ID_ARTES_VISUAIS = 2L;

        @Autowired
        private MockMvc mockMvc; // Utilitário para simular requisições HTTP (o passo WHEN).

        @Autowired
        private ObjectMapper mapper; // Utilitário do Jackson para serializar/desserializar JSON (payloads).

        @Autowired
        private EditalRepository editalRepository; // Repositório para validação direta no banco de dados (o passo THEN final).

        private Edital existingEdital; // Edital pré-carregado para ser usado em testes de PUT/DELETE/GET por ID.

        /**
         * Configuração executada antes de cada teste.
         * Carrega uma entidade de Edital pré-existente do banco de dados (H2).
         */
        @BeforeEach
        void setup() {
                // GIVEN: Encontra o Edital #1 no H2 para servir de base para os testes.
                existingEdital = editalRepository.findById(EXISTING_EDITAL_ID).orElseThrow(
                                () -> new RuntimeException(
                                                "Edital de teste (ID " + EXISTING_EDITAL_ID
                                                                + ") não encontrado. Verifique o data.sql."));

                log.info("Testes usando Edital ID {} ('{}') pré-existente.",
                                existingEdital.getId(), existingEdital.getTitle());
        }

        // --- UTILS ---

        /**
         * Cria o payload de criação de Edital no formato DTO (EditalCreationRequest): 
         * { "edital": {...}, "proposerId": 1 }
         */
        private String createEditalCreationPayload(String title) throws Exception {
                // Dados básicos do objeto Edital
                Map<String, Object> editalDetails = new HashMap<>();
                editalDetails.put("title", title);
                editalDetails.put("description", "Descrição do edital " + title);
                editalDetails.put("status", "DRAFT");
                editalDetails.put("publishDate", new Date());
                editalDetails.put("endDate", new Date(System.currentTimeMillis() + 86400000));

                // Estrutura do DTO EditalCreationRequest
                Map<String, Object> payload = new HashMap<>();
                payload.put("edital", editalDetails);
                payload.put("proposerId", EXISTING_PROPOSER_ID);

                return mapper.writeValueAsString(payload); // Serializa para JSON.
        }

        // ------------------- 1. Testes CRUD -------------------
        
        @Test
        @DisplayName("POST /api/editais → cria um novo edital no banco")
        void createEdital() throws Exception {
                // GIVEN: Prepara o título e o payload JSON.
                String editalTitle = "Novo Edital Teste Log";
                String jsonPayload = createEditalCreationPayload(editalTitle);
                long initialCount = editalRepository.count();

                // WHEN: Executa a requisição POST simulada.
                MvcResult result = mockMvc.perform(post("/api/editais")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonPayload))
                                // THEN (Resposta HTTP): Espera status 201 Created.
                                .andExpect(status().isCreated())
                                // THEN (Corpo JSON): Confirma o título no objeto de retorno.
                                .andExpect(jsonPath("$.title").value(editalTitle))
                                .andReturn();

                // LOG: Relata o sucesso da criação e o ID gerado.
                Long createdId = mapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
                log.info("✅ POST /api/editais SUCCESS: Edital '{}' criado com ID {}.",
                                editalTitle, createdId);

                // THEN (Banco de Dados): Garante que o número total de registros aumentou.
                assertEquals(initialCount + 1, editalRepository.count(),
                                "Após criar novo edital, o número de registros deve ter aumentado em 1.");
        }

        @Test
        @DisplayName("GET /api/editais → deve retornar a lista de editais Publicados")
        void getAllPublishedEditals() throws Exception {

                // WHEN: Executa a requisição GET na listagem.
                mockMvc.perform(get("/api/editais"))
                                // THEN (Resposta HTTP): Espera status 200 OK.
                                .andExpect(status().isOk())
                                // THEN (Corpo JSON): Assume que apenas 1 edital está PUBLISHED/OPEN no data.sql.
                                .andExpect(jsonPath("$.length()").value(1));

                // LOG: Relata o sucesso da busca.
                log.info("✅ GET /api/editais SUCCESS: Lista de editais Publicados obtida.");
        }

        @Test
        @DisplayName("GET /api/editais/{id} → retorna o Edital existente")
        void getEditalById() throws Exception {

                // WHEN: Executa a requisição GET com o ID pré-existente.
                mockMvc.perform(get("/api/editais/" + existingEdital.getId()))
                                // THEN (Resposta HTTP): Espera status 200 OK.
                                .andExpect(status().isOk())
                                // THEN (Corpo JSON): Confirma o título do edital retornado.
                                .andExpect(jsonPath("$.title").value(existingEdital.getTitle()));

                // LOG: Relata o sucesso da busca por ID.
                log.info("✅ GET /api/editais/{} SUCCESS: Edital '{}' encontrado.",
                                existingEdital.getId(), existingEdital.getTitle());
        }

        @Test
        @DisplayName("PUT /api/editais/{id} → atualiza o título do Edital no banco real")
        void updateEdital() throws Exception {

                // GIVEN: Cria um objeto transiente para o payload de atualização, copiando dados.
                Edital payloadEdital = new Edital();
                payloadEdital.setId(existingEdital.getId());
                payloadEdital.setDescription(existingEdital.getDescription());
                payloadEdital.setPublishDate(existingEdital.getPublishDate());
                payloadEdital.setEndDate(existingEdital.getEndDate());
                payloadEdital.setStatus(existingEdital.getStatus());
                payloadEdital.setInscriptionLink(existingEdital.getInscriptionLink());
                payloadEdital.setCompleteEditalLink(existingEdital.getCompleteEditalLink());
                payloadEdital.setImgCoverUrl(existingEdital.getImgCoverUrl());

                // Define a nova alteração.
                String newTitle = "Edital Título Editado";
                payloadEdital.setTitle(newTitle);

                // IMPORTANTE: Define o Proposer como NULL para evitar problemas de serialização 
                // com o proxy Lazy-Loading do Hibernate, que pode ser ativado no teste.
                payloadEdital.setProposer(null);

                String jsonPayload = mapper.writeValueAsString(payloadEdital);

                // WHEN: Executa a requisição PUT simulada.
                mockMvc.perform(put("/api/editais/" + existingEdital.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonPayload))
                                // THEN (Resposta HTTP): Espera status 200 OK.
                                .andExpect(status().isOk())
                                // THEN (Corpo JSON): Confirma que o título retornado foi o novo.
                                .andExpect(jsonPath("$.title").value(newTitle));

                // LOG: Relata o sucesso da atualização.
                log.info("✅ PUT /api/editais/{} SUCCESS: Edital atualizado para '{}'.",
                                existingEdital.getId(), newTitle);

                // THEN (Banco de Dados): Confirma que o novo título foi persistido.
                assertEquals(newTitle,
                                editalRepository.findById(existingEdital.getId()).get().getTitle(),
                                "O título deve ter sido alterado no banco após o PUT.");
        }

        // ------------------- 2. Teste de Status (PATCH) -------------------

        @Test
        @DisplayName("PATCH /api/editais/{id}/status → atualiza o status para 'PUBLISHED'")
        void updateEditalStatus() throws Exception {
                // GIVEN: Payload específico para PATCH de status: { "newStatus": "PUBLISHED" }
                Map<String, String> statusPayload = new HashMap<>();
                statusPayload.put("newStatus", "PUBLISHED");
                String jsonPayload = mapper.writeValueAsString(statusPayload);
                EditalStatus oldStatus = existingEdital.getStatus();

                // WHEN: Executa a requisição PATCH simulada.
                mockMvc.perform(patch("/api/editais/" + existingEdital.getId() + "/status")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonPayload))
                                // THEN (Resposta HTTP): Espera status 200 OK.
                                .andExpect(status().isOk())
                                // THEN (Corpo JSON): Confirma o novo status no retorno.
                                .andExpect(jsonPath("$.status").value("PUBLISHED"));

                // LOG: Relata o sucesso da alteração de status.
                log.info("✅ PATCH STATUS SUCCESS: Edital {} status alterado de '{}' para 'PUBLISHED'.",
                                existingEdital.getId(), oldStatus);

                // THEN (Banco de Dados): Confirma que o status foi atualizado no banco.
                assertEquals(PUBLISHED,
                                editalRepository.findById(existingEdital.getId()).get().getStatus(),
                                "O status deve ser 'PUBLISHED' no banco após o PATCH.");
        }

        // ------------------- 3. Testes de Tags -------------------

        @Test
        @DisplayName("POST /api/editais/{editalId}/tags/{tagId} → adiciona uma tag (Artes Visuais)")
        void addTagToEdital() throws Exception {
                // GIVEN: O Edital #1 tem 1 tag no data.sql (assumindo que 1 tag já existe)

                // WHEN: Executa a requisição POST para adicionar a tag #2.
                mockMvc.perform(post("/api/editais/{editalId}/tags/{tagId}", existingEdital.getId(),
                                TAG_ID_ARTES_VISUAIS))
                                // THEN (Resposta HTTP): Espera status 200 OK.
                                .andExpect(status().isOk())
                                // THEN (Corpo JSON): Confirma que a lista de tags agora tem 2 elementos.
                                .andExpect(jsonPath("$.listTags.length()").value(2));

                // LOG: Relata o sucesso da associação de tag.
                log.info("✅ POST TAG SUCCESS: Tag {} adicionada ao Edital {}.",
                                TAG_ID_ARTES_VISUAIS, existingEdital.getId());

                // THEN (Banco de Dados): Verifica se a coleção de tags no banco foi atualizada.
                Edital editalNoBanco = editalRepository.findById(existingEdital.getId()).get();
                assertEquals(2, editalNoBanco.getListTags().size(),
                                "Edital deve ter 2 tags associadas no banco de dados real após a adição.");
        }
        
        // ------------------- 4. Teste de Exclusão (DELETE) -------------------

        @Test
        @DisplayName("DELETE /api/editais/{id} → remove um edital temporário do banco")
        void deleteEdital() throws Exception {
                // GIVEN (Preparação): Cria um Edital isolado especificamente para ser deletado, 
                // garantindo que não afete outros testes.

                Edital editalToDelete = new Edital();
                editalToDelete.setTitle("Edital Temporário para DELETE");
                editalToDelete.setDescription("Descrição para delete");
                editalToDelete.setStatus(EditalStatus.DRAFT); // A regra de negócio permite deletar DRAFTs.

                // Busca o Proposer #1 do Edital existente e associa.
                Proposer proposer = existingEdital.getProposer();
                editalToDelete.setProposer(proposer);

                // Define as datas obrigatórias.
                Date now = new Date();
                editalToDelete.setCreatedAt(now);
                editalToDelete.setUpdatedAt(now);
                editalToDelete.setPublishDate(now);
                editalToDelete.setEndDate(new Date(now.getTime() + 86400000)); 

                // Salva no repositório para obter um ID real antes do teste de DELETE.
                editalRepository.save(editalToDelete);
                Long idToDelete = editalToDelete.getId();
                long initialCount = editalRepository.count();

                // WHEN: Executa a requisição DELETE simulada.
                mockMvc.perform(delete("/api/editais/" + idToDelete))
                                // THEN (Resposta HTTP): Espera status 204 No Content.
                                .andExpect(status().isNoContent());

                // LOG: Relata o sucesso da exclusão.
                log.info("✅ DELETE /api/editais/{} SUCCESS: Edital temporário removido.", idToDelete);

                // THEN (Banco de Dados): 
                // 1. Garante que o número de registros diminuiu.
                assertEquals(initialCount - 1, editalRepository.count(),
                                "Após deletar um edital, o número de registros deve ter diminuído em 1.");
                // 2. Confirma que a entidade não pode mais ser encontrada no banco.
                assertFalse(editalRepository.findById(idToDelete).isPresent(),
                                "O Edital deletado não deve ser encontrado no banco.");
        }
}