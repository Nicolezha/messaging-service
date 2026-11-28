<br />
<div align="center">
<h3 align="center">PRAGMA POWER-UP — MESSAGING SERVICE</h3>
  <p align="center">
    Microservice responsible for sending SMS notifications to food court clients when their orders are ready.
  </p>
</div>

### Built With

* ![Java](https://img.shields.io/badge/java-%23ED8B00.svg?style=for-the-badge&logo=java&logoColor=white)
* ![Spring](https://img.shields.io/badge/Spring-6DB33F?style=for-the-badge&logo=spring&logoColor=white)
* ![Gradle](https://img.shields.io/badge/Gradle-02303A.svg?style=for-the-badge&logo=Gradle&logoColor=white)
* ![AWS SNS](https://img.shields.io/badge/AWS%20SNS-FF9900?style=for-the-badge&logo=amazonaws&logoColor=white)

<!-- GETTING STARTED -->
## Getting Started

### Prerequisites

* JDK 17
* Gradle (or the included `./gradlew` wrapper)

### Environment Variables

| Variable | Required | Default | Description |
| --- | --- | --- | --- |
| `JWT_SECRET` | Yes | - | Shared HMAC secret used to validate Bearer JWT tokens |
| `SMS_PROVIDER` | No | `log` | Provider strategy: `log` (local logging) or `sns` (AWS SNS) |
| `AWS_REGION` | No | `us-east-1` | AWS region when `SMS_PROVIDER=sns` |
| `AWS_ACCESS_KEY_ID` / `AWS_SECRET_ACCESS_KEY` | When `sns` | - | Standard AWS SDK credentials for SNS publishing |

<!-- USAGE -->
## Usage

1. Run `PowerUpApplication` or execute `./gradlew bootRun`
2. Open [http://localhost:8083/swagger-ui/index.html](http://localhost:8083/swagger-ui/index.html) in your web browser

<!-- TESTS -->
## Tests

Run unit tests and JaCoCo coverage verification (minimum 80% line coverage):

```sh
./gradlew check
```
