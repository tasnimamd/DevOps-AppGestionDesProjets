pipeline {
    agent any

    triggers {
        cron('H/12 * * * *')
    }

    stages {
        stage('Checkout GitHub') {
            steps {
                checkout scm
            }
        }

        stage('Build Backend') {
            steps {
                sh '''
                    cd "$WORKSPACE/backend/backend"
                    mvn clean package -DskipTests
                '''
            }
        }

        stage('Build Frontend') {
            steps {
                sh '''
                    cd "$WORKSPACE/frontend"
                    npm ci
                    npm run build
                '''
            }
        }

        stage('SonarQube Backend') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    sh '''
                        cd "$WORKSPACE/backend/backend"
                        mvn sonar:sonar \
                          -Dsonar.projectKey=DevOps-AppGestionDesProjets-backend \
                          -Dsonar.projectName=DevOps-AppGestionDesProjets-backend
                    '''
                }
            }
        }

        stage('SonarQube Frontend') {
            steps {
                script {
                    def scannerHome = tool 'SonarScanner'
                    withSonarQubeEnv('SonarQube') {
                        sh """
                            cd "$WORKSPACE/frontend"
                            "${scannerHome}/bin/sonar-scanner" \
                              -Dsonar.projectKey=DevOps-AppGestionDesProjets-frontend \
                              -Dsonar.projectName=DevOps-AppGestionDesProjets-frontend \
                              -Dsonar.sources=src \
                              -Dsonar.sourceEncoding=UTF-8
                        """
                    }
                }
            }
        }
    }

    post {
        success {
            echo 'Pipeline terminée : build et analyses SonarQube réussis.'
        }
        failure {
            echo 'Pipeline échouée. Vérifier Console Output.'
        }
        always {
            echo 'Fin du pipeline.'
        }
    }
}
