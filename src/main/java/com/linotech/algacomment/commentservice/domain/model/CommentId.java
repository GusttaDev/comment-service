package com.linotech.algacomment.commentservice.domain.model;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Embeddable
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CommentId implements Serializable {

    private UUID value;

    public CommentId(UUID value) {
        Objects.requireNonNull(value);
        this.value = value;
    }

    public CommentId(String value) {
        Objects.requireNonNull(value);
        this.value = UUID.fromString(value);
    }

    @Override
    public String toString() {
        return  value.toString();
    }
}
