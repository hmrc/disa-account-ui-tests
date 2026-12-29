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

trait AgentReportingTestData extends DisaReturnsService with Matchers {
  val zReference                   = "Z0101"
  val zReferences: Seq[String]     = Seq(zReference)
  val reportingWindowOverrideStart = "2026-11-19T23:59:00Z"
  val reportingWindowOverrideEnd   = "2026-11-20T00:01:00Z"
  val closedPeriodDate             = "2026-11-21"
  val openPeriodDate               = "2026-11-20"

  def setupClosedPeriodWithoutReport(): Unit = {

    // Clean existing backend data
    deleteBackendMonthlyReturnsRequest(zReferences).status shouldBe 204

    // Clean existing submission data
    deleteSubmissionMonthlyReturnsRequest(zReferences).status shouldBe 204

    // Reset existing overrides
    resetSubmissionOverrides(zReferences).status shouldBe 204

    // Set clock outside the reporting window
    setSubmissionsClock(closedPeriodDate, zReferences).status shouldBe 204
  }

  def setupClosedPeriodWithReport(): Unit = {

    // Clean existing backend data
    deleteBackendMonthlyReturnsRequest(zReferences).status shouldBe 204

    // Clean existing submission data
    deleteSubmissionMonthlyReturnsRequest(zReferences).status shouldBe 204

    // Reset existing overrides
    resetSubmissionOverrides(zReferences).status shouldBe 204

    // Set clock outside the reporting window
    setSubmissionsClock(closedPeriodDate, zReferences).status shouldBe 204

    // Create monthly return/report data here
  }

  def setupOpenPeriodWithReport(): Unit = {

    // Clean existing backend data
    deleteBackendMonthlyReturnsRequest(zReferences).status shouldBe 204

    // Clean existing submission data
    deleteSubmissionMonthlyReturnsRequest(zReferences).status shouldBe 204

    // Reset existing overrides
    resetSubmissionOverrides(zReferences).status shouldBe 204

    // Set clock inside the reporting window
    setSubmissionsClock(openPeriodDate, zReferences).status shouldBe 204
  }
}
