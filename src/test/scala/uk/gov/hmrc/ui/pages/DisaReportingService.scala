/*
 * Copyright 2025 HM Revenue & Customs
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

package uk.gov.hmrc.ui.pages

import play.api.libs.json.*
import play.api.libs.ws.DefaultBodyWritables.writeableOf_String
import play.api.libs.ws.StandaloneWSResponse
import uk.gov.hmrc.api.conf.TestEnvironment
import uk.gov.hmrc.apitestrunner.http.HttpClient
import scala.concurrent.Await
import scala.concurrent.duration.*

trait DisaReportingService extends HttpClient {

  private lazy val disaReportingHost: String = TestEnvironment.url("disa-reporting")

  def invokeCallback(zReferences: Seq[String]): StandaloneWSResponse =
    postJson(
      s"$disaReportingHost/test-only/monthly/callbacks/reconciliation/",
      Json.obj("zReferences" -> zReferences)
    )

  def cleanupReportCallbacks(zReferences: Seq[String]): StandaloneWSResponse =
    postJson(
      s"$disaReportingHost/test-only/monthly/callbacks/reconciliation/cleanup",
      Json.obj("zReferences" -> zReferences)
    )

  private def postJson(url: String, body: JsObject): StandaloneWSResponse =
    Await.result(
      mkRequest(url).addHttpHeaders("Content-Type" -> "application/json").post(Json.stringify(body)),
      10.seconds
    )
}
