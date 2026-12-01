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

        stage('Deploy MySQL') {
            steps {
                sh 'docker network create ${NETWORK} || true'
                sh 'docker rm -f mysql || true'
                sh '''
                    docker run -d --name mysql --network ${NETWORK} \
                      -e MYSQL_ROOT_PASSWORD=root \
                      -e MYSQL_DATABASE=test_db \
                      -p 3306:3306 mysql:8
                '''
                sh '''
                    for i in $(seq 1 30); do
                      docker exec mysql mysqladmin ping -uroot -proot --silent && break
                      echo "Attente de MySQL..."; sleep 3
                    done
                '''
            }
        }

        stage('Deploy backend-app') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-credentials',
                                                  usernameVariable: 'DOCKER_USER',
                                                  passwordVariable: 'DOCKER_PASS')]) {
                    sh 'docker rm -f backend-app || true'
                    sh 'docker pull $DOCKER_USER/${IMAGE_NAME}:latest'
                    sh '''
                        docker run -d --name backend-app --network ${NETWORK} \
                          -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/test_db?createDatabaseIfNotExist=true" \
                          -e SPRING_DATASOURCE_USERNAME=root \
                          -e SPRING_DATASOURCE_PASSWORD=root \
                          -p 8081:8080 $DOCKER_USER/${IMAGE_NAME}:latest
                    '''
                }
            }
        }

        stage('Vérification') {
            steps {
                sh 'sleep 30'
                sh 'docker ps'
                sh 'docker logs backend-app'
            }
        }
    }
}
