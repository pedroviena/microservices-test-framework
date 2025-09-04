package com.portfolio.base;

import com.portfolio.config.ConfigManager;
import com.portfolio.utils.RestAssuredHelper;
import io.qameta.allure.Step;
import io.restassured.RestAssured;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

import java.lang.reflect.Method;

/**
 * Classe base para todos os testes
 * Contém configurações comuns e setup inicial
 */
public abstract class BaseTest {
    protected static final Logger logger = LoggerFactory.getLogger(BaseTest.class);
    protected ConfigManager config;
    protected RestAssuredHelper restHelper;
    
    @BeforeClass
    public void setupClass() {
        logger.info("Iniciando configuração da classe de teste: {}", 
                   this.getClass().getSimpleName());
        
        config = ConfigManager.getInstance();
        restHelper = new RestAssuredHelper();
        
        // Configurar RestAssured
        RestAssured.baseURI = config.getBaseUrl();
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        
        logger.info("Base URL configurada: {}", config.getBaseUrl());
        logger.info("Ambiente: {}", config.getEnvironment());
    }
    
    @BeforeMethod
    public void setupMethod(Method method) {
        logger.info("Executando teste: {}.{}", 
                   this.getClass().getSimpleName(), method.getName());
    }
    
    @Step("Setup inicial do teste")
    protected void setupTest() {
        logger.debug("Executando setup inicial do teste");
    }
    
    @Step("Cleanup após teste")
    protected void cleanupTest() {
        logger.debug("Executando cleanup após teste");
    }
}
