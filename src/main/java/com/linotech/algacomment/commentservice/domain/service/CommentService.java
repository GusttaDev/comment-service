package com.linotech.algacomment.commentservice.domain.service;

import com.linotech.algacomment.commentservice.api.client.ModerationClient;
import com.linotech.algacomment.commentservice.api.model.CommentInput;
import com.linotech.algacomment.commentservice.api.model.CommentOutput;
import com.linotech.algacomment.commentservice.api.model.ModerationInput;
import com.linotech.algacomment.commentservice.api.model.ModerationOutput;
import com.linotech.algacomment.commentservice.common.IdGenerator;
import com.linotech.algacomment.commentservice.domain.model.Comment;
import com.linotech.algacomment.commentservice.domain.model.CommentId;
import com.linotech.algacomment.commentservice.domain.repository.CommentRepository;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final ModerationClient moderationClient;

    public CommentOutput create(CommentInput input) {
        log.info("Creating new comment for author: {}", input.getAuthor());
        Comment comment = buildCommentFromInput(input);

        validateCommentModeration(comment);

        Comment savedComment = commentRepository.save(comment);
        log.info("Comment created successfully with id: {}", savedComment.getId().getValue());

        return mapToOutput(savedComment);
    }

    public CommentOutput getOne(UUID commentId) {
        log.info("Fetching comment with id: {}", commentId);

        return commentRepository.findById(new CommentId(commentId))
                .map(this::mapToOutput)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Comment not found with id: " + commentId
                ));
    }

    public Page<CommentOutput> getAll(Pageable pageable) {
        log.info("Fetching all comments - page: {}, size: {}",
                pageable.getPageNumber(), pageable.getPageSize());

        return commentRepository.findAll(pageable).map(this::mapToOutput);
    }

    private Comment buildCommentFromInput(CommentInput input) {
        return Comment.builder()
                .id(new CommentId(IdGenerator.generateTimeBasedUUID()))
                .author(input.getAuthor())
                .text(input.getText())
                .registeredAt(OffsetDateTime.now())
                .build();
    }

    private void validateCommentModeration(Comment comment) {
        log.debug("Validating comment moderation for id: {}", comment.getId().getValue());

        ModerationInput moderationInput = ModerationInput.builder()
                .commentId(comment.getId().getValue())
                .text(comment.getText())
                .build();

        ModerationOutput moderationOutput = moderationClient.validateComment(moderationInput);

        if (Boolean.FALSE.equals(moderationOutput.getApproved())) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    moderationOutput.getReason()
            );
        }

        log.info("Comment {} approved by moderation", comment.getId().getValue());
    }

    private CommentOutput mapToOutput(Comment comment) {
        return CommentOutput.builder()
                .id(comment.getId().getValue())
                .author(comment.getAuthor())
                .text(comment.getText())
                .createdAt(comment.getRegisteredAt())
                .build();
    }
}
