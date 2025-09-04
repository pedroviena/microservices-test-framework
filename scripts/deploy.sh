#!/bin/bash

# Script de deploy para diferentes ambientes

set -e

ENVIRONMENT=${1:-dev}
VERSION=${2:-latest}

echo "🚀 Iniciando deploy para ambiente: $ENVIRONMENT"
echo "📦 Versão: $VERSION"

case $ENVIRONMENT in
    "dev")
        BASE_URL="https://api-dev.company.com"
        SLACK_CHANNEL="#qa-dev"
        ;;
    "staging")
        BASE_URL="https://api-staging.company.com"
        SLACK_CHANNEL="#qa-staging"
        ;;
    "prod")
        BASE_URL="https://api.company.com"
        SLACK_CHANNEL="#qa-prod"
        ;;
    *)
        echo "❌ Ambiente inválido: $ENVIRONMENT"
        echo "Ambientes válidos: dev, staging, prod"
        exit 1
        ;;
esac

# Executar testes de smoke antes do deploy
echo "🧪 Executando testes de smoke..."
mvn clean test \
    -Dsurefire.suiteXmlFiles=src/test/resources/testng-smoke.xml \
    -Dbase.url=$BASE_URL \
    -Denvironment=$ENVIRONMENT

if [ $? -ne 0 ]; then
    echo "❌ Testes de smoke falharam! Deploy cancelado."
    exit 1
fi

# Gerar relatórios
echo "📊 Gerando relatórios..."
mvn allure:report

# Notificar sucesso
echo "✅ Deploy concluído com sucesso para $ENVIRONMENT!"
echo "📊 Relatórios disponíveis em: target/allure-report/index.html"

# Enviar notificação (se configurado)
if [ ! -z "$SLACK_WEBHOOK" ]; then
    curl -X POST -H 'Content-type: application/json' \
        --data "{\"channel\":\"$SLACK_CHANNEL\",\"text\":\"✅ Deploy concluído com sucesso para $ENVIRONMENT - Versão: $VERSION\"}" \
        $SLACK_WEBHOOK
fi
