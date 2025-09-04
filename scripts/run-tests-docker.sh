#!/bin/bash

# Script para executar testes usando Docker

set -e

# Configurações padrão
ENVIRONMENT=${1:-dev}
TEST_SUITE=${2:-smoke}
BASE_URL=${3:-https://jsonplaceholder.typicode.com}

echo "🚀 Iniciando execução de testes com Docker..."
echo "📋 Ambiente: $ENVIRONMENT"
echo "🧪 Suite: $TEST_SUITE"
echo "🌐 URL Base: $BASE_URL"

# Limpar containers anteriores
echo "🧹 Limpando containers anteriores..."
docker-compose down --remove-orphans

# Construir e executar testes
echo "🔨 Construindo imagem Docker..."
docker-compose build

echo "▶️ Executando testes..."
ENVIRONMENT=$ENVIRONMENT TEST_SUITE=$TEST_SUITE BASE_URL=$BASE_URL docker-compose up --abort-on-container-exit

# Verificar se os testes passaram
if [ $? -eq 0 ]; then
    echo "✅ Testes executados com sucesso!"
    
    # Iniciar servidor Allure
    echo "📊 Iniciando servidor Allure..."
    docker-compose up -d allure-server
    
    echo "🌐 Relatório Allure disponível em: http://localhost:5050"
    echo "📁 Relatórios salvos em: ./target/allure-report"
else
    echo "❌ Testes falharam!"
    exit 1
fi
