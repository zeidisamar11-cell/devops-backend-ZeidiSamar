pipeline {
    agent any

    tools {
        jdk 'JAVA_HOME'
        maven 'M2_HOME'
    }

    environment {
        IMAGE_NAME = 'backend-app'
        NETWORK    = 'devops-net'
    }

    stages {
        stage('Checkout') {
            steps {
                git branch: 'main',
                    url: 'https://github.com/zeidisamar11-cell/devops-backend-ZeidiSamar.git',
                    credentialsId: 'github-token'
            }
        }

        stage('Build & Test Maven') {
            steps {
                sh 'mvn clean package -DskipTests'
            }
        }

        stage('Tests Unitaires') {
            steps {
                sh "mvn test -Dtest='*ServiceImplTest'"
            }
        }
        stage('Tests Statiques - SonarQube') {
            steps {
                withSonarQubeEnv('sonarqube') {
                    sh 'mvn org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.projectKey=devops-backend'
                }
            }
        }
        stage('Docker Build') {
            steps {
                sh 'docker build -t ${IMAGE_NAME}:latest .'
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-credentials',
                                                  usernameVariable: 'DOCKER_USER',
                                                  passwordVariable: 'DOCKER_PASS')]) {
                    sh 'echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin'
                    sh 'docker tag ${IMAGE_NAME}:latest $DOCKER_USER/${IMAGE_NAME}:latest'
                    sh 'docker push $DOCKER_USER/${IMAGE_NAME}:latest'
                }
            }
        }

        stage('Deploy with Docker Compose') {
            steps {
                sh 'docker rm -f mysql backend-app || true'
                sh 'docker compose up -d'
            }
        }

        stage('Vérification') {
            steps {
                sh 'sleep 30'
                sh 'docker ps'
                sh 'docker logs backend-app'
                sh 'docker logs mysql'
            }
        }
    }
}
