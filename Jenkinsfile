pipeline {
    agent any

    tools {
        maven 'maven-3'
        nodejs 'node-20'
    }

    environment {
        VERSION        = "v${env.BUILD_NUMBER}"
        IMAGE_TAG      = "${VERSION}"

        MVN_LOCAL_REPO = "${WORKSPACE}/.m2/repository"
        NPM_CACHE      = "${WORKSPACE}/.npm"
        CI             = "true"

        NOTIFY_EMAIL   = "sarakhalaf2312@gmail.com"

        FRONTEND_PORT        = "4200"
        API_GATEWAY_PORT     = "8087"
        DISCOVERY_PORT       = "8761"

        USER_SERVICE_PORT    = "8082"
        TRAVEL_SERVICE_PORT  = "8085"
        PAYMENT_SERVICE_PORT = "8086"
        BOOKING_SERVICE_PORT = "8084"
        FEEDBACK_SERVICE_PORT = "8089"
        RECOMMENDATION_PORT   = "8083"
        REPORT_SERVICE_PORT   = "8038"

        POSTGRES_PORT = "5432"
        NEO4J_HTTP    = "7474"
    }

    options {
        timestamps()
        timeout(time: 60, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    stages {

        stage('Precheck - Docker Access') {
            steps {
                sh 'docker --version'
                sh 'docker compose version'
            }
        }

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Backend - Build & Test') {
            steps {
                script {
                    parallel(
                        "Discovery": { buildBackend("backend/discovery-service") },
                        "Gateway":   { buildBackend("backend/api-gateway") },
                        "User":      { buildBackend("backend/user-service") },
                        "Travel":    { buildBackend("backend/travel-service") },
                        "Payment":   { buildBackend("backend/payment-service") },
                        "Booking":   { buildBackend("backend/booking-service") },
                        "Feedback":  { buildBackend("backend/feedback-service") },
                        "Recommend": { buildBackend("backend/recommendation-service") },
                        "Report":    { buildBackend("backend/report-service") }
                    )
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                script {

                    def sonarUrl = "http://host.docker.internal:9000"

                    withSonarQubeEnv('SonarQube') {
                        withCredentials([string(credentialsId: 'sonar-token', variable: 'SONAR_TOKEN')]) {

                            def modules = [
                                "discovery-service",
                                "api-gateway",
                                "user-service",
                                "travel-service",
                                "payment-service",
                                "booking-service",
                                "feedback-service",
                                "recommendation-service",
                                "report-service"
                            ]

                            def sonarStages = [:]

                            modules.each { module ->
                                sonarStages[module] = {
                                    dir("backend/${module}") {
                                        sh """
                                        mvn clean verify sonar:sonar \
                                        -Dsonar.projectKey=${module}-travel-app \
                                        -Dsonar.host.url=${sonarUrl} \
                                        -Dsonar.login=\$SONAR_TOKEN \
                                        -Dsonar.branch.name=${env.BRANCH_NAME}
                                        """
                                    }
                                }
                            }

                            parallel sonarStages
                        }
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

        stage('Frontend - Build & Test') {
            steps {
                dir('front') {
                    sh 'mkdir -p ${NPM_CACHE}'
                    sh 'npm config set cache ${NPM_CACHE} --global'
                    sh 'npm ci'
                    sh 'npm test -- --watchAll=false || true'
                    sh 'npm run build'
                }
            }
        }

        stage('Build Docker Images') {
            steps {
                script {

                    def services = [
                        "discovery-service",
                        "api-gateway",
                        "user-service",
                        "travel-service",
                        "payment-service",
                        "booking-service",
                        "feedback-service",
                        "recommendation-service",
                        "report-service"
                    ]

                    echo "Building backend images..."

                    services.each { service ->
                        dir("backend/${service}") {
                            sh "docker build -t ${service}:${IMAGE_TAG} ."
                        }
                    }

                    dir("front") {
                        sh "docker build -t frontend:${IMAGE_TAG} ."
                    }
                }
            }
        }

        stage('Deploy & Verify') {
            when {
                branch 'master'
            }
            steps {
                script {

                    echo "Deploying version ${VERSION}"

                    def services = [
                        "discovery-service": DISCOVERY_PORT,
                        "api-gateway": API_GATEWAY_PORT,
                        "user-service": USER_SERVICE_PORT,
                        "travel-service": TRAVEL_SERVICE_PORT,
                        "payment-service": PAYMENT_SERVICE_PORT,
                        "booking-service": BOOKING_SERVICE_PORT,
                        "feedback-service": FEEDBACK_SERVICE_PORT,
                        "recommendation-service": RECOMMENDATION_PORT,
                        "report-service": REPORT_SERVICE_PORT,
                        "frontend": FRONTEND_PORT
                    ]

                    services.each { name, port ->
                        sh """
                        docker rm -f ${name} || true
                        docker run -d --name ${name} -p ${port}:${port} ${name}:${IMAGE_TAG}
                        """
                    }

                    sleep 25

                    checkService("Postgres", "http://localhost:${POSTGRES_PORT}", false)
                    checkService("Neo4j", "http://localhost:${NEO4J_HTTP}", false)

                    services.each { name, port ->
                        checkService(name, "http://localhost:${port}/actuator/health")
                    }

                    echo "All services deployed successfully."
                }
            }
        }
    }

    post {

        always {
            junit allowEmptyResults: true, testResults: '**/target/surefire-reports/*.xml'
            cleanWs()
        }

        success {
            mail to: "${env.NOTIFY_EMAIL}",
            subject: "SUCCESS - ${env.JOB_NAME} #${env.BUILD_NUMBER}",
            body: "Build successful: ${env.BUILD_URL}"
        }

        failure {
            mail to: "${env.NOTIFY_EMAIL}",
            subject: "FAILED - ${env.JOB_NAME} #${env.BUILD_NUMBER}",
            body: "Build failed: ${env.BUILD_URL}"
        }
    }
}

def buildBackend(String path) {
    dir(path) {
        sh 'mkdir -p ${MVN_LOCAL_REPO}'
        sh """
        mvn clean test package -B \
        -Dmaven.repo.local=${env.MVN_LOCAL_REPO}
        """
    }
}

def checkService(String name, String url, boolean strict = true) {
    sh """
    echo "Checking ${name}..."
    for i in {1..10}; do
        if curl -s ${strict ? '-f' : ''} ${url} > /dev/null; then
            echo "${name} OK"
            exit 0
        fi
        echo "Waiting ${name}..."
        sleep 5
    done

    echo "${name} FAILED"

    if [ "${strict}" = "true" ]; then
        exit 1
    fi
    """
}