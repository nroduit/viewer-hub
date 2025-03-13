package org.viewer.hub.back.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Configuration
@Slf4j
public class WebClientConfiguration {


//    http://localhost:8086/service/rest/v1/search?repository=weasis&group=org.weasis.package&maven.extension=zip

//    http://localhost:8086/service/rest/v1/search/assets?repository=weasis&group=org.weasis.package&maven.extension=zip


    @Value("${weasis.repository.url}")
    private String repositoryUrl;

    @Value("${weasis.repository.search-assets-api}")
    private String repositorySearchAssetsApi;

    @Bean
    WebClient webClientSearchAssetsRepository() {
        return WebClient.builder()
                .filter(this.logRequest())
                .filter(this.logResponse())
                .baseUrl("%s%s".formatted(repositoryUrl, repositorySearchAssetsApi))
               .build();

        //    http://localhost:8086/service/rest/v1/search/assets?repository=weasis&group=org.weasis.package&maven.extension=zip

    }


    /**
     * Log requests
     * @return ExchangeFilterFunction
     */
    private ExchangeFilterFunction logRequest() {
        return ExchangeFilterFunction.ofRequestProcessor(clientRequest -> {
            StringBuilder builder = new StringBuilder("Request: \n");
            clientRequest.headers()
                    .forEach((name, values) -> values
                            .forEach(value -> builder.append(name).append(":").append(value).append("\n")));
            LOG.debug(builder.toString());
            return Mono.just(clientRequest);
        });
    }

    /**
     * Log responses
     * @return ExchangeFilterFunction
     */
    private ExchangeFilterFunction logResponse() {
        return ExchangeFilterFunction.ofResponseProcessor(clientResponse -> {
            StringBuilder builder = new StringBuilder("Response: \n");
            clientResponse.headers()
                    .asHttpHeaders()
                    .forEach((name, values) -> values
                            .forEach(value -> builder.append(name).append(":").append(value).append("\n")));
            LOG.debug(builder.toString());
            return Mono.just(clientResponse);
        });
    }

}
