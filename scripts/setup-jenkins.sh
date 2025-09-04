#!/bin/bash

# Script para configurar Jenkins automaticamente

set -e

JENKINS_URL=${JENKINS_URL:-http://localhost:8080}
JENKINS_USER=${JENKINS_USER}
JENKINS_TOKEN=${JENKINS_TOKEN}
JOB_NAME="microservices-test-framework"

if [ -z "$JENKINS_USER" ] || [ -z "$JENKINS_TOKEN" ]; then
    echo "❌ Erro: JENKINS_USER e JENKINS_TOKEN devem ser definidos"
    echo "Exemplo: export JENKINS_USER=admin && export JENKINS_TOKEN=your-token"
    exit 1
fi

echo "🔧 Configurando Jenkins Job: $JOB_NAME"
echo "🌐 Jenkins URL: $JENKINS_URL"

# Criar job XML
cat > jenkins-job.xml << 'EOF'
<?xml version='1.1' encoding='UTF-8'?>
<flow-definition plugin="workflow-job@2.40">
  <actions/>
  <description>Framework de Testes para Microsserviços - Automação completa com RestAssured e Allure</description>
  <keepDependencies>false</keepDependencies>
  <properties>
    <hudson.plugins.jira.JiraProjectProperty plugin="jira@3.7"/>
    <hudson.plugins.buildblocker.BuildBlockerProperty plugin="build-blocker-plugin@1.7.8">
      <useBuildBlocker>false</useBuildBlocker>
      <blockLevel>GLOBAL</blockLevel>
      <scanQueueFor>DISABLED</scanQueueFor>
      <blockingJobs></blockingJobs>
    </hudson.plugins.buildblocker.BuildBlockerProperty>
    <com.coravy.hudson.plugins.github.GithubProjectProperty plugin="github@1.34.3">
      <projectUrl>https://github.com/your-org/microservices-test-framework/</projectUrl>
      <displayName></displayName>
    </com.coravy.hudson.plugins.github.GithubProjectProperty>
    <hudson.model.ParametersDefinitionProperty>
      <parameterDefinitions>
        <hudson.model.ChoiceParameterDefinition>
          <name>ENVIRONMENT</name>
          <description>Ambiente para execução dos testes</description>
          <choices>
            <string>dev</string>
            <string>staging</string>
            <string>prod</string>
          </choices>
        </hudson.model.ChoiceParameterDefinition>
        <hudson.model.ChoiceParameterDefinition>
          <name>TEST_SUITE</name>
          <description>Suite de testes para executar</description>
          <choices>
            <string>smoke</string>
            <string>regression</string>
            <string>all</string>
          </choices>
        </hudson.model.ChoiceParameterDefinition>
      </parameterDefinitions>
    </hudson.model.ParametersDefinitionProperty>
    <org.jenkinsci.plugins.workflow.job.properties.PipelineTriggersJobProperty>
      <triggers>
        <hudson.triggers.SCMTrigger>
          <spec>H/5 * * * *</spec>
          <ignorePostCommitHooks>false</ignorePostCommitHooks>
        </hudson.triggers.SCMTrigger>
      </triggers>
    </org.jenkinsci.plugins.workflow.job.properties.PipelineTriggersJobProperty>
  </properties>
  <definition class="org.jenkinsci.plugins.workflow.cps.CpsScmFlowDefinition" plugin="workflow-cps@2.92">
    <scm class="hudson.plugins.git.GitSCM" plugin="git@4.8.3">
      <configVersion>2</configVersion>
      <userRemoteConfigs>
        <hudson.plugins.git.UserRemoteConfig>
          <url>https://github.com/your-org/microservices-test-framework.git</url>
        </hudson.plugins.git.UserRemoteConfig>
      </userRemoteConfigs>
      <branches>
        <hudson.plugins.git.BranchSpec>
          <name>*/main</name>
        </hudson.plugins.git.BranchSpec>
      </branches>
      <doGenerateSubmoduleConfigurations>false</doGenerateSubmoduleConfigurations>
      <submoduleCfg class="list"/>
      <extensions/>
    </scm>
    <scriptPath>Jenkinsfile</scriptPath>
    <lightweight>true</lightweight>
  </definition>
  <triggers/>
  <disabled>false</disabled>
</flow-definition>
EOF

# Criar job no Jenkins
echo "📝 Criando job no Jenkins..."
curl -X POST "$JENKINS_URL/createItem?name=$JOB_NAME" \
     --user "$JENKINS_USER:$JENKINS_TOKEN" \
     --header "Content-Type: application/xml" \
     --data-binary @jenkins-job.xml

if [ $? -eq 0 ]; then
    echo "✅ Job '$JOB_NAME' criado com sucesso!"
    echo "🌐 Acesse: $JENKINS_URL/job/$JOB_NAME"
else
    echo "❌ Erro ao criar job no Jenkins"
    exit 1
fi

# Limpar arquivo temporário
rm jenkins-job.xml

echo "🎉 Configuração do Jenkins concluída!"
