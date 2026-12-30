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
import org.scalatest.matchers.should.Matchers
import uk.gov.hmrc.ui.pages.*

trait AgentReportingTestData extends DisaReportingService with DisaSubmissionService with Matchers {
  val zReference               = "Z0101"
  val zReferences: Seq[String] = Seq(zReference)
  val closedPeriodDate         = "2026-11-21"
  val openPeriodDate           = "2026-11-12"

  def setupClosedPeriodWithoutReport(): Unit = {
    resetSubmissionOverrides(zReferences).status shouldBe 204
    setSubmissionsClock(
      closedPeriodDate,
      zReferences
    ).status                                     shouldBe 204
  }
  def setupClosedPeriodWithReport(): Unit    = {
    resetSubmissionOverrides(zReferences).status shouldBe 204
    setSubmissionsClock(
      closedPeriodDate,
      zReferences
    ).status                                     shouldBe 204
    invokeCallback(zReferences).status           shouldBe 204
  }
  def setupOpenPeriodWithoutReport(): Unit   = {
    resetSubmissionOverrides(zReferences).status shouldBe 204
    setSubmissionsClock(
      openPeriodDate,
      zReferences
    ).status                                     shouldBe 204
  }
  def setupOpenPeriodWithReport(): Unit      = {
    resetSubmissionOverrides(zReferences).status shouldBe 204
    setSubmissionsClock(
      openPeriodDate,
      zReferences
    ).status                                     shouldBe 204
    invokeCallback(zReferences).status           shouldBe 204
  }
  def cleanupCallbacks(): Unit               =
    cleanupReportCallbacks(zReferences).status shouldBe 204
}
