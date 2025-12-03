package com.editaliza.editaliza.services;

import com.editaliza.editaliza.models.CommentData;
import com.editaliza.editaliza.models.Edital;
import com.editaliza.editaliza.models.UserData;
import com.editaliza.editaliza.models.CommentStatus;
import com.editaliza.editaliza.repositories.CommentRepository;
import com.editaliza.editaliza.repositories.EditalRepository;
import com.editaliza.editaliza.repositories.UserRepository;
import com.editaliza.editaliza.exceptions.ResourceNotFoundException;
import com.editaliza.editaliza.exceptions.BusinessException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger; // Importar SLF4J Logger
import org.slf4j.LoggerFactory; // Importar SLF4J LoggerFactory

import java.util.Optional;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// 1. Usa o MockitoExtension para inicializar os mocks
@ExtendWith(MockitoExtension.class)
public class CommentServiceTest {

    // 🌟 Adiciona o Logger para observabilidade dos testes
    private static final Logger log = LoggerFactory.getLogger(CommentServiceTest.class);

    // 2. Cria mocks para as dependências do Service
    @Mock
    private CommentRepository commentRepository;
    
    @Mock
    private UserRepository userRepository;

    @Mock
    private EditalRepository editalRepository;

    // 3. Injeta os mocks na instância real do Service a ser testada
    @InjectMocks
    private CommentService commentService;

    // Dados de teste
    private CommentData pendingComment;
    private UserData author;
    private Edital edital;
    
    // IDs de teste
    private final Long COMMENT_ID = 5L;
    private final Long USER_ID = 1L;
    private final Long EDITAL_ID = 10L;
    private final String COMMENT_CONTENT = "Este é um comentário de teste.";

    // Executado antes de cada teste para configurar o ambiente
    @BeforeEach
    void setUp() {
        // Inicializa dados básicos de teste
        author = new UserData() {
            @Override
            public String getUserType() { return "TEST"; }
        };
        author.setId(USER_ID);
        author.setName("Autor Teste");
        
        edital = new Edital();
        edital.setId(EDITAL_ID);
        edital.setTitle("Edital Teste");
        edital.setListComment(new java.util.ArrayList<>());

        pendingComment = new CommentData();
        pendingComment.setId(COMMENT_ID);
        pendingComment.setAuthor(author);
        pendingComment.setEdital(edital);
        pendingComment.setStatus(CommentStatus.PENDING);
        pendingComment.setApproved(false);
        pendingComment.setContent(COMMENT_CONTENT);
        pendingComment.setCreatedAt(new Date());
    }

    // -------------------------------------------------------------------------
    // CREATE OPERATION
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("createComment → deve criar e salvar um novo comentário PENDING")
    void createComment_shouldCreateAndSaveNewComment() {
        // GIVEN: Configura os mocks para encontrar o Autor e o Edital
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(author));
        when(editalRepository.findById(EDITAL_ID)).thenReturn(Optional.of(edital));
        
        // GIVEN: Mock para salvar o comentário (simulando o retorno do DB com ID)
        Long generatedId = 100L;
        when(commentRepository.save(any(CommentData.class))).thenAnswer(invocation -> {
            CommentData newComment = invocation.getArgument(0);
            newComment.setId(generatedId); // Simula o ID gerado pelo DB
            return newComment;
        });

        // WHEN: Chama o método de criação
        CommentData createdComment = commentService.createComment(USER_ID, EDITAL_ID, COMMENT_CONTENT);

        // THEN: Verifica se o resultado é o esperado
        assertNotNull(createdComment, "O comentário criado não deve ser nulo.");
        assertEquals(COMMENT_CONTENT, createdComment.getContent(), "O conteúdo deve ser o enviado.");
        assertEquals(CommentStatus.PENDING, createdComment.getStatus(), "O status inicial deve ser PENDING.");
        
        // 🌟 LOG DE SUCESSO PERSONALIZADO
        log.info("✅ CREATE COMMENT SUCCESS: Comentário ID {} criado (PENDING) para Edital {} pelo User {}.", 
                 generatedId, EDITAL_ID, USER_ID);
        
