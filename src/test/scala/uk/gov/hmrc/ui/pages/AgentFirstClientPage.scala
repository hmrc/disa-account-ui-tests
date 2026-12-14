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

package uk.gov.hmrc.ui.pages

import org.openqa.selenium.By
import org.openqa.selenium.support.ui.WebDriverWait

object AgentFirstClientPage extends BasePage {
  val pageUrl: String                       = s"$baseUrl/manage-isas"
  val pageTitle: String                     = "Manage First ISA Manager Ltd ISAs - Manage ISAs - GOV.UK"
  // val firstClientZrefNumberLocator: By      = By.xpath("//*[normalize-space()='Z-reference number: Z0101']")
  val firstClientZrefNumberLocator: By      = By.xpath("//p[contains(normalize-space(text()), 'Z-reference number: Z0101')]")
  val clients1OrganisationNameTitle: String = "Client’s organisation name"
  val clients1OrganisationNameValue: String = "First ISA Manager Ltd"
  val clients1ZrefTitle: String             = "Client’s Z-reference number"
  val clients1ZrefValue: String             = "Z0101"
  val changeClientLink: By                  = By.linkText("Change client")
  def clickChangeClient(): Unit             =
    click(changeClientLink)
}
