package com.linotech.algacomment.commentservice.api.controller;

import com.linotech.algacomment.commentservice.CommentServiceApplication;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(
        classes = CommentServiceApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("test")
@AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class BaseComponentTest {

    @LocalServerPort
    private int port;

    @BeforeEach
    public void setRestAssured() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
    }
}