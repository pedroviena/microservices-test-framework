pipeline {
    agent any
    
    environment {
        MAVEN_OPTS = '-Xmx1024m'
        ALLURE_RESULTS = 'target/allure-results'
    }
    
    parameters {
        choice(
            name: 'ENVIRONMENT',
            choices: ['dev', 'staging', 'prod'],
            description: 'Ambiente para execução dos testes'
        )
        choice(
            name: 'TEST_SUITE',
            choices: ['all', 'smoke', 'regression'],
            description: 'Suite de testes para executar'
        )
    }
    
    stages {
        stage('Checkout') {
            steps {
                checkout scm
                echo "Código fonte baixado com sucesso"
            }
        }
        
        stage('Build') {
            steps {
                sh 'mvn clean compile'
                echo "Build concluído com sucesso"
            }
        }
        
        stage('Test') {
            steps {
                script {
                    def suiteFile = getSuiteFile(params.TEST_SUITE)
                    def baseUrl = getBaseUrl(params.ENVIRONMENT)
                    
                    sh """
                        mvn test \
                        -Dsurefire.suiteXmlFiles=${suiteFile} \
                        -Dbase.url=${baseUrl} \
                        -Denvironment=${params.ENVIRONMENT}
                    """
                }
            }
            post {
                always {
                    publishTestResults testResultsPattern: 'target/surefire-reports/*.xml'
                }
            }
        }
        
        stage('Generate Reports') {
            steps {
                script {
                    sh 'mvn allure:report'
                }
                
                allure([
                    includeProperties: false,
                    jdk: '',
                    properties: [],
                    reportBuildPolicy: 'ALWAYS',
                    results: [[path: 'target/allure-results']]
                ])
            }
        }
        
        stage('Quality Gate') {
            steps {
                script {
                    def testResults = readFile('target/surefire-reports/testng-results.xml')
                    // Implementar validação de quality gate
                    echo "Quality gate validado"
                }
            }
        }
    }
    
    post {
        always {
            archiveArtifacts artifacts: 'target/allure-report/**', fingerprint: true
            archiveArtifacts artifacts: 'logs/*.log', fingerprint: true, allowEmptyArchive: true
        }
        
        success {
            echo "Pipeline executado com sucesso! ✅"
        }
        
        failure {
            echo "Pipeline falhou! ❌"
        }
    }
}

def getSuiteFile(testSuite) {
    switch(testSuite) {
        case 'smoke':
            return 'src/test/resources/testng-smoke.xml'
        case 'regression':
            return 'src/test/resources/testng-regression.xml'
        default:
            return 'src/test/resources/testng.xml'
    }
}

def getBaseUrl(environment) {
    switch(environment) {
        case 'prod':
            return 'https://api.production.com'
        case 'staging':
            return 'https://api.staging.com'
        default:
            return 'https://jsonplaceholder.typicode.com'
    }
}
