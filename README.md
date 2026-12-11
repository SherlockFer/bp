# Blood Pressure Category Calculator

A Maven-based Java web application that calculates a blood-pressure category from systolic and diastolic readings.

The project uses Spring Boot 2.7, Java 11, Thymeleaf, Bean Validation, and JUnit 5.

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

- Java 8 or compatible JDK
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

Configure Jenkins tools named `Maven` and `JDK8`, plus credentials `SONAR_TOKEN` and environment variable `SONAR_HOST_URL`.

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

The repository includes HTTP load and browser smoke tests under `k6/`:

- `k6/smoke.js` sends GET requests to the calculator page and checks the HTTP status and page content.
- `k6/browser-smoke.js` opens Chromium, enters `125` and `75`, submits the form, and verifies the **Pre-High Blood Pressure** result.

### Run the HTTP load test

1. Install k6 and Grafana Cloud k6 from https://grafana.com/docs/k6/latest/set-up/install-k6/.
2. Authenticate k6 for Grafana Cloud:

```sh
k6 login cloud
```

3. From the project root, run the test locally:

```sh
BASE_URL=https://bpcafermin-staging-awffb2ayhka8f9a9.denmarkeast-01.azurewebsites.net k6 run k6/smoke.js
```

4. To run and display the result in Grafana Cloud:

```sh
BASE_URL=https://bpcafermin-staging-awffb2ayhka8f9a9.denmarkeast-01.azurewebsites.net k6 cloud k6/smoke.js
```

The load pattern increases to 20 virtual users, holds them for one minute, and reduces them to zero over one minute. The thresholds require less than 1% failed requests and a 95th-percentile response time below 300 ms.

### Run the browser smoke test

```sh
BASE_URL=https://bpcafermin-staging-awffb2ayhka8f9a9.denmarkeast-01.azurewebsites.net k6 run k6/browser-smoke.js
```

The browser test passes when every check succeeds and the submitted result is `Pre-High Blood Pressure`.

### Recorded performance result

A Grafana Cloud k6 test run of `k6/smoke.js` completed successfully with the following result:

| Metric | Result | Threshold/Goal |
|---|---:|---|
| Requests made | 797 | N/A |
| HTTP failures | 0 | Below 1% |
| Peak request rate | 6.67 requests/second | N/A |
| Average request rate | 3.9 requests/second | N/A |
| 95th-percentile response time | 105 ms | Below 300 ms |
| Virtual users | 20 | Test peak |
| Test duration | 3 minutes | 1m ramp up, 1m hold, 1m ramp down |

The run passed the configured error-rate and response-time thresholds, so the staging application remained stable at the test load.
