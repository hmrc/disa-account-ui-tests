/*
 * Copyright 2023 HM Revenue & Customs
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

package uk.gov.hmrc.ui.specs
import uk.gov.hmrc.ui.helpers.AgentLoginHelper
import uk.gov.hmrc.ui.helpers.AgentReportingTestData
import uk.gov.hmrc.ui.pages.*
import uk.gov.hmrc.ui.specs.tags.WIP

import java.nio.file.Paths
import scala.language.postfixOps

class AgentReportingSpec extends BaseSpec with AgentReportingTestData {

  Feature("Agent Reporting functionality") {

    Scenario("1. Agent can download Excel template when reporting period is closed and no report is available", WIP) {
      // Given reporting period is closed and no report is available
      setupClosedPeriodWithoutReport()

      // Reuse existing agent login and client selection
      AgentLoginHelper.loginAndAccessClient("Z0101")

      // Verify reporting options
      AgentReportingPage.isExcelTemplateAvailable shouldBe true
      AgentReportingPage.isFullReportAvailable    shouldBe false
      AgentReportingPage.isChangeClientAvailable  shouldBe true

      // Download Excel template
      //AgentReportingPage.downloadExcelTemplate()
    }

    Scenario("2. Agent can download full report and Excel template when reporting period is closed") {

      // Given reporting period is closed and report is available
      setupClosedPeriodWithReport()

      // When agent logs in and accesses client details
      AgentLoginHelper.loginAndAccessClient(zReference)

      // Then full report, Excel template and change client are available
      AgentReportingPage.isFullReportAvailable    shouldBe true
      AgentReportingPage.isExcelTemplateAvailable shouldBe true
      AgentReportingPage.isChangeClientAvailable  shouldBe true

      // Download reports
      //AgentReportingPage.downloadFullReport()
      //AgentReportingPage.downloadExcelTemplate()

    }
    Scenario("3. Agent can upload report when reporting period is open") {

      // Given reporting period is open
      setupOpenPeriodWithReport()

      // When agent accesses client details
      AgentLoginHelper.loginAndAccessClient(zReference)

      // Then upload option is available
      AgentReportingPage.isUploadReportAvailable shouldBe true

      // Upload report
      val reportFile = Paths
        .get(
          getClass.getResource("/test-data/valid-report.csv").toURI
        )
        .toAbsolutePath
        .toString

      AgentReportingPage.clickUploadReport()
      AgentReportingPage.selectReportFile(reportFile)
      AgentReportingPage.submitReportUpload()

      // Verify Excel template and change client are available
      AgentReportingPage.isExcelTemplateAvailable shouldBe true
      AgentReportingPage.isChangeClientAvailable  shouldBe true
    }

    Scenario("4. Agent can download full report and upload report when reporting period is open") {

      // Given reporting period is open and report is available
      setupOpenPeriodWithReport()

      // When agent accesses client details
      AgentLoginHelper.loginAndAccessClient(zReference)

      // Then all reporting options are available
      AgentReportingPage.isFullReportAvailable    shouldBe true
      AgentReportingPage.isUploadReportAvailable  shouldBe true
      AgentReportingPage.isExcelTemplateAvailable shouldBe true
      AgentReportingPage.isChangeClientAvailable  shouldBe true

      // Download full report
      AgentReportingPage.downloadFullReport()

      // Upload report
      val reportFile = Paths
        .get(
          getClass.getResource("/test-data/valid-report.csv").toURI
        )
        .toAbsolutePath
        .toString

      AgentReportingPage.clickUploadReport()
      AgentReportingPage.selectReportFile(reportFile)
      AgentReportingPage.submitReportUpload()

      // Download Excel template
      AgentReportingPage.downloadExcelTemplate()
    }
  }
}
