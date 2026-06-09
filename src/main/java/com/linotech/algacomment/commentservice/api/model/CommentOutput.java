package com.linotech.algacomment.commentservice.api.model;

import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class CommentOutput {

    private UUID id;
    private String text;
    private String author;
    private OffsetDateTime createdAt;
}
