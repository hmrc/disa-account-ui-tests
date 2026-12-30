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
import uk.gov.hmrc.ui.pages._
import java.util.UUID

object AgentLoginHelper extends Matchers {

  def loginAndAccessClient(zReference: String): Unit = {

    AuthLoginPage.loginAsAgentUser(
      "/manage-isas",
      UUID.randomUUID().toString,
      "HMRC-AS-AGENT",
      "AgentReferenceNumber",
      "TARN0000001",
      "HMRC-DISA-ORG",
      "ZREF",
      "Z0101",
      "disa-auth",
      "HMRC-DISA-ORG",
      "ZREF",
      "Z0102",
      "disa-auth"
    )

    // Verify agent client search page
    AgentClientSearchPage.verifyPageTitle(
      AgentClientSearchPage.pageTitle,
      AgentClientSearchPage.pageUrl
    ) shouldBe true

    // Search for the requested client
    AgentClientSearchPage.enterText("zReference", zReference)
    AgentClientSearchPage.clickSaveAndContinue()

    // Verify client confirmation page
    AgentConfirmClientPage.verifyPageTitle(
      AgentConfirmClientPage.pageTitle,
      AgentConfirmClientPage.pageUrl
    ) shouldBe true

    // Verify client organization details
    if (zReference == "Z0101") {
      AgentConfirmClientPage.verifyClientDetails(
        AgentConfirmClientPage.clientsOrganisationNameTitleLocator,
        AgentConfirmClientPage.clientsOrganisationNameValueLocator,
        AgentConfirmClientPage.clients1OrganisationNameTitle,
        AgentConfirmClientPage.clients1OrganisationNameValue
      ) shouldBe true

      AgentConfirmClientPage.verifyClientDetails(
        AgentConfirmClientPage.clientsZrefTitleLocator,
        AgentConfirmClientPage.clientsZrefValueLocator,
        AgentConfirmClientPage.clients1ZrefTitle,
        AgentConfirmClientPage.clients1ZrefValue
      ) shouldBe true
    }
    AgentConfirmClientPage.clickConfirmAndContinue()

    // Verify selected client details page
    if (zReference == "Z0101") {
      AgentFirstClientPage.verifyZrefNumber(
        AgentFirstClientPage.firstClientZrefNumberLocator,
        s"Z-reference number: $zReference"
      ) shouldBe true

    } else if (zReference == "Z0102") {
      AgentSecondClientPage.verifyZrefNumber(
        AgentSecondClientPage.secondClientZrefNumberLocator,
        s"Z-reference number: $zReference"
      ) shouldBe true

    } else {
      fail(s"Unsupported Z-reference number: $zReference")
    }
  }
}
