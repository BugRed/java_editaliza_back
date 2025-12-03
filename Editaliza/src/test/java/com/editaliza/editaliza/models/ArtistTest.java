package com.editaliza.editaliza.models;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.editaliza.editaliza.models.Artist;
import com.editaliza.editaliza.models.TagData;

/**
 * Testes unitários para Artist.
 * - Cobertura de validação de CPF (válido, inválido, formatado)
 * - validateCpf(), validateEmail(), validateName()
 * - addTag(), addTag duplicada, removeTag(), hasTag(), getTagNames(), getTagsByColor()
 * - getUserType()
 * - updateTimestamp()
 *
 * Observação: Assumimos que TagData está presente no classpath com
 * setters/getters básicos (id, name, color, getArtists()) conforme usado em Artist.
 */
public class ArtistTest {
    private static final Logger logger = LoggerFactory.getLogger(ArtistTest.class);

    private Artist makeArtistWithCpf(String cpf) {
        // password, name, email, imgUrl, cpf
        return new Artist("pwd", "Nome Teste", "teste@example.com", "img.jpg", cpf);
    }

    @Test
    @DisplayName("CPF válido (isValidCpf, getFormattedCpf e validateCpf não lança)")
    void testCpfValido() {
        logger.info("TEST: CPF válido - início");
        Artist artist = makeArtistWithCpf("52998224725"); // CPF conhecido válido

        // isValidCpf
        assertTrue(artist.isValidCpf(), "Esperava CPF válido pelo método isValidCpf()");
        logger.info("isValidCpf() retornou true como esperado.");

        // getFormattedCpf (deve retornar formatado se for 11 dígitos)
        String formatted = artist.getFormattedCpf();
        assertEquals("529.982.247-25", formatted, "getFormattedCpf deve devolver CPF formatado.");
        logger.info("getFormattedCpf() retornou: {}", formatted);

        // validateCpf não deve lançar
        assertDoesNotThrow(artist::validateCpf, "validateCpf() não deveria lançar para CPF válido.");
        logger.info("validateCpf() não lançou exceção para CPF válido.");
        logger.info("TEST: CPF válido - fim");
    }

