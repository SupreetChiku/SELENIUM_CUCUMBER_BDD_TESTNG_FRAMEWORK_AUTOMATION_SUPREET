pipeline {
    agent any
    
    tools {
        maven 'Maven'
        jdk 'JDK11'
    }
    
    parameters {
        choice(name: 'BROWSER', choices: ['chrome', 'firefox', 'edge'], description: 'Select the browser for test execution')
        choice(name: 'ENV', choices: ['qa', 'staging', 'prod'], description: 'Select the environment')
        string(name: 'THREAD_COUNT', defaultValue: '3', description: 'Number of parallel threads for test execution')
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }
        
        stage('Clean') {
            steps {
                sh 'mvn clean'
            }
        }
        
        stage('Test Execution') {
            steps {
                script {
                    try {
                        sh """
                            mvn test \
                            -Dbrowser=${params.BROWSER} \
                            -Denv=${params.ENV} \
                            -Dthread.count=${params.THREAD_COUNT} \
                            -Dcucumber.filter.tags="@regression" \
                            -Dsurefire.rerunFailingTestsCount=1
                        """
                    } catch (Exception e) {
                        currentBuild.result = 'FAILURE'
                        throw e
                    }
                }
            }
        }
        
        stage('Generate Reports') {
            steps {
                script {
                    // Generate Allure Report
                    allure([
                        includeProperties: false,
                        jdk: '',
                        properties: [],
                        reportBuildPolicy: 'ALWAYS',
                        results: [[path: 'target/allure-results']]
                    ])
                    
                    // Archive the Extent Report
                    archiveArtifacts artifacts: 'test-output/ExtentReport.html', allowEmptyArchive: true
                }
            }
        }
    }
    
    post {
        always {
            // Clean up workspace
            cleanWs()
        }
        success {
            echo 'Test execution completed successfully!'
        }
        failure {
            echo 'Test execution failed!'
        }
    }
}