// Builds the repository, keeps the jars, copies them to a server if a folder is given, then sends a summary to Discord.
//
// To configure in Jenkins:
//   - a Maven installation named "Maven"
//   - optional: a "Secret text" credential which contains the address of a Discord webhook. Give its name in DISCORD_CREDENTIAL

pipeline {
    agent any

    tools {
        maven 'Maven'
    }

    parameters {
        string(name: 'DEPLOY_FOLDER', defaultValue: '', description: 'Folder which contains server/plugins and proxy/plugins. Empty: no deployment')
        string(name: 'DISCORD_CREDENTIAL', defaultValue: '', description: 'Name of the credential of the Discord webhook. Empty: no notification')
    }

    stages {
        stage('Build and test') {
            steps {
                sh 'mvn --batch-mode clean package'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: '**/target/surefire-reports/*.xml'
                }
                success {
                    archiveArtifacts artifacts: 'platforms/*/target/*.jar, modules/*/target/*.jar', excludes: '**/original-*.jar', fingerprint: true
                }
            }
        }

        stage('Deploy') {
            when {
                expression { params.DEPLOY_FOLDER?.trim() }
            }
            steps {
                sh '''
                    cp platforms/spigot/target/spigot-*.jar "$DEPLOY_FOLDER/server/plugins/snk-core-spigot.jar"
                    cp platforms/bungeecord/target/bungeecord-*.jar "$DEPLOY_FOLDER/proxy/plugins/snk-core-bungeecord.jar"
                    cp modules/nameable-player/target/nameable-player-*.jar "$DEPLOY_FOLDER/server/plugins/nameable-player.jar"
                '''
            }
        }
    }

    post {
        always {
            script {
                if (params.DISCORD_CREDENTIAL?.trim()) {
                    withCredentials([string(credentialsId: params.DISCORD_CREDENTIAL, variable: 'DISCORD_WEBHOOK')]) {
                        discordSend title: "${env.JOB_NAME} #${currentBuild.number}",
                                description: "**Status:** ${currentBuild.currentResult}\n\n${describeChanges()}",
                                link: env.BUILD_URL,
                                successful: currentBuild.resultIsBetterOrEqualTo('SUCCESS'),
                                webhookURL: env.DISCORD_WEBHOOK
                    }
                }
            }
        }
    }
}

/** List the commits of the build, 10 at most. */
String describeChanges() {
    def lines = []

    for (changeSet in currentBuild.changeSets) {
        for (commit in changeSet.items) {
            lines << "- `${commit.commitId.take(7)}` ${commit.msg}"
        }
    }

    if (lines.isEmpty()) return '**Changes:** none'

    def message = '**Changes:**\n' + lines.take(10).join('\n')
    return lines.size() > 10 ? "${message}\n- ${lines.size() - 10} more commits" : message
}
