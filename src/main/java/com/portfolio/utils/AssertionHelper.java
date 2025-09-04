package com.portfolio.utils;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.hamcrest.Matchers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;

/**
 * Helper para assertions customizadas
 */
public class AssertionHelper {
    private static final Logger logger = LoggerFactory.getLogger(AssertionHelper.class);
    
    @Step("Verificar status code: {expectedStatusCode}")
    public static void assertStatusCode(Response response, int expectedStatusCode) {
        int actualStatusCode = response.getStatusCode();
        logger.info("Verificando status code - Esperado: {}, Atual: {}", 
                   expectedStatusCode, actualStatusCode);
        
        Assert.assertEquals(actualStatusCode, expectedStatusCode,
                "Status code não confere");
    }
    
    @Step("Verificar se campo '{fieldName}' existe")
    public static void assertFieldExists(Response response, String fieldName) {
        logger.info("Verificando existência do campo: {}", fieldName);
        
        response.then().assertThat()
                .body(fieldName, Matchers.notNullValue());
    }
    
    @Step("Verificar tempo de resposta máximo: {maxTime}ms")
    public static void assertResponseTime(Response response, long maxTime) {
        long actualTime = response.getTime();
        logger.info("Verificando tempo de resposta - Máximo: {}ms, Atual: {}ms", 
                   maxTime, actualTime);
        
        Assert.assertTrue(actualTime <= maxTime,
                String.format("Tempo de resposta muito alto: %dms (máximo: %dms)", 
                             actualTime, maxTime));
    }
    
    @Step("Verificar se array não está vazio")
    public static void assertArrayNotEmpty(Response response) {
        logger.info("Verificando se array não está vazio");
        
        response.then().assertThat()
                .body("size()", Matchers.greaterThan(0));
    }
    
    @Step("Verificar tamanho mínimo do array: {minSize}")
    public static void assertArrayMinSize(Object[] array, int minSize) {
        logger.info("Verificando tamanho mínimo do array - Mínimo: {}, Atual: {}", 
                   minSize, array.length);
        
        Assert.assertTrue(array.length >= minSize,
                String.format("Array muito pequeno: %d (mínimo: %d)", 
                             array.length, minSize));
    }
    
    @Step("Verificar igualdade de campos")
    public static void assertFieldEquals(Object actual, Object expected) {
        logger.info("Verificando igualdade - Esperado: {}, Atual: {}", expected, actual);
        
        Assert.assertEquals(actual, expected, "Valores não são iguais");
    }
}
