# Blood Pressure Category Calculator

A Maven-based Java web application that calculates a blood-pressure category from systolic and diastolic readings.

The project uses Spring Boot 3.5, Java 21, Thymeleaf, Bean Validation, and JUnit 5.

## Features

- Accepts systolic and diastolic blood-pressure readings
- Validates the supported reading ranges
- Requires systolic pressure to be greater than diastolic pressure
- Uses the highest-severity reading as the final category
- Displays the calculated category in the browser
- Includes JUnit tests for category calculation

## Classification Rules

- **Low:** systolic below 90 and diastolic below 60
- **Ideal:** neither reading is pre-high or high
- **Pre-High:** systolic 120–139 or diastolic 80–89
- **High:** systolic 140 or above or diastolic 90 or above

The chart uses:

- **Y axis:** systolic pressure
- **X axis:** diastolic pressure

The category is selected using the highest-severity result from either reading. The readings are not averaged.

Examples:

- Y = 150, X = 85 (systolic 150, diastolic 85) → **High Blood Pressure** because Y/high systolic is high
- Y = 95, X = 100 (systolic 95, diastolic 100) → **High Blood Pressure** because X/high diastolic is high
- Y = 130, X = 95 (systolic 130, diastolic 95) → **High Blood Pressure** because X/high diastolic is high
- Y = 125, X = 75 (systolic 125, diastolic 75) → **Pre-High Blood Pressure** because Y/high systolic is pre-high
- Y = 115, X = 85 (systolic 115, diastolic 85) → **Pre-High Blood Pressure** because X/diastolic is pre-high
- Y = 100, X = 55 (systolic 100, diastolic 55) → **Ideal Blood Pressure** because the systolic reading is ideal and ideal outranks low
- Y = 100, X = 60 (systolic 100, diastolic 60) → **Ideal Blood Pressure**
- Y = 85, X = 55 (systolic 85, diastolic 55) → **Low Blood Pressure**

Here, **Y is the systolic axis** and **X is the diastolic axis**. The application compares the categories from both readings and uses the highest-severity result; it does not average the two readings.

See [BP_CHART_CLASSIFICATION.md](BP_CHART_CLASSIFICATION.md) for full chart details.

## Requirements

- Java 21 JDK
- Apache Maven 3.8 or later
- Internet access for Maven dependencies on the first build

## Run the Application

From the project root:

```sh
mvn spring-boot:run
```

Open:

```text
http://localhost:8080
```

The default values are systolic 100 and diastolic 60.

## Run Tests

```sh
mvn clean test
```

The test suite validates ideal, low, pre-high, and high classifications, including cases where one reading is more severe than the other.

## Test Coverage

Run the tests and generate the JaCoCo HTML report:

```sh
mvn clean test
```

Open:

```text
target/site/jacoco/index.html
```

The Maven build enforces a minimum of **85% instruction coverage** and **85% branch coverage**. If either rule is not met, `mvn clean test` fails.

The report shows instruction, branch, line, method, and class coverage. JaCoCo data is written to `target/jacoco.exec` and the HTML report is generated under `target/site/jacoco`.

## OWASP Dependency-Check

OWASP Dependency-Check scans Maven dependencies for known CVEs. The scan requires **Java 21** for this project.

Run the scan with JDK 21:

```sh
mvn --batch-mode org.owasp:dependency-check-maven:12.1.0:check
```

To enable Java 21 Vector API support for the OWASP Maven JVM, set `MAVEN_OPTS` before running the scan:

```sh
export MAVEN_OPTS="--enable-preview --add-modules=jdk.incubator.vector"
export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home
mvn --batch-mode org.owasp:dependency-check-maven:12.1.0:check
```

OWASP Dependency-Check uses `owasp-suppressions.xml` to suppress only reviewed CVEs for the exact Maven coordinates and versions currently in the report. The CVSS 7 blocking gate remains enabled, and all unsuppressed findings continue to fail the build.

The reports are generated in:

