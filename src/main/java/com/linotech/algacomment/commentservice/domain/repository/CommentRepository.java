package com.linotech.algacomment.commentservice.domain.repository;

import com.linotech.algacomment.commentservice.domain.model.Comment;
import com.linotech.algacomment.commentservice.domain.model.CommentId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, CommentId> {
}
