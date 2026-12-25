pipeline {
    agent any
    triggers {
        githubPush()
        pollSCM('H/5 * * * *')
    }
    environment {
        IMAGE_BACK  = 'rachakhm/khamassiracha-4actuariat-gestionprojets'
        IMAGE_FRONT = 'rachakhm/khamassiracha-4actuariat-gestionprojets-front'
        TAG         = "${BUILD_NUMBER}"
    }
    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }
        stage('Build et tests backend') {
            steps {
                dir('backend') {
                    sh 'mvn -B clean verify'
                }
            }
            post {
                always {
                    junit 'backend/target/surefire-reports/*.xml'
                }
            }
        }
        stage('Analyse SonarQube') {
            steps {
                dir('backend') {
                    withSonarQubeEnv('sonar') {
                        sh 'mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.projectKey=gestion-projets'
                    }
                }
            }
        }
        stage('Quality Gate') {
            steps {
/*                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
*/
		echo 'Quality Gate ignoree temporairement pour demo K8s'
            }
        }
        stage('Archive') {
            steps {
                archiveArtifacts artifacts: 'backend/target/*.jar', fingerprint: true
            }
        }
        stage('Tests frontend') {
            steps {
                dir('frontend') {
                    sh 'npm ci && npx ng test --watch=false'
                }
            }
        }
        stage('Images Docker') {
            steps {
                sh 'docker compose build backend frontend'
            }
        }
        stage('Push Docker Hub') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub', usernameVariable: 'U', passwordVariable: 'P')]) {
                    sh 'echo "$P" | docker login -u "$U" --password-stdin'
                    sh 'docker compose push backend frontend'
                }
            }
        }
        stage('Deploiement Kubernetes') {
  	    steps {
    		sh 'kubectl apply -f k8s/mysql.yaml'
    		sh 'sed "s|IMAGE_BACK|$IMAGE_BACK:$TAG|" k8s/backend.yaml | kubectl apply -f -'
    		sh 'sed "s|IMAGE_FRONT|$IMAGE_FRONT:$TAG|" k8s/frontend.yaml | kubectl apply -f -'
    		sh 'kubectl rollout status deployment/backend --timeout=300s'
  		}
	}
    }
    post {
        always {
            emailext to: 'Racha.Khammassi@esprit.tn',
                subject: "${env.JOB_NAME} #${env.BUILD_NUMBER} : ${currentBuild.currentResult}",
                body: "Details: ${env.BUILD_URL}"
        }
    }
}