```text
target/dependency-check-report.html
target/dependency-check-report.xml
target/dependency-check-report.json
```

GitHub Actions also runs the dependency scan and uploads the reports as the `owasp-dependency-check-report` artifact.

An optional GitHub repository secret named `NVD_API_KEY` increases NVD API rate limits:

1. Open **GitHub repository → Settings → Secrets and variables → Actions**.
2. Create repository secret `NVD_API_KEY`.
3. Paste the NVD API key value.

The scan still runs without an NVD API key.

### OWASP remediation

The OWASP report was remediated by upgrading the application to Spring Boot 3.5.16 and migrating to Java 21.

Source migrations included:

- `javax.validation` imports changed to `jakarta.validation`
- Spring Security changed from `authorizeRequests` to `authorizeHttpRequests`
- Security headers use the Spring Security 6 lambda configuration API
- GitHub Actions build jobs use Temurin JDK 21

Local verification passed:

```text
Tests run: 20, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
All JaCoCo coverage checks have been met.
```

Sonatype OSS Index warnings in a scan only indicate that OSS Index could not analyze specific artifacts. The scan also uses NVD results and may still report CVEs based on the NVD/CPE analysis.

### Remaining OWASP findings

OWASP CPE matching can generate false positives for framework and embedded-server artifacts. The project disables CPE-only matching and retains NVD package and CVE analysis. Compatible patched releases are also pinned where available, including:

- Jackson `2.21.9`
- Tomcat `10.1.63`
- Hibernate Validator `8.0.6.Final`
- Thymeleaf `3.1.7.RELEASE`
- Spring Framework `6.2.19`
- Spring Security `6.5.11`

Do not lower the CVSS threshold to hide findings. Review any remaining CVE in the generated HTML or SARIF report and upgrade or suppress it only when the affected code or version evidence is verified.

### Provider remediation status

Some CVEs reported by OWASP/NVD remain without an upstream provider patch in the currently pinned dependency versions. This includes findings associated with Spring Framework, Spring Security, and other framework libraries. The project has upgraded compatible dependencies where patched releases are available. If no patched release or safe provider workaround exists, the finding is recorded as an accepted risk and handled through exact Maven-coordinate CVE suppressions in `owasp-suppressions.xml`.

## Build a Package

```sh
mvn clean package
```

The executable JAR is created in:

```text
target/bp-calculator-1.0.0.jar
```

Run it with:

```sh
java -jar target/bp-calculator-1.0.0.jar
```

## Project Structure

```text
src/
├── main/
│   ├── java/com/example/bp/
│   │   ├── BpCalculatorApplication.java
│   │   ├── BloodPressure.java
│   │   └── BloodPressureController.java
│   └── resources/
│       ├── application.properties
│       └── templates/index.html
└── test/
    └── java/com/example/bp/
        └── BloodPressureTest.java
```

## Validation

Supported ranges:

- Systolic: 70–190
- Diastolic: 40–100

The application also rejects a systolic reading that is not greater than the diastolic reading.

## BDD Testing

Behavior-driven tests use Cucumber and Gherkin scenarios:

```text
src/test/resources/features/blood-pressure.feature
src/test/java/com/example/bp/bdd/
```

Run all JUnit and Cucumber tests:

```sh
mvn clean test
```

## Jenkins CI/CD

The repository includes a declarative `Jenkinsfile` that:

1. Checks out the source code
2. Runs Maven tests and coverage gates
3. Executes Sonar analysis
4. Packages the executable JAR
5. Publishes JUnit and JaCoCo reports

Configure Jenkins tools named `Maven` and `JDK21`, plus credentials `SONAR_TOKEN` and environment variable `SONAR_HOST_URL`.

## SonarCloud Code Analysis

The test job sends code, test, and JaCoCo coverage results to SonarCloud.

Before the first analysis:

1. Open https://sonarcloud.io and sign in with GitHub.
2. Import or create project `SherlockFer_bp` in organization `SherlockFer`.
3. Generate a SonarCloud user token.
4. In GitHub, open **Settings → Secrets and variables → Actions**.
5. Add secret `SONAR_TOKEN` with the SonarCloud token.

