pipeline {
    agent any

    environment {
        IMAGE_NAME = 'aniselloumi/hello-jenkins'
        VM_IP = '192.168.56.101'
        VM_USER = 'vboxuser'
    }

    stages {
        stage('Checkout') {
            steps {
                echo 'Code récupéré depuis GitHub'
            }
        }

        stage('Build Maven') {
            agent {
                docker {
                    image 'maven:3.9-eclipse-temurin-17'
                    args '-v $HOME/.m2:/root/.m2'
                }
            }
            steps {
                sh 'mvn clean package -DskipTests'
            }
        }

        stage('Tests') {
            agent {
                docker {
                    image 'maven:3.9-eclipse-temurin-17'
                    args '-v $HOME/.m2:/root/.m2'
                }
            }
            steps {
                sh 'mvn test'
            }
        }

        stage('Build image Docker') {
            steps {
                sh 'docker build -t $IMAGE_NAME:${BUILD_NUMBER} .'
                sh 'docker tag $IMAGE_NAME:${BUILD_NUMBER} $IMAGE_NAME:latest'
            }
        }

        stage('Push Docker Hub') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'dockerhub-creds',
                    usernameVariable: 'DOCKER_USER',
                    passwordVariable: 'DOCKER_PASS')]) {
                    sh '''
                        echo $DOCKER_PASS | docker login -u $DOCKER_USER --password-stdin
                        docker push $IMAGE_NAME:${BUILD_NUMBER}
                        docker push $IMAGE_NAME:latest
                    '''
                }
            }
        }

        stage('Deploy sur VM') {
            steps {
                sh """
                    ssh -o StrictHostKeyChecking=no ${VM_USER}@${VM_IP} '
                        docker pull ${IMAGE_NAME}:latest &&
                        docker stop hello-jenkins || true &&
                        docker rm hello-jenkins || true &&
                        docker run -d --name hello-jenkins -p 8080:8080 ${IMAGE_NAME}:latest
                    '
                """
            }
        }
    }

    post {
        success {
            echo "✅ Déploiement réussi — build #${env.BUILD_NUMBER}"
            echo "🌐 Application accessible sur http://${VM_IP}:8080"
        }
        failure {
            echo '❌ Le pipeline a échoué — voir la console'
        }
        always {
            sh 'docker logout'
        }
    }
}
