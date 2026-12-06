pipeline {

    agent any

    environment {
        JAVA_HOME = '/usr/lib/jvm/java-17-openjdk-amd64'
        PATH = "${JAVA_HOME}/bin:${env.PATH}"
    }

    options {
        timestamps()
    }

    triggers {
        githubPush()
    }

    stages {

        stage('Checkout') {
            steps {
                echo 'Recuperation du projet depuis GitHub'
                checkout scm
            }
        }

        stage('Verify Environment') {
            steps {
                sh '''
                    java -version
                    javac -version
                    mvn --version
                    node --version
                    npm --version
                    docker --version
                    docker compose version
                '''
            }
        }

        stage('Backend - Build & Tests') {
            steps {
                dir('backend') {
                    sh '''
                        chmod +x mvnw
                        ./mvnw clean verify
                    '''
                }
            }
        }

        stage('Frontend - Install & Build') {
            steps {
                dir('frontend') {
                    sh '''
                        npm ci
                        npm run build
                    '''
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                script {
                    def scannerHome = tool 'SonarScanner'

                    withSonarQubeEnv('SonarQube') {
                        sh """
                            ${scannerHome}/bin/sonar-scanner \\
                                -Dsonar.projectKey=DevOps-AppGestionDesProjets \\
                                -Dsonar.projectName=DevOps-AppGestionDesProjets \\
                                -Dsonar.sources=backend/src/main/java,frontend/src \\
                                -Dsonar.tests=backend/src/test/java \\
                                -Dsonar.java.binaries=backend/target/classes \\
                                -Dsonar.java.test.binaries=backend/target/test-classes \\
                                -Dsonar.junit.reportPaths=backend/target/surefire-reports \\
                                -Dsonar.coverage.jacoco.xmlReportPaths=backend/target/site/jacoco/jacoco.xml \\
                                -Dsonar.sourceEncoding=UTF-8 \\
                                -Dsonar.exclusions=**/node_modules/**,**/target/**,**/dist/**
                        """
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

        stage('Archive Artifacts') {
            steps {
                archiveArtifacts(
                    artifacts: 'backend/target/*.jar, frontend/dist/**',
                    fingerprint: true
                )
            }
        }

        stage('Docker - Build Images') {
            steps {
                sh '''
                    set -eu

                    docker build \\
                        -t tasnimamdouni/appgestion-backend:${BUILD_NUMBER} \\
                        -t tasnimamdouni/appgestion-backend:latest \\
                        ./backend

                    docker build \\
                        -t tasnimamdouni/appgestion-frontend:${BUILD_NUMBER} \\
                        -t tasnimamdouni/appgestion-frontend:latest \\
                        ./frontend
                '''
            }
        }

        stage('Docker Hub - Push Images') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKERHUB_USER',
                        passwordVariable: 'DOCKERHUB_TOKEN'
                    )
                ]) {
                    sh '''
                        set +x
                        set -e

                        echo "$DOCKERHUB_TOKEN" | docker login \\
                            --username "$DOCKERHUB_USER" \\
                            --password-stdin

                        docker push tasnimamdouni/appgestion-backend:${BUILD_NUMBER}
                        docker push tasnimamdouni/appgestion-backend:latest

                        docker push tasnimamdouni/appgestion-frontend:${BUILD_NUMBER}
                        docker push tasnimamdouni/appgestion-frontend:latest

                        docker logout
                    '''
                }
            }
        }

        stage('Deploy - Kubernetes') {
            steps {
                sh '''
                    set -e

                    export KUBECONFIG=/var/lib/jenkins/.kube/config

                    echo "===== Deploy MySQL ====="
                    kubectl apply -f kubernetes/mysql.yaml

                    echo "===== Deploy Backend ====="
                    kubectl apply -f kubernetes/backend.yaml

                    kubectl set image deployment/backend \
                        backend=tasnimamdouni/appgestion-backend:${BUILD_NUMBER}

                    echo "===== Deploy Frontend ====="
                    kubectl apply -f kubernetes/frontend.yaml

                    kubectl set image deployment/frontend \
                        frontend=tasnimamdouni/appgestion-frontend:${BUILD_NUMBER}

                    echo "===== Waiting for deployments ====="
                    kubectl rollout status deployment/mysql --timeout=180s
                    kubectl rollout status deployment/backend --timeout=180s
                    kubectl rollout status deployment/frontend --timeout=180s

                    echo "===== Kubernetes Status ====="
                    kubectl get pods -o wide
                    kubectl get services
                '''
            }
        }


    }

    post {

        success {
            echo 'CI/CD termine avec succes !'
            echo 'Tests Backend et Frontend valides.'
            echo 'Quality Gate SonarQube valide.'
            echo 'Images publiees sur Docker Hub.'
        }

        failure {
            echo 'Echec du pipeline. Consulter les logs Jenkins.'
        }

        always {
            echo 'Execution du pipeline terminee.'
        }

    }

}
