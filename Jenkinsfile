
node {
    def mavenHome = tool name: 'maven'

    stage('Check Out') {
        git branch: 'main',
            url: 'https://github.com/chellari-vijaykrishna/library-repo-management'
    }

    stage('Compile') {
        sh "${mavenHome}/bin/mvn compile"
    }

    stage('Test') {
        sh "${mavenHome}/bin/mvn test"
    }

    stage('Build') {
        sh "${mavenHome}/bin/mvn clean package"
    }

    stage('Sonar') {
        sh "${mavenHome}/bin/mvn sonar:sonar"
    }

    stage('Nexus') {
        sh "${mavenHome}/bin/mvn deploy"
    }

    stage('Deploy') {
            sh '''
                curl --fail --show-error \
                  --user "vijay:password" \
                  --upload-file target/library-management-system.war \
                  "http://18.61.173.49:8080/manager/text/deploy?path=/library-management-system&update=true"
            '''
        }
}
