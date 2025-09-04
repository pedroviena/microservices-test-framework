package com.portfolio.utils;

import com.portfolio.config.ConfigManager;
import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Helper para operações RestAssured com retry logic e logging
 */
public class RestAssuredHelper {
    private static final Logger logger = LoggerFactory.getLogger(RestAssuredHelper.class);
    private final ConfigManager config;
    private final int maxRetries;
    private final int retryDelay;
    
    public RestAssuredHelper() {
        this.config = ConfigManager.getInstance();
        this.maxRetries = config.getIntProperty("retry.max.attempts", 3);
        this.retryDelay = config.getIntProperty("retry.delay.seconds", 2);
    }
    
    private RequestSpecification createRequestSpec() {
        RestAssuredConfig restConfig = RestAssuredConfig.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", config.getDefaultTimeout())
                        .setParam("http.socket.timeout", config.getDefaultTimeout()));
        
        return RestAssured.given()
                .filter(new AllureRestAssured())
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .config(restConfig);
    }
    
    @Step("GET request para {endpoint}")
    public Response performGet(String endpoint) {
        logger.info("Executando GET request para: {}", endpoint);
        
        Response response = createRequestSpec()
                .when()
                .get(endpoint);
        
        logger.info("Response recebido - Status: {}, Tempo: {}ms", 
                   response.getStatusCode(), response.getTime());
        
        return response;
    }
    
    @Step("GET request com retry para {endpoint}")
    public Response performGetWithRetry(String endpoint) {
        return executeWithRetry(() -> performGet(endpoint), endpoint, "GET");
    }
    
    @Step("POST request para {endpoint}")
    public Response performPost(String endpoint, Object body) {
        logger.info("Executando POST request para: {}", endpoint);
        
        Response response = createRequestSpec()
                .body(body)
                .when()
                .post(endpoint);
        
        logger.info("Response recebido - Status: {}, Tempo: {}ms", 
                   response.getStatusCode(), response.getTime());
        
        return response;
    }
    
    @Step("POST request com retry para {endpoint}")
    public Response performPostWithRetry(String endpoint, Object body) {
        return executeWithRetry(() -> performPost(endpoint, body), endpoint, "POST");
    }
    
    @Step("PUT request para {endpoint}")
    public Response performPut(String endpoint, Object body) {
        logger.info("Executando PUT request para: {}", endpoint);
        
        Response response = createRequestSpec()
                .body(body)
                .when()
                .put(endpoint);
        
        logger.info("Response recebido - Status: {}, Tempo: {}ms", 
                   response.getStatusCode(), response.getTime());
        
        return response;
    }
    
    @Step("DELETE request para {endpoint}")
    public Response performDelete(String endpoint) {
        logger.info("Executando DELETE request para: {}", endpoint);
        
        Response response = createRequestSpec()
                .when()
                .delete(endpoint);
        
        logger.info("Response recebido - Status: {}, Tempo: {}ms", 
                   response.getStatusCode(), response.getTime());
        
        return response;
    }
    
    private Response executeWithRetry(ResponseSupplier supplier, String endpoint, String method) {
        Exception lastException = null;
        
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                logger.debug("Tentativa {} de {} para {} {}", attempt, maxRetries, method, endpoint);
                Response response = supplier.get();
                
                if (response.getStatusCode() < 500) {
                    return response;
                }
                
                logger.warn("Erro de servidor ({}). Tentativa {} de {}", 
                           response.getStatusCode(), attempt, maxRetries);
                
            } catch (Exception e) {
                lastException = e;
                logger.warn("Erro na tentativa {} de {}: {}", attempt, maxRetries, e.getMessage());
            }
            
            if (attempt < maxRetries) {
                try {
                    Thread.sleep(retryDelay * 1000L);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Thread interrompida durante retry", e);
                }
            }
        }
        
        throw new RuntimeException("Falha após " + maxRetries + " tentativas", lastException);
    }
    
    @FunctionalInterface
    private interface ResponseSupplier {
        Response get() throws Exception;
    }
}
