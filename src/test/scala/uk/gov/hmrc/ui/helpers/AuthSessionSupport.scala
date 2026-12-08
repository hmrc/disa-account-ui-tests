/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.ui.helpers

import org.scalatest.Assertions.assert
import play.api.libs.json.Json
import play.api.libs.ws.JsonBodyWritables.writeableOf_JsValue
import uk.gov.hmrc.apitestrunner.http.HttpClient
import uk.gov.hmrc.ui.conf.TestConfiguration

import java.util.concurrent.ThreadLocalRandom
import scala.concurrent.Await
import scala.concurrent.duration.*

trait AuthSessionSupport extends HttpClient {
  protected final val authorizationHeader  = "Authorization"
  protected final val activeEnrolmentState = "Activated"

  private val keyField     = "key"
  private val loginTimeout = 30.seconds

  protected def createOrganisationUserBearerToken(
    zReference: String,
    enrolmentState: String = activeEnrolmentState
  ): String =
    createUserBearerToken(zReference, "Organisation", enrolmentState)

  protected def createIndividualUserBearerToken(zReference: String): String =
    createUserBearerToken(zReference, "Individual", activeEnrolmentState)

  private def createUserBearerToken(zReference: String, affinityGroup: String, enrolmentState: String): String = {
    val body     = Json.obj(
      "credId"             -> generateClientId(),
      "affinityGroup"      -> affinityGroup,
      "credentialStrength" -> "strong",
      "credentialRole"     -> "admin",
      "excludeGnapToken"   -> true,
      "enrolments"         -> Json.arr(
        Json.obj(
          keyField      -> "HMRC-DISA-ORG",
          "identifiers" -> Json.arr(Json.obj(keyField -> "ZREF", "value" -> zReference)),
          "state"       -> enrolmentState
        )
      )
    )
    val response = Await.result(
      mkRequest(TestConfiguration.url("auth-login-api"))
        .withFollowRedirects(false)
        .withRequestTimeout(loginTimeout)
        .post(body),
      loginTimeout
    )
    assert(response.status == 201, "Creating a Government Gateway session")
    response
      .header(authorizationHeader)
      .getOrElse(throw new IllegalStateException("auth-login-api returned no bearer token"))
  }

  private def generateClientId(): String =
    ThreadLocalRandom.current().nextLong(1_000_000_000_000_000L, 10_000_000_000_000_000L).toString
}