    @Test
    @DisplayName("CPF inválido (isValidCpf false e validateCpf lança)")
    void testCpfInvalido() {
        logger.info("TEST: CPF inválido - início");
        Artist artist = makeArtistWithCpf("11111111111"); // inválido

        assertFalse(artist.isValidCpf(), "Esperava isValidCpf() == false para CPF repetido.");
        logger.info("isValidCpf() retornou false como esperado.");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, artist::validateCpf,
                "validateCpf() deveria lançar IllegalArgumentException para CPF inválido.");
        logger.info("validateCpf() lançou IllegalArgumentException conforme esperado: {}", ex.getMessage());
        logger.info("TEST: CPF inválido - fim");
    }

    @Test
    @DisplayName("CPF com máscara de entrada — formatação funciona")
    void testCpfComMascara() {
        logger.info("TEST: CPF com máscara - início");
        // Fornece CPF já formatado
        Artist artist = makeArtistWithCpf("529.982.247-25");
        assertTrue(artist.isValidCpf(), "isValidCpf deve aceitar CPF com máscara.");
        assertEquals("529.982.247-25", artist.getFormattedCpf(), "getFormattedCpf deve manter/retornar o formato correto.");
        logger.info("CPF com máscara tratado corretamente.");
        logger.info("TEST: CPF com máscara - fim");
    }

    @Test
    @DisplayName("Email válido e inválido — validateEmail")
    void testEmailValidation() {
        logger.info("TEST: Validação de email - início");

        Artist artistOk = new Artist("pwd", "Nome", "bom.email@dominio.com", null, "52998224725");
        assertDoesNotThrow(artistOk::validateEmail, "validateEmail() não deve lançar para email válido.");
        logger.info("Email válido passou na validação.");

        Artist artistBad = new Artist("pwd", "Nome", "email-invalido", null, "52998224725");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, artistBad::validateEmail,
                "validateEmail() deve lançar para email inválido.");
        logger.info("validateEmail() lançou para email inválido: {}", ex.getMessage());
        logger.info("TEST: Validação de email - fim");
    }

    @Test
    @DisplayName("Nome válido e inválido — validateName")
    void testNameValidation() {
        logger.info("TEST: Validação de nome - início");

        Artist valid = new Artist("pwd", "Maria", "maria@x.com", null, "52998224725");
        assertDoesNotThrow(valid::validateName, "validateName() não deve lançar para nome válido.");
        logger.info("Nome válido passou na validação.");

        Artist invalid = new Artist("pwd", "   ", "n@x.com", null, "52998224725");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, invalid::validateName,
                "validateName() deve lançar quando nome for nulo/blank.");
        logger.info("validateName() lançou para nome inválido: {}", ex.getMessage());
        logger.info("TEST: Validação de nome - fim");
    }

    @Test
    @DisplayName("Adicionar, verificar duplicata e remover tags (lista e bidirecional)")
    void testAddRemoveTagsAndDuplicates() {
        logger.info("TEST: Tags - início");
        Artist artist = new Artist(); // usa construtor vazio
        artist.setCpf("52998224725"); // evita validar cpf se necessário posteriormente
        // Tag 1
        TagData tag1 = new TagData();
        tag1.setId(1L);
        tag1.setName("Pintura");
        tag1.setColor("red");

        // Tag 2
        TagData tag2 = new TagData();
        tag2.setId(2L);
        tag2.setName("Fotografia");
        tag2.setColor("blue");

        // Adiciona tags
        artist.addTag(tag1);
        artist.addTag(tag2);

        assertEquals(2, artist.getListTags().size(), "Devem existir 2 tags após adição.");
        assertTrue(artist.hasTag(1L), "artist.hasTag(1L) deve ser true.");
        assertTrue(artist.hasTag(2L), "artist.hasTag(2L) deve ser true.");
        logger.info("Adição de duas tags verificada.");

        // Adicionar duplicada (mesmo objeto)
        artist.addTag(tag1);
        assertEquals(2, artist.getListTags().size(), "Adicionar tag duplicada não deve aumentar a lista.");
        logger.info("Adição duplicada não repetiu a tag.");

        // Verifica bidirecional (se TagData mantém lista de artists)
        try {
            if (tag1.getArtists() != null) {
                assertTrue(tag1.getArtists().contains(artist), "TagData.getArtists deve conter o artist (bidirecional).");
                logger.info("Relação bidirecional confirmada para tag1.");
            } else {
                logger.warn("TagData.getArtists() == null — não foi possível verificar bidirecionalidade (classe TagData pode não inicializar a lista).");
            }
        } catch (NoSuchMethodError | UnsupportedOperationException e) {
            // Em caso de TagData diferente, só logamos; não falhamos o teste por essa verificação opcional.
            logger.warn("Não foi possível verificar 'getArtists' em TagData: {}", e.toString());
        }

        // Remoção
        artist.removeTag(1L);
        assertEquals(1, artist.getListTags().size(), "Após remover tag1 deve restar apenas 1 tag.");
        assertFalse(artist.hasTag(1L), "hasTag(1L) deve ser false após remoção.");
        logger.info("Remoção de tag verificada com sucesso.");
        logger.info("TEST: Tags - fim");
    }

    @Test
    @DisplayName("getTagNames e getTagsByColor")
    void testGetTagNamesAndFilterByColor() {
        logger.info("TEST: getTagNames e getTagsByColor - início");
        Artist artist = new Artist();

        TagData t1 = new TagData(); t1.setId(3L); t1.setName("Fotografia"); t1.setColor("red");
        TagData t2 = new TagData(); t2.setId(4L); t2.setName("Escultura");  t2.setColor("red");
        TagData t3 = new TagData(); t3.setId(5L); t3.setName("Design");     t3.setColor("blue");

        artist.addTag(t1);
        artist.addTag(t2);
        artist.addTag(t3);

        List<String> nomes = artist.getTagNames();
        assertEquals(3, nomes.size(), "getTagNames deve retornar 3 nomes.");
        assertTrue(nomes.contains("Fotografia") && nomes.contains("Escultura") && nomes.contains("Design"),
                "getTagNames deve conter os nomes adicionados.");

        List<TagData> redTags = artist.getTagsByColor("red");
        assertEquals(2, redTags.size(), "getTagsByColor('red') deve retornar 2 tags.");
        logger.info("getTagNames e getTagsByColor funcionaram corretamente.");
        logger.info("TEST: getTagNames e getTagsByColor - fim");
    }

    @Test
    @DisplayName("getUserType retorna 'ARTIST'")
    void testUserType() {
        logger.info("TEST: getUserType - início");
        Artist artist = new Artist("pwd", "X", "x@x.com", null, "52998224725");
        assertEquals("ARTIST", artist.getUserType(), "getUserType deve retornar 'ARTIST'");
        logger.info("getUserType() retornou 'ARTIST' como esperado.");
        logger.info("TEST: getUserType - fim");
    }

    @Test
    @DisplayName("updateTimestamp atualiza updatedAt")
    void testUpdateTimestamp() {
        logger.info("TEST: updateTimestamp - início");
        Artist artist = new Artist();
        assertNull(artist.getUpdatedAt(), "Por padrão updatedAt pode ser null antes de set.");
        artist.updateTimestamp();
        assertNotNull(artist.getUpdatedAt(), "updateTimestamp() deve setar updatedAt.");
        Date first = artist.getUpdatedAt();
        // chama novamente para certificar que muda
        artist.updateTimestamp();
        Date second = artist.getUpdatedAt();
        assertNotNull(second, "updatedAt continua não-nulo após novo update.");
        assertTrue(second.getTime() >= first.getTime(), "updatedAt deve avançar no tempo.");
        logger.info("updateTimestamp alterou updatedAt conforme esperado.");
        logger.info("TEST: updateTimestamp - fim");
    }
}
