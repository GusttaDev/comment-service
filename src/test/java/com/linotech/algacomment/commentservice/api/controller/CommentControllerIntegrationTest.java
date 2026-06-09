package com.linotech.algacomment.commentservice.api.controller;

import com.linotech.algacomment.commentservice.api.client.ModerationClient;
import com.linotech.algacomment.commentservice.api.exception.ModerationClientBadGatewayException;
import com.linotech.algacomment.commentservice.api.model.CommentInput;
import com.linotech.algacomment.commentservice.api.model.ModerationInput;
import com.linotech.algacomment.commentservice.api.model.ModerationOutput;
import com.linotech.algacomment.commentservice.domain.repository.CommentRepository;
import java.net.SocketTimeoutException;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.ResourceAccessException;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Comment Controller Integration Tests")
class CommentControllerIntegrationTest extends BaseComponentTest {

    public static final String BASE_URI = "/api/comments";
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CommentRepository commentRepository;

    @MockitoBean
    private ModerationClient moderationClient;

    @BeforeEach
    void setUp() {
        commentRepository.deleteAll();
    }

    @Test
    @DisplayName("Cenário 1: Deve criar comentário válido com sucesso")
    void shouldCreateValidComment() throws Exception {
        CommentInput input = CommentInput.builder()
                .author("João Silva")
                .text("Este é um comentário válido e apropriado")
                .build();

        ModerationOutput moderationApproved = ModerationOutput.builder()
                .approved(true)
                .reason("Comment validated successfully")
                .build();

        when(moderationClient.validateComment(any(ModerationInput.class)))
                .thenReturn(moderationApproved);

        mockMvc.perform(post(BASE_URI)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.author").value("João Silva"))
                .andExpect(jsonPath("$.text").value("Este é um comentário válido e apropriado"))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    @DisplayName("Cenário 2: Deve rejeitar comentário com palavras proibidas")
    void shouldRejectCommentWithForbiddenWords() throws Exception {
        CommentInput input = CommentInput.builder()
                .author("Maria Santos")
                .text("Este comentário contém ódio e xingamento")
                .build();

        ModerationOutput moderationRejected = ModerationOutput.builder()
                .approved(false)
                .reason("Comment contains inappropriate words")
                .build();

        when(moderationClient.validateComment(any(ModerationInput.class)))
                .thenReturn(moderationRejected);

        mockMvc.perform(post(BASE_URI)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andDo(print())
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value(containsString("Comment contains inappropriate words")));
    }

    @Test
    @DisplayName("Cenário 3: Deve tratar timeout na moderação")
    void shouldHandleModerationTimeout() throws Exception {
        CommentInput input = CommentInput.builder()
                .author("Pedro Oliveira")
                .text("Comentário que causará timeout na moderação")
                .build();

        when(moderationClient.validateComment(any(ModerationInput.class)))
                .thenThrow(new ResourceAccessException("I/O error on POST request",
                        new SocketTimeoutException("Read timed out")));

        mockMvc.perform(post(BASE_URI)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andDo(print())
                .andExpect(status().isGatewayTimeout());
    }

    @Test
    @DisplayName("Cenário 4: Deve tratar erro de gateway na moderação")
    void shouldHandleModerationGatewayError() throws Exception {
        CommentInput input = CommentInput.builder()
                .author("Ana Costa")
                .text("Comentário que causará erro de gateway")
                .build();

        when(moderationClient.validateComment(any(ModerationInput.class)))
                .thenThrow(new ModerationClientBadGatewayException());

        mockMvc.perform(post(BASE_URI)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andDo(print())
                .andExpect(status().isBadGateway());
    }

    @Test
    @DisplayName("Cenário 5: Deve retornar 404 ao consultar comentário inexistente")
    void shouldReturn404WhenCommentNotFound() throws Exception {
        UUID nonExistentId = UUID.randomUUID();

        mockMvc.perform(get(BASE_URI + "/{commentId}", nonExistentId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(containsString("Comment not found with id: " + nonExistentId)));
    }

    @Test
    @DisplayName("Cenário 6: Deve consultar comentário existente com sucesso")
    void shouldGetExistingComment() throws Exception {
        CommentInput input = CommentInput.builder()
                .author("Carlos Mendes")
                .text("Comentário para teste de consulta")
                .build();

        ModerationOutput moderationApproved = ModerationOutput.builder()
                .approved(true)
                .reason("Comment validated successfully")
                .build();

        when(moderationClient.validateComment(any(ModerationInput.class)))
                .thenReturn(moderationApproved);

        String response = mockMvc.perform(post(BASE_URI)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        UUID commentId = UUID.fromString(objectMapper.readTree(response).get("id").asString());

        mockMvc.perform(get(BASE_URI + "/{commentId}", commentId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(commentId.toString()))
                .andExpect(jsonPath("$.author").value("Carlos Mendes"))
                .andExpect(jsonPath("$.text").value("Comentário para teste de consulta"));
    }

    @Test
    @DisplayName("Cenário 7: Deve listar todos os comentários")
    void shouldListAllComments() throws Exception {
        ModerationOutput moderationApproved = ModerationOutput.builder()
                .approved(true)
                .reason("Comment validated successfully")
                .build();

        when(moderationClient.validateComment(any(ModerationInput.class)))
                .thenReturn(moderationApproved);

        CommentInput input1 = CommentInput.builder()
                .author("Autor 1")
                .text("Primeiro comentário")
                .build();

        CommentInput input2 = CommentInput.builder()
                .author("Autor 2")
                .text("Segundo comentário")
                .build();

        mockMvc.perform(post(BASE_URI)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input1)))
                .andExpect(status().isCreated());

        mockMvc.perform(post(BASE_URI)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input2)))
                .andExpect(status().isCreated());

        mockMvc.perform(get(BASE_URI)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[*].author", containsInAnyOrder("Autor 1", "Autor 2")));
    }
}