        // THEN: Verifica se o método save foi chamado uma vez
        verify(commentRepository, times(1)).save(any(CommentData.class));
    }
    
    @Test
    @DisplayName("createComment → lança exceção se o Autor não for encontrado")
    void createComment_shouldThrowException_whenUserNotFound() {
        // GIVEN: Configura o mock para não encontrar o Autor
        Long nonExistentUserId = 99L;
        when(userRepository.findById(nonExistentUserId)).thenReturn(Optional.empty());

        // WHEN & THEN: Verifica se a exceção correta é lançada
        assertThrows(ResourceNotFoundException.class, () -> {
            commentService.createComment(nonExistentUserId, EDITAL_ID, COMMENT_CONTENT);
        }, "Deve lançar ResourceNotFoundException para usuário inexistente.");
        
        // 🌟 LOG DE FALHA ESPERADA
        log.info("⚠️ CREATE COMMENT FAILURE (Esperado): ResourceNotFoundException lançada para User ID {}.", nonExistentUserId);
        
        // THEN: Verifica que o método save NUNCA foi chamado
        verify(commentRepository, never()).save(any(CommentData.class));
    }

    // -------------------------------------------------------------------------
    // READ OPERATIONS
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("findById → retorna o comentário quando o ID existe")
    void findCommentById_shouldReturnComment_whenIdExists() {
        // GIVEN: Configura o mock para retornar o comentário
        when(commentRepository.findById(COMMENT_ID)).thenReturn(Optional.of(pendingComment));

        // WHEN: Chama o método do Service
        CommentData foundComment = commentService.findCommentById(COMMENT_ID);

        // THEN: Verifica se o resultado é o esperado
        assertNotNull(foundComment);
        assertEquals(COMMENT_ID, foundComment.getId());
        
        // 🌟 LOG DE SUCESSO PERSONALIZADO
        log.info("✅ FIND BY ID SUCCESS: Comentário ID {} encontrado.", COMMENT_ID);
        verify(commentRepository, times(1)).findById(COMMENT_ID);
    }

    @Test
    @DisplayName("findById → lança exceção quando o ID não existe")
    void findCommentById_shouldThrowException_whenIdDoesNotExist() {
        // GIVEN: Configura o mock para retornar Optional.empty()
        Long nonExistentCommentId = 99L;
        when(commentRepository.findById(nonExistentCommentId)).thenReturn(Optional.empty());

        // WHEN & THEN: Verifica se a exceção correta é lançada
        assertThrows(ResourceNotFoundException.class, () -> {
            commentService.findCommentById(nonExistentCommentId);
        });
        
        // 🌟 LOG DE FALHA ESPERADA
        log.info("⚠️ FIND BY ID FAILURE (Esperado): ResourceNotFoundException lançada para Comment ID {}.", nonExistentCommentId);
        verify(commentRepository, times(1)).findById(nonExistentCommentId);
    }

    // -------------------------------------------------------------------------
    // MODERATION OPERATIONS
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("approveComment → aprova o comentário PENDING e salva")
    void approveComment_shouldApprovePendingComment() {
        // GIVEN: Configura o mock para encontrar o comentário pendente
        when(commentRepository.findById(COMMENT_ID)).thenReturn(Optional.of(pendingComment));
        
        // GIVEN: Configura o mock para salvar (retorna o próprio objeto atualizado)
        when(commentRepository.save(any(CommentData.class))).thenReturn(pendingComment);

        // WHEN: Chama o método de aprovação
        CommentData approvedComment = commentService.approveComment(COMMENT_ID);

        // THEN: Verifica se o status foi alterado e se foi salvo
        assertEquals(CommentStatus.APPROVED, approvedComment.getStatus());
        assertTrue(approvedComment.isApproved());
        
        // 🌟 LOG DE SUCESSO PERSONALIZADO
        log.info("✅ APPROVE COMMENT SUCCESS: Comentário ID {} aprovado com sucesso.", COMMENT_ID);
        verify(commentRepository, times(1)).save(pendingComment);
    }
    
    @Test
    @DisplayName("approveComment → lança exceção para comentários não PENDING")
    void approveComment_shouldThrowException_whenCommentIsNotPending() {
        // GIVEN: Configura o comentário como já aprovado
        CommentData alreadyApprovedComment = new CommentData();
        alreadyApprovedComment.setId(COMMENT_ID);
        alreadyApprovedComment.setStatus(CommentStatus.APPROVED);
        alreadyApprovedComment.setApproved(true);

        // GIVEN: Configura o mock para encontrar o comentário
        when(commentRepository.findById(COMMENT_ID)).thenReturn(Optional.of(alreadyApprovedComment));

        // WHEN & THEN: Verifica se a exceção de negócio (BusinessException) é lançada
        assertThrows(BusinessException.class, () -> {
            commentService.approveComment(COMMENT_ID);
        }, "Deve lançar BusinessException para comentário já aprovado.");
        
        // 🌟 LOG DE FALHA ESPERADA
        log.info("⚠️ APPROVE COMMENT FAILURE (Esperado): BusinessException lançada para comentário ID {} já APROVADO.", COMMENT_ID);
        
        // THEN: Verifica que o método save NUNCA foi chamado
        verify(commentRepository, never()).save(any(CommentData.class));
    }
}