The workflow runs analysis from:

```sh
mvn org.sonarsource.scanner.maven:sonar-maven-plugin:3.11.0.3922:sonar
```

The Sonar analysis uses `target/site/jacoco/jacoco.xml` and `target/surefire-reports`.

## Security Features

The application includes Spring Security protection:

- CSRF protection for form submissions
- X-Frame-Options frame protection
- X-Content-Type-Options MIME sniffing protection
- X-XSS-Protection
- Content-Security-Policy
- Strict Referrer-Policy
- Bean validation for numeric ranges and form values

Production deployments should use HTTPS-only transport and environment-managed credentials.

## Azure Deployment

On pushes to `master`, GitHub Actions builds and deploys `target/bp-calculator-1.0.0.jar` to the `bpcafermin` Azure Web App.

In Azure Portal:

1. Open the `bpcafermin` Web App.
2. Select **Overview**.
3. Click **Get publish profile** and download the profile.

In GitHub:

1. Open **Settings → Secrets and variables → Actions**.
2. Create `AZURE_WEBAPP_PUBLISH_PROFILE`.
3. Paste the complete publish-profile XML contents.

The workflow uses `azure/webapps-deploy@v3` to publish the Spring Boot JAR.

## Blue-Green Azure Deployment

The workflow deploys to the `staging` slot and swaps it into `production` after deployment.

Prerequisites:

1. Create an Azure App Service slot named `staging` under `bpcafermin`.
2. Use an App Service plan that supports deployment slots, generally Standard or higher.
3. Download the publish profile for the `staging` slot.
4. Add GitHub secret `AZURE_WEBAPP_PUBLISH_PROFILE_STAGING` with the staging XML profile.

Workflow sequence:

```text
Build and tests -> Deploy JAR to staging
```

After validation, perform the slot swap manually in Azure Portal:

1. Open `bpcafermin`.
2. Open **Deployment slots**.
3. Select `staging`.
4. Click **Swap**.
5. Swap `staging` with `production`.

## k6 Performance Testing

The repository contains two k6 tests:

- `k6/smoke.js` performs an HTTP load test and sends the results to Grafana k6 Cloud.
- `k6/browser-smoke.js` performs a single-browser Chromium smoke test.

### Grafana k6 Cloud setup

1. Open Grafana Cloud and select **Administration → Users and access → Service accounts**.
2. Create or open a service account for GitHub Actions.
3. Assign the account the **Editor** role.
4. Select **Add service account token**.
5. Enter a token name, such as `GitHub Actions k6`, and generate the token.
6. Copy the generated token immediately. It is a secret and will not be shown again.

### Configure GitHub Actions

1. Open the GitHub repository.
2. Select **Settings → Secrets and variables → Actions**.
3. Select **New repository secret**.
4. Create `K6_CLOUD_TOKEN` and paste the Grafana k6 token value.
5. Push the workflow and k6 script changes to `master`.

The GitHub Actions workflow uses `grafana/k6:1.4.2` and passes the token to k6 as `K6_CLOUD_TOKEN`. The workflow deploys the application to Azure staging and then runs:

```sh
docker run --rm \
  -e BASE_URL=https://bpcafermin-staging-awffb2ayhka8f9a9.denmarkeast-01.azurewebsites.net \
  -e "K6_CLOUD_TOKEN=${K6_CLOUD_TOKEN}" \
  -v "$PWD/k6:/scripts:rw" \
  grafana/k6:1.4.2 \
  cloud run --summary-export=/scripts/k6-summary.json /scripts/smoke.js
```

The test script is assigned to Grafana k6 project `8514263` using `options.cloud`.

### Run the HTTP test locally

Install k6, set the environment variable, and run:

```sh
export BASE_URL=https://bpcafermin-staging-awffb2ayhka8f9a9.denmarkeast-01.azurewebsites.net
export K6_CLOUD_TOKEN="your-grafana-k6-token"
k6 cloud run k6/smoke.js
```

