pipeline {
    agent any

    tools {
        jdk 'JAVA_HOME'
        maven 'M2_HOME'
    }

    triggers {
        pollSCM('H/5 * * * *')
    }

    options {
        disableConcurrentBuilds()
    }

    environment {
        IMAGE     = 'localhost:5000/yousseflaradh-4ssa7-gestionprojets-backend'
        IMAGE_TAG = "${BUILD_NUMBER}"
    }

    stages {
        stage('Build') {
            steps {
                dir('backend') { sh 'mvn clean compile' }
            }
        }
        stage('Tests') {
            steps {
                dir('backend') { sh 'mvn test' }
            }
            post {
                always { junit 'backend/target/surefire-reports/*.xml' }
            }
        }
        stage('SonarQube') {
            steps {
                dir('backend') {
                    withSonarQubeEnv('SonarQube') {
                        sh 'mvn org.sonarsource.scanner.maven:sonar-maven-plugin:5.1.0.4751:sonar -Dsonar.projectKey=devops-gestion-projets -Dsonar.projectName=devops-gestion-projets'
                    }
                }
            }
        }
        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }
        stage('Package') {
            steps {
                dir('backend') { sh 'mvn package -DskipTests' }
                archiveArtifacts artifacts: 'backend/target/*.jar'
            }
        }
        stage('Docker Build') {
            steps {
                sh 'docker build -t $IMAGE:$IMAGE_TAG -t $IMAGE:latest backend'
            }
        }
        stage('Docker Push') {
            steps {
                sh 'docker push $IMAGE:$IMAGE_TAG'
                sh 'docker push $IMAGE:latest'
            }
        }
        stage('Deploy') {
            steps {
                sh 'docker compose -p devops up -d --no-build'
            }
        }
        stage('Smoke Test') {
            steps {
                sh 'curl -sf --retry 20 --retry-delay 3 --retry-all-errors http://localhost:8089/entreprise/all'
            }
        }
    }
}