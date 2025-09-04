# 🧪 Framework de Testes para Microsserviços

Framework completo de automação de testes para microsserviços em Java, utilizando RestAssured, TestNG e Allure Reports.

## 🚀 Características

- **RestAssured** para testes de API REST
- **TestNG** como framework de testes
- **Allure Reports** para relatórios visuais
- **Retry Logic** para testes mais confiáveis
- **Configuração Externa** via properties
- **Logging Estruturado** com Logback
- **Validação de Schema JSON**
- **Pipeline Jenkins** integrado
- **Execução Paralela** de testes

## 📋 Pré-requisitos

- Java 17+
- Maven 3.8+
- Allure CLI (para relatórios locais)

## 🛠️ Instalação

1. **Clone o repositório**:
\`\`\`bash
git clone https://github.com/seu-usuario/microservices-test-framework.git
cd microservices-test-framework
\`\`\`

2. **Instale as dependências**:
\`\`\`bash
mvn clean install
\`\`\`

3. **Configure as propriedades** em `src/test/resources/config.properties`

## 🧪 Executando os Testes

### Execução Básica
\`\`\`bash
# Executar todos os testes
mvn clean test

# Executar suite específica
mvn test -Dsurefire.suiteXmlFiles=src/test/resources/testng-smoke.xml

# Executar com ambiente específico
mvn test -Dbase.url=https://api.staging.com -Denvironment=staging
\`\`\`

### Suites Disponíveis
- **testng.xml** - Suite completa
- **testng-smoke.xml** - Testes de smoke
- **testng-regression.xml** - Testes de regressão

## 📊 Relatórios Allure

### Gerar Relatórios
\`\`\`bash
# Executar testes e gerar relatório
mvn clean test allure:report

# Servir relatório localmente
mvn allure:serve
\`\`\`

### Visualizar Relatórios
- **Allure Report**: `target/allure-report/index.html`
- **Surefire Reports**: `target/surefire-reports/`

## 🏗️ Estrutura do Projeto

\`\`\`
src/
├── main/java/com/portfolio/
│   ├── base/           # Classes base
│   ├── config/         # Configurações
│   ├── models/         # POJOs
│   └── utils/          # Utilitários
├── test/java/com/portfolio/
│   └── tests/          # Classes de teste
└── test/resources/
    ├── schemas/        # Schemas JSON
    ├── testdata/       # Dados de teste
    └── *.xml           # Configurações TestNG
\`\`\`

## 📝 Exemplo de Uso

\`\`\`java
@Test
public void testGetUser() {
    Response response = restHelper.performGetWithRetry("/users/1");
    
    AssertionHelper.assertStatusCode(response, 200);
    AssertionHelper.assertFieldExists(response, "name");
    AssertionHelper.assertResponseTime(response, 3000);
}
\`\`\`

## 🔧 Configuração

### Properties Principais
```properties
base.url=https://jsonplaceholder.typicode.com
timeout.default=30000
retry.max.attempts=3
environment=dev
