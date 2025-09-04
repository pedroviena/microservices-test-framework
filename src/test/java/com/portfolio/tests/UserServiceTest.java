package com.portfolio.tests;

import com.portfolio.base.BaseTest;
import com.portfolio.models.User;
import com.portfolio.utils.AssertionHelper;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

/**
 * Testes para o serviço de usuários
 */
@Epic("Microservices API Testing")
@Feature("User Service")
public class UserServiceTest extends BaseTest {
    
    @Test
    @Story("Get User by ID")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verifica se um usuário pode ser recuperado pelo ID")
    public void testGetUserById() {
        // Arrange
        int userId = 1;
        
        // Act
        Response response = restHelper.performGetWithRetry("/users/" + userId);
        
        // Assert
        AssertionHelper.assertStatusCode(response, 200);
        AssertionHelper.assertFieldExists(response, "id");
        AssertionHelper.assertFieldExists(response, "name");
        AssertionHelper.assertFieldExists(response, "email");
        AssertionHelper.assertResponseTime(response, 5000);
        
        User user = response.as(User.class);
        AssertionHelper.assertFieldEquals(user.getId(), userId);
        
        logger.info("Usuário recuperado com sucesso: {}", user.getName());
    }
    
    @Test
    @Story("Get All Users")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifica se todos os usuários podem ser listados")
    public void testGetAllUsers() {
        // Act
        Response response = restHelper.performGetWithRetry("/users");
        
        // Assert
        AssertionHelper.assertStatusCode(response, 200);
        AssertionHelper.assertArrayNotEmpty(response);
        AssertionHelper.assertResponseTime(response, 5000);
        
        User[] users = response.as(User[].class);
        AssertionHelper.assertArrayMinSize(users, 1);
        
        logger.info("Total de usuários recuperados: {}", users.length);
    }
    
    @Test
    @Story("Create New User")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verifica se um novo usuário pode ser criado")
    public void testCreateUser() {
        // Arrange
        User newUser = new User("João Silva", "joao.silva", "joao@email.com");
        
        // Act
        Response response = restHelper.performPostWithRetry("/users", newUser);
        
        // Assert
        AssertionHelper.assertStatusCode(response, 201);
        AssertionHelper.assertFieldExists(response, "id");
        AssertionHelper.assertResponseTime(response, 5000);
        
        User createdUser = response.as(User.class);
        AssertionHelper.assertFieldEquals(createdUser.getName(), newUser.getName());
        AssertionHelper.assertFieldEquals(createdUser.getEmail(), newUser.getEmail());
        
        logger.info("Usuário criado com sucesso - ID: {}", createdUser.getId());
    }
    
    @Test
    @Story("User Not Found")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifica comportamento quando usuário não existe")
    public void testGetUserNotFound() {
        // Arrange
        int nonExistentUserId = 999999;
        
        // Act
        Response response = restHelper.performGet("/users/" + nonExistentUserId);
        
        // Assert
        AssertionHelper.assertStatusCode(response, 404);
        AssertionHelper.assertResponseTime(response, 5000);
        
        logger.info("Comportamento correto para usuário inexistente");
    }
    
    @Test
    @Story("User Schema Validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Valida o schema JSON do usuário")
    public void testUserSchemaValidation() {
        // Act
        Response response = restHelper.performGetWithRetry("/users/1");
        
        // Assert
        AssertionHelper.assertStatusCode(response, 200);
        response.then().assertThat()
                .body(matchesJsonSchemaInClasspath("schemas/user-schema.json"));
        
        logger.info("Schema do usuário validado com sucesso");
    }
    
    @Test
    @Story("Performance Test")
    @Severity(SeverityLevel.MINOR)
    @Description("Verifica performance da API de usuários")
    public void testUserServicePerformance() {
        // Act & Assert
        for (int i = 1; i <= 5; i++) {
            Response response = restHelper.performGetWithRetry("/users/" + i);
            AssertionHelper.assertStatusCode(response, 200);
            AssertionHelper.assertResponseTime(response, 3000);
        }
        
        logger.info("Teste de performance concluído com sucesso");
    }
}
