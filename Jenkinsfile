pipeline{
    agent any

    stages{
        stage('Prepare'){
            steps{
                sh '''
                    docker network inspect shared-net >/dev/null 2>&1 || docker network create shared-net
                '''  
            }
        }

        stage('Gateway'){
            steps{
                withCredentials([
                    file(credentialsId: 'gateway.env', variable: 'ENV_FILE')
                ]) {
                dir('backend') {
                        sh '''
                            echo "[Gateway] start build"

                            docker compose -f docker-compose.base.yml -f docker-compose.gateway.yml --env-file $ENV_FILE up -d --build
                        '''
                    }
                }
            }
        }

        stage('Identity-admin'){
            steps{
                withCredentials([
                    file(credentialsId: 'PROD_PRIVATE_KEY', variable: 'PROD_PRIVATE_KEY'),
                    file(credentialsId: 'PROD_PUBLIC_KEY',  variable: 'PROD_PUBLIC_KEY'),
                    file(credentialsId: 'identity-admin.env',         variable: 'ENV_FILE')
                ]) {
                dir('backend') {
                        sh '''
                            HOST_KEY_DIR=/opt/keys
                            mkdir -p $HOST_KEY_DIR
                            chmod 700 $HOST_KEY_DIR

                            cp "$PROD_PRIVATE_KEY" "$HOST_KEY_DIR/private_key.pem"
                            cp "$PROD_PUBLIC_KEY"  "$HOST_KEY_DIR/public_key.pem"

                            chmod 600 "$HOST_KEY_DIR/private_key.pem" "$HOST_KEY_DIR/public_key.pem"
                            chown root:root "$HOST_KEY_DIR/private_key.pem" "$HOST_KEY_DIR/public_key.pem" || true

                            cat "$ENV_FILE" > runtime.env
                            echo "\nPROD_PRIVATE_KEY_PATH=/app/identity-admin/private_key.pem" >> runtime.env
                            echo "\nPROD_PUBLIC_KEY_PATH=/app/identity-admin/public_key.pem" >> runtime.env
                            
                            docker compose --env-file runtime.env -f docker-compose.base.yml -f docker-compose.identity-admin.yml up -d --build

                            rm runtime.env
                        '''
                    }
                }
            }
        }

        stage('Submission-evaluation'){
            steps{
                withCredentials([
                    file(credentialsId: 'submission-evaluation.env', variable: 'ENV_FILE')
                ]) {
                dir('backend') {
                        sh '''
                            echo "[submission-evaluation] start build"

                            docker compose -f docker-compose.submission-evaluation.yml -f docker-compose.base.yml --env-file $ENV_FILE up -d --build
                        '''
                    }
                }
            }
        }

        stage('Problem'){
            steps{
                withCredentials([
                    file(credentialsId: 'problem.env', variable: 'ENV_FILE')
                ]) {
                dir('backend') {
                        sh '''
                            echo "[Problem] start build"

                            docker compose -f docker-compose.problem.yml -f docker-compose.base.yml --env-file $ENV_FILE up -d --build
                        '''
                    }
                }
            }
        }

        stage('Exam'){
            steps{
                withCredentials([
                    file(credentialsId: 'exam.env', variable: 'ENV_FILE')
                ]) {
                    dir('backend'){
                        sh '''
                            echo "[Exam] start build"

                            docker compose -f docker-compose.exam.yml -f docker-compose.base.yml --env-file $ENV_FILE up -d --build
                        '''
                    }
                }
            }
        }

        stage('Exam-submission-evaluation'){
            steps{
                withCredentials([
                    file(credentialsId: 'exam-submission-evaluation.env', variable: 'ENV_FILE')
                ]) {
                    dir('backend'){
                        sh '''
                            echo "[Exam-submission-evaluation] start build"

                            docker compose -f docker-compose.exam-submission-evaluation.yml -f docker-compose.base.yml --env-file $ENV_FILE up -d --build
                        '''
                    }
                }
            }
        }

        stage('message'){
            steps{
                withCredentials([
                    file(credentialsId: 'message.env', variable: 'ENV_FILE')
                ]) {
                    dir('backend'){
                        sh '''
                            echo "[message] start build"

                            docker compose -f docker-compose.message.yml -f docker-compose.base.yml --env-file $ENV_FILE up -d --build
                        '''
                    }
                }
            }
        }

        stage("finish"){
            steps{
                echo 'finished'
            }
        }
    }
}