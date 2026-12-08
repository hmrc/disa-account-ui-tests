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

import org.scalatest.Assertions.{assert, fail}
import play.api.libs.json.Json
import play.api.libs.ws.JsonBodyWritables.writeableOf_JsValue
import uk.gov.hmrc.apitestrunner.http.HttpClient
import uk.gov.hmrc.ui.conf.TestConfiguration

import scala.concurrent.Await
import scala.concurrent.duration.*

trait InternalAuthTokenSetup extends HttpClient {
  private val tokenTimeout = 10.seconds

  protected def ensureAsaInternalAuthToken(): String = {
    val token   = TestConfiguration.envConfig.getString("services.disa-account.internalAuthToken")
    val request = mkRequest(TestConfiguration.url("internal-auth"))
      .withFollowRedirects(false)
      .withRequestTimeout(tokenTimeout)

    Await.result(request.withHttpHeaders("Authorization" -> token).get(), tokenTimeout).status match {
      case 200       => ()
      case 401 | 404 =>
        val body    = Json.obj(
          "token"       -> token,
          "principal"   -> "disa-account-ui-tests",
          "permissions" -> Json.arr(
            Json.obj(
              "resourceType"     -> "disa-account",
              "resourceLocation" -> "client-details",
              "actions"          -> Json.arr("READ")
            )
          )
        )
        val created = Await.result(request.post(body), tokenTimeout)
        assert(created.status == 201, "Registering the ASA test token with internal-auth")
      case status    => fail(s"Checking the ASA test token with internal-auth returned HTTP $status")
    }

    token
  }
}