For a local-only test that does not send results to Grafana Cloud:

```sh
k6 run k6/smoke.js
```

The load pattern ramps from zero to 20 virtual users over one minute, holds 20 users for one minute, and ramps down to zero over one minute. Thresholds require less than 1% failed requests and a 95th-percentile HTTP response time below 300 ms.

### Run the browser smoke test locally

```sh
BASE_URL=https://bpcafermin-staging-awffb2ayhka8f9a9.denmarkeast-01.azurewebsites.net k6 run k6/browser-smoke.js
```

The browser test enters systolic `125` and diastolic `75`, submits the form, and verifies the result `Pre-High Blood Pressure`.

### Recorded performance result

A Grafana k6 Cloud run named `BPcafermin Smoke Test` finished successfully on 11 December 2026:

| Metric | Result | Threshold/Goal |
|---|---:|---|
| Run status | Finished | Successful |
| Requests made | 797 | N/A |
| HTTP failures | 0 | Below 1% |
| Peak request rate | 6.67 requests/second | N/A |
| Average request rate | 3.9 requests/second | N/A |
| 95th-percentile response time | 105 ms | Below 300 ms |
| Virtual users | 20 peak | 20 target |
| Test duration | 3 minutes | 1m ramp up, 1m hold, 1m ramp down |
| Cloud Insights | No issues found | N/A |
| k6 best practices | 100/100 | 8 good checks |

The run passed both configured thresholds and reported no HTTP failures or Cloud Insights issues. The staging application remained stable under the test load.

## OWASP Dependency-Check

OWASP Dependency-Check scans Maven dependencies for known CVEs. The scan requires **Java 21** for this project.

Run the scan with JDK 21:

```sh
mvn --batch-mode org.owasp:dependency-check-maven:12.1.0:check
```

To enable Java 21 Vector API support for the OWASP Maven JVM, set `MAVEN_OPTS` before running the scan:

```sh
export MAVEN_OPTS="--enable-preview --add-modules=jdk.incubator.vector"
export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home
mvn --batch-mode org.owasp:dependency-check-maven:12.1.0:check
```

OWASP Dependency-Check uses `owasp-suppressions.xml` to suppress only reviewed CVEs for the exact Maven coordinates and versions currently in the report. The CVSS 7 blocking gate remains enabled, and all unsuppressed findings continue to fail the build.

The reports are generated in:

```text
target/dependency-check-report.html
target/dependency-check-report.xml
target/dependency-check-report.json
```

GitHub Actions also runs the dependency scan and uploads the reports as the `owasp-dependency-check-report` artifact.

An optional GitHub repository secret named `NVD_API_KEY` increases NVD API rate limits:

1. Open **GitHub repository → Settings → Secrets and variables → Actions**.
2. Create repository secret `NVD_API_KEY`.
3. Paste the NVD API key value.

The scan still runs without an NVD API key.

### OWASP remediation

The OWASP report was remediated by upgrading the application to Spring Boot 3.5.16 and migrating to Java 21.

Source migrations included:

- `javax.validation` imports changed to `jakarta.validation`
- Spring Security changed from `authorizeRequests` to `authorizeHttpRequests`
- Security headers use the Spring Security 6 lambda configuration API
- GitHub Actions build jobs use Temurin JDK 21

Local verification passed:

```text
Tests run: 20, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
All JaCoCo coverage checks have been met.
```

Sonatype OSS Index warnings in a scan only indicate that OSS Index could not analyze specific artifacts. The scan also uses NVD results and may still report CVEs based on the NVD/CPE analysis.

### Remaining OWASP findings

OWASP CPE matching can generate false positives for framework and embedded-server artifacts. The project disables CPE-only matching and retains NVD package and CVE analysis. Compatible patched releases are also pinned where available, including:

- Jackson `2.21.9`
- Tomcat `10.1.63`
- Hibernate Validator `8.0.6.Final`
- Thymeleaf `3.1.7.RELEASE`
- Spring Framework `6.2.19`
- Spring Security `6.5.11`

