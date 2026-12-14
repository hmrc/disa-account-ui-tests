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

import uk.gov.hmrc.selenium.webdriver.Driver
import uk.gov.hmrc.ui.pages.*
import uk.gov.hmrc.ui.specs.tags.WIP

import java.util.UUID
import scala.language.postfixOps

class AgentLoginSpec extends BaseSpec {

  Feature("Agent Login features") {

    Scenario("1.Third Party agent login and search for their client z-ref", WIP) {
      Given(" Agent logs in")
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

      Then("Agent client search page is displayed")
      AgentClientSearchPage.verifyPageTitle(
        AgentClientSearchPage.pageTitle,
        AgentClientSearchPage.pageUrl
      ) shouldBe true

      Then("the agent inputs client z-ref number")
      AgentClientSearchPage.enterText("zReference", "Z0101")
      AgentClientSearchPage.clickSaveAndContinue()

      Then("Confirm your first Client Details Page is displayed")
      AgentConfirmClientPage.verifyPageTitle(
        AgentConfirmClientPage.pageTitle,
        AgentConfirmClientPage.pageUrl
      ) shouldBe true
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

      Then("the agent clicks on confirm and continue Button")
      AgentConfirmClientPage.clickConfirmAndContinue()

      Then("Manage Page for first client is displayed")
      Driver.instance
        .findElement(
          AgentFirstClientPage.firstClientZrefNumberLocator
        )
        .getText should include("Z-reference number: Z0101")
      AgentFirstClientPage.clickLinkWithHref("client-search")

      Then("Agent client search page is displayed")
      ManageIsasPage.verifyPageTitle(
        AgentClientSearchPage.pageTitle,
        AgentClientSearchPage.pageUrl
      )                                                    shouldBe true
      AgentFirstClientPage.verifyZrefPrepopulated("Z0101") shouldBe true
      AgentFirstClientPage.updateZrefNumber("Z0102")
      AgentClientSearchPage.clickSaveAndContinue()

      Then("Confirm your second Client Details Page is displayed")
      AgentClientSearchPage.verifyPageTitle(
        AgentConfirmClientPage.pageTitle,
        AgentConfirmClientPage.pageUrl
      ) shouldBe true
      AgentConfirmClientPage.verifyClientDetails(
        AgentConfirmClientPage.clientsOrganisationNameTitleLocator,
        AgentConfirmClientPage.clientsOrganisationNameValueLocator,
        AgentConfirmClientPage.clients2OrganisationNameTitle,
        AgentConfirmClientPage.clients2OrganisationNameValue
      ) shouldBe true
      AgentConfirmClientPage.verifyClientDetails(
        AgentConfirmClientPage.clientsZrefTitleLocator,
        AgentConfirmClientPage.clientsZrefValueLocator,
        AgentConfirmClientPage.clients2ZrefTitle,
        AgentConfirmClientPage.clients2ZrefValue
      ) shouldBe true

      Then("the agent clicks on confirm and continue Button")
      AgentConfirmClientPage.clickConfirmAndContinue()

      Then("Manage Page for second client is displayed")
      AgentSecondClientPage.verifyZrefNumber(
        AgentSecondClientPage.secondClientZrefNumberLocator,
        "Z-reference number: Z0102"
      ) shouldBe true
    }
  }
}
