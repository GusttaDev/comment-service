package com.linotech.algacomment.commentservice.api.config;

import com.linotech.algacomment.commentservice.api.client.ModerationClient;
import com.linotech.algacomment.commentservice.api.exception.ModerationClientBadGatewayException;
import java.time.Duration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class RestClientConfig {

    private static final String MODERATION_SERVICE_BASE_URL = "http://localhost:8081";
    private static final int CONNECTION_TIMEOUT_SECONDS = 5;
    private static final int READ_TIMEOUT_SECONDS = 5;

    @Bean
    public RestClient moderationServiceRestClient(RestClient.Builder builder) {
        return builder
                .baseUrl(MODERATION_SERVICE_BASE_URL)
                .requestFactory(clientHttpRequestFactory())
                .defaultStatusHandler(HttpStatusCode::isError, (request, response) -> {
                    throw new ModerationClientBadGatewayException();
                })
                .build();
    }

    @Bean
    public ModerationClient moderationClient(RestClient moderationServiceRestClient) {
        RestClientAdapter adapter = RestClientAdapter.create(moderationServiceRestClient);
        HttpServiceProxyFactory proxyFactory = HttpServiceProxyFactory.builderFor(adapter).build();
        return proxyFactory.createClient(ModerationClient.class);
    }

    @Bean
    public ClientHttpRequestFactory clientHttpRequestFactory() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(CONNECTION_TIMEOUT_SECONDS));
        factory.setReadTimeout(Duration.ofSeconds(READ_TIMEOUT_SECONDS));
        return factory;
    }

}

