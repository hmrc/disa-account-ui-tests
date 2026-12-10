**This is the template README. Please update this with project specific content.**

# disa-account-ui-tests

disa-account-frontend UI journey tests and disa-account client-details endpoint tests.

## Pre-requisites

### Services

Start Mongo Docker container as follows:

```bash
docker run --rm -d -p 27017:27017 --name mongo percona/percona-server-mongodb:6.0
```

Start `DISA_ACCOUNT_ALL` services as follows:

```bash
sm2 --start DISA_ACCOUNT_ALL
```

## Tests

Run tests as follows:

* Argument `<browser>` must be `chrome`, `edge`, or `firefox`.
* Argument `<environment>` must be `local`, `dev`, `qa` or `staging`.

```bash
sbt clean -Dbrowser="<browser>" -Denvironment="<environment>" test testReport
```

### Client-details endpoints

The ASA and BTA checks run against the local `DISA_ACCOUNT_ALL` services. Use a
`disa-account` build that exposes both `/client-details/agent-services/:zref`
and `/client-details/business-tax-account/:zReference`.

The ASA checks use the local internal-auth `/test-only/token` endpoint to
register their test token with `READ` access to `disa-account/client-details` if needed.

Run just the endpoint tests without starting a browser:

```bash
sbt -Denvironment=local "testOnly uk.gov.hmrc.ui.specs.ClientDetailsSpec"
```

```bash
./run_tests.sh
```

For the endpoint-only command above, pass `-Dlocal.services.disa-account.port=12115`
directly to `sbt`.

## Scalafmt

Check all project files are formatted as expected as follows:

```bash
sbt scalafmtCheckAll scalafmtCheck
```

Format `*.sbt` and `project/*.scala` files as follows:

```bash
sbt scalafmtSbt
```

Format all project files as follows:

```bash
sbt scalafmtAll
```

## License

This code is open source software licensed under the [Apache 2.0 License]("http://www.apache.org/licenses/LICENSE-2.0.html").