# Job Choice Parameter

## Introduction

Adds a `jobChoice` build parameter: a dropdown that lists the jobs inside a folder, multibranch project or matrix project.
Use it to let a user pick, for example, the branch job whose artifacts a build should copy with the [Copy Artifact](https://plugins.jenkins.io/copyartifact/) plugin.

- The dropdown shows each job's short name. The parameter value is the job's full name, such as `my-folder/my-project/main`.
- Nested items are included.
- Jobs are ordered by the time of their last build, oldest first. Jobs that were never built come first.
- The list is refreshed at most once per minute.

## Getting started

### Job configuration

In the job configuration, select **This project is parameterized**, add a **Job choice** parameter and fill in:

- the parameter name,
- the full path of the folder, multibranch project or matrix project, for example `/my-folder/my-project`,
- under **Advanced**, optionally the short name of the job selected by default and a description.

### Pipeline

```groovy
pipeline {
    agent any
    parameters {
        jobChoice(name: 'BUILD_JOB', path: '/my-folder/my-project', defaultValue: 'main', description: 'Job to copy artifacts from')
    }
    stages {
        stage('Copy') {
            steps {
                copyArtifacts(projectName: params.BUILD_JOB, selector: lastSuccessful())
            }
        }
    }
}
```

## Contributing

Refer to our [contribution guidelines](https://github.com/jenkinsci/.github/blob/master/CONTRIBUTING.md).

## LICENSE

Licensed under MIT, see [LICENSE](LICENSE.md).
