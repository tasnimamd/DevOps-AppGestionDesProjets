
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
                echo 'Backend build completed. SonarQube configuration will be added.'
            }
        }

        stage('SonarQube Frontend') {
            steps {
                echo 'Frontend build completed. SonarQube configuration will be added.'
            }
        }
    }

    post {
        success {
            echo 'Pipeline terminé avec succès.'
        }

        failure {
            echo 'Le pipeline a échoué. Vérifier Console Output.'
        }

        always {
            echo 'Fin du pipeline.'
        }
    }
}

