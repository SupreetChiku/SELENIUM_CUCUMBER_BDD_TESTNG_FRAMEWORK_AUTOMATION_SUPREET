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
        string(name: 'TAG', defaultValue: '@regression', description: 'Cucumber tag to execute')
    }

    environment {
        MAVEN_HOME = tool 'Maven'
        JAVA_HOME = tool 'JDK11'
    }

    options {
        timestamps()
        timeout(time: 1, unit: 'HOURS')
        buildDiscarder(logRotator(numToKeepStr: '10'))
        disableConcurrentBuilds()
    }

    triggers {
        // Poll SCM every 15 minutes
        pollSCM('H/15 * * * *')
    }

    stages {
        stage('Checkout') {
            steps {
                script {
                    // Clean workspace before checkout
                    cleanWs()
                    // Checkout from Git
                    checkout([$class: 'GitSCM',
                        branches: [[name: '*/main']],
                        userRemoteConfigs: [[
                            url: 'https://github.com/SupreetChiku/SELENIUM_CUCUMBER_BDD_TESTNG_FRAMEWORK_AUTOMATION_SUPREET.git'
                        ]]
                    ])
                }
            }
        }
        
        stage('Clean & Validate') {
            steps {
                bat 'mvn clean'
                bat 'mvn validate'
            }
        }
        
        stage('Compile') {
            steps {
                bat 'mvn compile'
            }
        }
        
        stage('Test Execution') {
            steps {
                script {
                    try {
                        bat """
                            mvn test ^
                            -Dbrowser=%BROWSER% ^
                            -Denv=%ENV% ^
                            -Dthread.count=%THREAD_COUNT% ^
                            -Dcucumber.filter.tags="%TAG%" ^
                            -Dsurefire.rerunFailingTestsCount=1
                        """
                    } catch (Exception e) {
                        currentBuild.result = 'FAILURE'
                        error "Test execution failed: ${e.message}"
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
                    
                    // Publish Extent Report
                    publishHTML([
                        allowMissing: false,
                        alwaysLinkToLastBuild: true,
                        keepAll: true,
                        reportDir: 'test-output',
                        reportFiles: 'ExtentReport.html',
                        reportName: 'Extent Report',
                        reportTitles: ''
                    ])

                    // Archive test results
                    junit '**/target/surefire-reports/*.xml'
                }
            }
        }
    }
    
    post {
        always {
            script {
                // Send email notification
                emailext (
                    subject: "Pipeline Status: ${currentBuild.fullDisplayName}",
                    body: """
                        Pipeline Status: ${currentBuild.result}
                        Build URL: ${env.BUILD_URL}
                        
                        Steps completed:
                        - Code checkout
                        - Test execution
                        - Report generation
                        
                        Please check the build for more details.
                    """,
                    to: 'samalsupreet@gmail.com',
                    attachLog: true,
                    compressLog: true
                )
            }
        }
        success {
            echo 'Test execution completed successfully!'
            archiveArtifacts artifacts: '''
                target/cucumber-reports/**/*,
                test-output/**/*,
                target/surefire-reports/**/*
            ''', allowEmptyArchive: true
        }
        failure {
            echo 'Test execution failed!'
            archiveArtifacts artifacts: '''
                target/cucumber-reports/**/*,
                test-output/**/*,
                target/surefire-reports/**/*,
                target/logs/**/*
            ''', allowEmptyArchive: true
        }
        cleanup {
            cleanWs(cleanWhenNotBuilt: false,
                   deleteDirs: true,
                   disableDeferredWipeout: true,
                   notFailBuild: true)
        }
    }
}