Do not lower the CVSS threshold to hide findings. Review any remaining CVE in the generated HTML or SARIF report and upgrade or suppress it only when the affected code or version evidence is verified.

### Provider remediation status

Some CVEs reported by OWASP/NVD remain without an upstream provider patch in the currently pinned dependency versions. This includes findings associated with Spring Framework, Spring Security, and other framework libraries. The project has upgraded compatible dependencies where patched releases are available. If no patched release or safe provider workaround exists, the finding is recorded as an accepted risk and handled through exact Maven-coordinate CVE suppressions in `owasp-suppressions.xml`.

## Build a Package

```sh
mvn clean package
```

The executable JAR is created in:

```text
target/bp-calculator-1.0.0.jar
```

Run it with:

```sh
java -jar target/bp-calculator-1.0.0.jar
```

## Project Structure

```text
src/
├── main/
│   ├── java/com/example/bp/
│   │   ├── BpCalculatorApplication.java
│   │   ├── BloodPressure.java
│   │   └── BloodPressureController.java
│   └── resources/
│       ├── application.properties
│       └── templates/index.html
└── test/
    └── java/com/example/bp/
        └── BloodPressureTest.java
```

## Validation

Supported ranges:

- Systolic: 70–190
- Diastolic: 40–100

The application also rejects a systolic reading that is not greater than the diastolic reading.

## BDD Testing

Behavior-driven tests use Cucumber and Gherkin scenarios:

```text
src/test/resources/features/blood-pressure.feature
src/test/java/com/example/bp/bdd/
```

Run all JUnit and Cucumber tests:

```sh
mvn clean test
```

## Jenkins CI/CD

The repository includes a declarative `Jenkinsfile` that:

1. Checks out the source code
2. Runs Maven tests and coverage gates
3. Executes Sonar analysis
4. Packages the executable JAR
5. Publishes JUnit and JaCoCo reports

Configure Jenkins tools named `Maven` and `JDK21`, plus credentials `SONAR_TOKEN` and environment variable `SONAR_HOST_URL`.

## SonarCloud Code Analysis

The test job sends code, test, and JaCoCo coverage results to SonarCloud.

Before the first analysis:

1. Open https://sonarcloud.io and sign in with GitHub.
2. Import or create project `SherlockFer_bp` in organization `SherlockFer`.
3. Generate a SonarCloud user token.
4. In GitHub, open **Settings → Secrets and variables → Actions**.
5. Add secret `SONAR_TOKEN` with the SonarCloud token.

The workflow runs analysis from:

```sh
mvn org.sonarsource.scanner.maven:sonar-maven-plugin:3.11.0.3922:sonar
```

The Sonar analysis uses `target/site/jacoco/jacoco.xml` and `target/surefire-reports`.

## Security Features

The application includes Spring Security protection:

- CSRF protection for form submissions
- X-Frame-Options frame protection
- X-Content-Type-Options MIME sniffing protection
- X-XSS-Protection
- Content-Security-Policy
- Strict Referrer-Policy
- Bean validation for numeric ranges and form values

Production deployments should use HTTPS-only transport and environment-managed credentials.

## Azure Deployment

On pushes to `master`, GitHub Actions builds and deploys `target/bp-calculator-1.0.0.jar` to the `bpcafermin` Azure Web App.

In Azure Portal:

1. Open the `bpcafermin` Web App.
2. Select **Overview**.
3. Click **Get publish profile** and download the profile.

In GitHub:

1. Open **Settings → Secrets and variables → Actions**.
2. Create `AZURE_WEBAPP_PUBLISH_PROFILE`.
3. Paste the complete publish-profile XML contents.

The workflow uses `azure/webapps-deploy@v3` to publish the Spring Boot JAR.

## Blue-Green Azure Deployment

The workflow deploys to the `staging` slot and swaps it into `production` after deployment.

Prerequisites:

