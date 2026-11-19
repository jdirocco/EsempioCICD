pipeline {
    agent any
    stages {
        stage('Build e test') {
            steps {
                sh './mvnw -B verify'
            }
        }
    }
}
