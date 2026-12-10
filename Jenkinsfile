// Pipeline CI/CD - Projet DevOps (ESPRIT 4SSA7)
// GIT -> Build -> Tests -> SonarQube -> Quality Gate -> Package -> Docker build -> Docker push -> Deploy -> Smoke test
pipeline {
    agent any

    tools {
        jdk   'JAVA_HOME'   // Administrer Jenkins > Tools > JDK
        maven 'M2_HOME'     // Administrer Jenkins > Tools > Maven
    }

    environment {
        REGISTRY      = 'localhost:5000'
        IMAGE_PREFIX  = 'yousseflaradh-4ssa7-gestionprojets'
        IMAGE_TAG     = "${env.BUILD_NUMBER}"
        SONAR_PROJECT = 'devops-gestion-projets'
    }

    options {
        timestamps()
        buildDiscarder(logRotator(numToKeepStr: '15'))
        disableConcurrentBuilds()
    }

    triggers {
        pollSCM('H/5 * * * *')   // GitHub cannot reach a local Jenkins, so Jenkins polls the repo
    }

    stages {
        stage('GIT') {
            steps {
                checkout scm
                sh 'git log -1 --pretty=format:"%h - %an - %s"'
            }
        }

        stage('Build') {
            steps {
                dir('backend') {
                    sh 'mvn -B clean compile'
                }
            }
        }

        stage('Tests') {
            steps {
                dir('backend') {
                    sh 'mvn -B test'
                }
            }
            post {
                always {
                    junit 'backend/target/surefire-reports/*.xml'
                    recordCoverage(tools: [[parser: 'JACOCO', pattern: 'backend/target/site/jacoco/jacoco.xml']], sourceDirectories: [[path: 'backend/src/main/java']])
                }
            }
        }

        stage('SonarQube') {
            steps {
                dir('backend') {
                    withSonarQubeEnv('SonarQube') {
                        sh "mvn -B sonar:sonar -Dsonar.projectKey=${SONAR_PROJECT}"
                    }
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Package') {
            steps {
                dir('backend') {
                    sh 'mvn -B package -DskipTests'
                }
                archiveArtifacts artifacts: 'backend/target/*.jar', fingerprint: true
            }
        }

        stage('Docker Build') {
            steps {
                sh '''
                  docker build -t ${REGISTRY}/${IMAGE_PREFIX}-backend:${IMAGE_TAG}  -t ${REGISTRY}/${IMAGE_PREFIX}-backend:latest  backend
                  docker build -t ${REGISTRY}/${IMAGE_PREFIX}-frontend:${IMAGE_TAG} -t ${REGISTRY}/${IMAGE_PREFIX}-frontend:latest frontend
                '''
            }
        }

        stage('Docker Push') {
            steps {
                sh '''
                  for img in backend frontend; do
                    docker push ${REGISTRY}/${IMAGE_PREFIX}-$img:${IMAGE_TAG}
                    docker push ${REGISTRY}/${IMAGE_PREFIX}-$img:latest
                  done
                  curl -s http://${REGISTRY}/v2/_catalog
                '''
            }
        }

        stage('Deploy (Docker Compose)') {
            steps {
                sh '''
                  docker compose -p gestion-projets up -d --no-build --remove-orphans
                  docker compose -p gestion-projets ps
                '''
            }
        }

        stage('Smoke test') {
            steps {
                sh '''
                  for i in $(seq 1 40); do
                    if curl -sf http://localhost:8089/actuator/health | grep -q UP; then echo "Backend UP"; break; fi
                    sleep 5
                  done
                  curl -sf http://localhost:8089/actuator/health
                  curl -sf -o /dev/null -w "Frontend HTTP %{http_code}\n" http://localhost:4200/
                  curl -sf http://localhost:4200/projet/all
                '''
            }
        }
    }

    post {
        success { echo 'Pipeline OK : application livree sur http://localhost:4200' }
        failure { echo 'Pipeline en echec : voir les logs du stage rouge' }
    }
}