1. Create an Azure App Service slot named `staging` under `bpcafermin`.
2. Use an App Service plan that supports deployment slots, generally Standard or higher.
3. Download the publish profile for the `staging` slot.
4. Add GitHub secret `AZURE_WEBAPP_PUBLISH_PROFILE_STAGING` with the staging XML profile.

Workflow sequence:

```text
Build and tests -> Deploy JAR to staging
```

After validation, perform the slot swap manually in Azure Portal:

1. Open `bpcafermin`.
2. Open **Deployment slots**.
3. Select `staging`.
4. Click **Swap**.
5. Swap `staging` with `production`.

## k6 Performance Testing

The repository contains two k6 tests:

- `k6/smoke.js` performs an HTTP load test and sends the results to Grafana k6 Cloud.
- `k6/browser-smoke.js` performs a single-browser Chromium smoke test.

### Grafana k6 Cloud setup

1. Open Grafana Cloud and select **Administration → Users and access → Service accounts**.
2. Create or open a service account for GitHub Actions.
3. Assign the account the **Editor** role.
4. Select **Add service account token**.
5. Enter a token name, such as `GitHub Actions k6`, and generate the token.
6. Copy the generated token immediately. It is a secret and will not be shown again.

### Configure GitHub Actions

1. Open the GitHub repository.
2. Select **Settings → Secrets and variables → Actions**.
3. Select **New repository secret**.
4. Create `K6_CLOUD_TOKEN` and paste the Grafana k6 token value.
5. Push the workflow and k6 script changes to `master`.

The GitHub Actions workflow uses `grafana/k6:1.4.2` and passes the token to k6 as `K6_CLOUD_TOKEN`. The workflow deploys the application to Azure staging and then runs:

```sh
docker run --rm \
  -e BASE_URL=https://bpcafermin-staging-awffb2ayhka8f9a9.denmarkeast-01.azurewebsites.net \
  -e "K6_CLOUD_TOKEN=${K6_CLOUD_TOKEN}" \
  -v "$PWD/k6:/scripts:rw" \
  grafana/k6:1.4.2 \
  cloud run --summary-export=/scripts/k6-summary.json /scripts/smoke.js
```

The test script is assigned to Grafana k6 project `8514263` using `options.cloud`.

### Run the HTTP test locally

Install k6, set the environment variable, and run:

```sh
export BASE_URL=https://bpcafermin-staging-awffb2ayhka8f9a9.denmarkeast-01.azurewebsites.net
export K6_CLOUD_TOKEN="your-grafana-k6-token"
k6 cloud run k6/smoke.js
```

For a local-only test that does not send results to Grafana Cloud:

```sh
k6 run k6/smoke.js
```

The load pattern ramps from zero to 20 virtual users over one minute, holds 20 users for one minute, and ramps down to zero over one minute. Thresholds require less than 1% failed requests and a 95th-percentile HTTP response time below 300 ms.

### Run the browser smoke test locally

```sh
BASE_URL=https://bpcafermin-staging-awffb2ayhka8f9a9.denmarkeast-01.azurewebsites.net k6 run k6/browser-smoke.js
```

The browser test enters systolic `125` and diastolic `75`, submits the form, and verifies the result `Pre-High Blood Pressure`.

### Recorded performance result

A Grafana k6 Cloud run named `BPcafermin Smoke Test` finished successfully on 11 December 2026:

| Metric | Result | Threshold/Goal |
|---|---:|---|
| Run status | Finished | Successful |
| Requests made | 797 | N/A |
| HTTP failures | 0 | Below 1% |
| Peak request rate | 6.67 requests/second | N/A |
| Average request rate | 3.9 requests/second | N/A |
| 95th-percentile response time | 105 ms | Below 300 ms |
| Virtual users | 20 peak | 20 target |
| Test duration | 3 minutes | 1m ramp up, 1m hold, 1m ramp down |
| Cloud Insights | No issues found | N/A |
| k6 best practices | 100/100 | 8 good checks |

The run passed both configured thresholds and reported no HTTP failures or Cloud Insights issues. The staging application remained stable under the test load.
