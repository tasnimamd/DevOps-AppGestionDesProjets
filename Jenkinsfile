pipeline {
    agent any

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

        stage('SonarQube Analysis') {
            steps {
                echo 'SonarQube sera configuré dans cette étape.'
            }
        }

    }
}
