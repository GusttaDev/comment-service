package com.linotech.algacomment.commentservice.api.client;

import com.linotech.algacomment.commentservice.api.model.ModerationInput;
import com.linotech.algacomment.commentservice.api.model.ModerationOutput;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

@HttpExchange("api/moderate")
public interface ModerationClient {

    @PostExchange
    ModerationOutput validateComment(@RequestBody ModerationInput input);
}
