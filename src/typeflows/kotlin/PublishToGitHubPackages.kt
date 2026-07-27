import io.typeflows.github.workflow.GitHub
import io.typeflows.github.workflow.Job
import io.typeflows.github.workflow.Permission.Contents
import io.typeflows.github.workflow.Permission.Packages
import io.typeflows.github.workflow.PermissionLevel.Read
import io.typeflows.github.workflow.PermissionLevel.Write
import io.typeflows.github.workflow.Permissions
import io.typeflows.github.workflow.RunsOn.Companion.UBUNTU_LATEST
import io.typeflows.github.workflow.Secrets
import io.typeflows.github.workflow.Tag.Companion.All
import io.typeflows.github.workflow.Workflow
import io.typeflows.github.workflow.step.RunCommand
import io.typeflows.github.workflow.step.marketplace.Checkout
import io.typeflows.github.workflow.step.marketplace.JavaDistribution.Temurin
import io.typeflows.github.workflow.step.marketplace.JavaVersion.V21
import io.typeflows.github.workflow.step.marketplace.SetupGradle
import io.typeflows.github.workflow.step.marketplace.SetupJava
import io.typeflows.github.workflow.trigger.Push
import io.typeflows.util.Builder

class PublishToGitHubPackages : Builder<Workflow> {
    override fun build() = Workflow("publish-to-github-packages") {
        displayName = "Publish to GitHub Packages"

        on += Push {
            tags += All
        }

        permissions = Permissions(Contents to Read, Packages to Write)

        jobs += Job("publish", UBUNTU_LATEST) {
            steps += Checkout()

            steps += SetupJava(Temurin, V21)

            steps += SetupGradle {
                description = "Setup Gradle"
            }

            steps += RunCommand("./gradlew publish") {
                description = "Publish to GitHub Packages"
                env["GITHUB_TOKEN"] = Secrets.GITHUB_TOKEN
                env["GITHUB_ACTOR"] = GitHub.actor
                env["GITHUB_REPOSITORY"] = GitHub.repository
                env["GITHUB_REF"] = GitHub.ref
            }
        }
    }
}
