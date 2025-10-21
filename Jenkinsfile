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
        // Set job-specific environment variables
        JOB_NAME = 'Automation-Framework'
        WORKSPACE = "${JENKINS_HOME}/workspace/${JOB_NAME}"
        REPORTS_DIR = "${WORKSPACE}/test-output"
        CUCUMBER_REPORTS_DIR = "${WORKSPACE}/target/cucumber-reports"
    }

    options {
        timestamps()
        timeout(time: 1, unit: 'HOURS')
        buildDiscarder(logRotator(numToKeepStr: '10'))
        disableConcurrentBuilds()
        // Add job-specific options
        skipDefaultCheckout(false)
        quietPeriod(5)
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
                    // Checkout from Git with specific branch
                    checkout([
                        $class: 'GitSCM',
                        branches: [[name: '*/main']],
                        userRemoteConfigs: [[
                            url: 'https://github.com/SupreetChiku/SELENIUM_CUCUMBER_BDD_TESTNG_FRAMEWORK_AUTOMATION_SUPREET.git',
                            credentialsId: '' // Add if you have credentials configured
                        ]],
                        extensions: [
                            [$class: 'CleanBeforeCheckout'],
                            [$class: 'CleanCheckout']
                        ]
                    ])
                }
            }
        }
        
        stage('Clean & Validate') {
            steps {
                script {
                    // Ensure Maven wrapper is executable
                    bat 'mvn --version'
                    bat 'mvn clean -U'
                    bat 'mvn validate'
                }
            }
        }
        
        stage('Compile') {
            steps {
                script {
                    bat 'mvn compile -DskipTests'
                }
            }
        }
        
        stage('Test Execution') {
            steps {
                script {
                    try {
                        bat """
                            mvn test ^
                            -Dbrowser="%BROWSER%" ^
                            -Denv="%ENV%" ^
                            -Dthread.count="%THREAD_COUNT%" ^
                            -Dcucumber.filter.tags="%TAG%" ^
                            -Dsurefire.rerunFailingTestsCount=1 ^
                            -Dtest.output.dir="%REPORTS_DIR%" ^
                            -Dcucumber.reports.dir="%CUCUMBER_REPORTS_DIR%"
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
                        reportTitles: '',
                        allowMissing: true
                    ])

                    // Archive test results with specific path
                    junit testResults: '**/target/surefire-reports/*.xml',
                          allowEmptyResults: true,
                          keepLongStdio: true
                }
            }
        }
    }
    
    post {
        always {
            script {
                // Send email notification with job-specific details
                emailext (
                    subject: "[${JOB_NAME}] Build #${BUILD_NUMBER} - ${currentBuild.result}",
                    body: """
                        Job: ${JOB_NAME}
                        Build: #${BUILD_NUMBER}
                        Status: ${currentBuild.result}
                        
                        Build URL: ${BUILD_URL}
                        
                        Steps completed:
                        - Code checkout
                        - Test execution (Browser: ${params.BROWSER}, Environment: ${params.ENV})
                        - Report generation
                        
                        Reports:
                        - Extent Report: ${BUILD_URL}Extent_20Report/
                        - Allure Report: ${BUILD_URL}allure/
                        - Test Results: ${BUILD_URL}testReport/
                        
                        Please check the build for more details.
                    """,
                    to: 'samalsupreet@gmail.com',
                    attachLog: true,
                    compressLog: true,
                    recipientProviders: [[$class: 'DevelopersRecipientProvider']]
                )
            }
        }
        success {
            script {
                echo "${JOB_NAME} #${BUILD_NUMBER} executed successfully!"
                archiveArtifacts artifacts: '''
                    target/cucumber-reports/**/*,
                    test-output/**/*,
                    target/surefire-reports/**/*
                ''', allowEmptyArchive: true,
                fingerprint: true
            }
        }
        failure {
            script {
                echo "${JOB_NAME} #${BUILD_NUMBER} failed!"
                archiveArtifacts artifacts: '''
                    target/cucumber-reports/**/*,
                    test-output/**/*,
                    target/surefire-reports/**/*,
                    target/logs/**/*
                ''', allowEmptyArchive: true,
                fingerprint: true
            }
        }
        cleanup {
            cleanWs(
                cleanWhenNotBuilt: false,
                deleteDirs: true,
                disableDeferredWipeout: true,
                notFailBuild: true,
                patterns: [[pattern: 'target/logs/**', type: 'INCLUDE']]
            )
        }
    }
}