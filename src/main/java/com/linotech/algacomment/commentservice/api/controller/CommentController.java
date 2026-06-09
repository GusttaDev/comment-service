package com.linotech.algacomment.commentservice.api.controller;

import com.linotech.algacomment.commentservice.api.model.CommentInput;
import com.linotech.algacomment.commentservice.api.model.CommentOutput;
import com.linotech.algacomment.commentservice.domain.service.CommentService;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommentOutput create(@Valid @RequestBody CommentInput input) {
        return commentService.create(input);
    }

    @GetMapping("{commentId}")
    public CommentOutput getOne(@PathVariable UUID commentId) {
        return commentService.getOne(commentId);
    }

    @GetMapping
    public Page<CommentOutput> getAll(Pageable pageable) {
        return commentService.getAll(pageable);
    }
}
