FROM openjdk:17-jdk-slim

# Instalar dependências necessárias
RUN apt-get update && apt-get install -y \
    curl \
    wget \
    unzip \
    && rm -rf /var/lib/apt/lists/*

# Instalar Maven
RUN wget https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.tar.gz \
    && tar -xzf apache-maven-3.9.6-bin.tar.gz -C /opt \
    && ln -s /opt/apache-maven-3.9.6 /opt/maven \
    && rm apache-maven-3.9.6-bin.tar.gz

# Instalar Allure
RUN wget https://github.com/allure-framework/allure2/releases/download/2.24.0/allure-2.24.0.tgz \
    && tar -xzf allure-2.24.0.tgz -C /opt \
    && ln -s /opt/allure-2.24.0 /opt/allure \
    && rm allure-2.24.0.tgz

# Configurar variáveis de ambiente
ENV MAVEN_HOME=/opt/maven
ENV ALLURE_HOME=/opt/allure
ENV PATH=$PATH:$MAVEN_HOME/bin:$ALLURE_HOME/bin

# Criar diretório de trabalho
WORKDIR /app

# Copiar arquivos do projeto
COPY pom.xml .
COPY src ./src

# Baixar dependências Maven
RUN mvn dependency:go-offline -B

# Comando padrão
CMD ["mvn", "clean", "test"]
