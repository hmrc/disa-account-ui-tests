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

package uk.gov.hmrc.ui.pages

import org.openqa.selenium.support.ui.{ExpectedConditions, FluentWait, Wait, WebDriverWait}
import org.openqa.selenium.{By, NoSuchElementException, StaleElementReferenceException, WebDriver}
import org.scalatest.matchers.should.Matchers
import uk.gov.hmrc.selenium.component.PageObject
import uk.gov.hmrc.selenium.webdriver.Driver
import uk.gov.hmrc.ui.conf.TestConfiguration
import uk.gov.hmrc.ui.pages.AgentFirstClientPage.changeClientLink

import java.time.Duration
import scala.util.Random
import scala.jdk.CollectionConverters.CollectionHasAsScala

trait BasePage extends Matchers with PageObject {

  val pageUrl: String
  val baseUrl: String                         = TestConfiguration.url("disa-account-frontend")
  val signInButtonClassName: By               = By.partialLinkText("Sign in")
  val continueButton: By                      = By.xpath("//*[contains(text(),'Continue')]")
  val signOutButton: By                       = By.xpath("//a[contains(text(),'Sign out')]")
  val pageHeader: By                          = By.xpath("//h1")
  val confirmAndSaveButton: By                = By.xpath("//button[contains(text(),'Confirm and save')]")
  val saveAndContinueButton: By               = By.xpath("//*[contains(text(),'Save and continue')]")
  val confirmAndContinueButton: By            = By.xpath("//*[contains(text(),'Confirm and continue')]")
  val clientsOrganisationNameTitleLocator: By = By.xpath("//dt[normalize-space()='Client’s organisation name']")
  val clientsOrganisationNameValueLocator: By =
    By.xpath("//dt[normalize-space()='Client’s organisation name']/following-sibling::dd[1]")
  val changeClientLinkLocator: By             = By.xpath("//a[normalize-space()='Change client']")
  val clientsZrefTitleLocator: By             = By.xpath("//dt[normalize-space()='Client’s Z-reference number']")
  val clientsZrefValueLocator: By             =
    By.xpath("//dt[normalize-space()='Client’s Z-reference number']/following-sibling::dd[1]")
  val clientZrefInput: By                     = By.id("zReference")
  val confirmAndSaveButtonForOrgDetails: By   =
    By.cssSelector("a.govuk-button[href='/register-for-manage-isas/task-list']")
  val AgreeAndSubmitButton: By                = By.cssSelector(".govuk-button")

  def taskStatusLocator(taskName: String): By =
    By.xpath(s"//li[.//a[normalize-space(text())='$taskName']]//div[contains(@class, 'govuk-task-list__status')]")

  def verifyPageUrl(): Boolean =
    getCurrentUrl == pageUrl

  def verifyPageTitle(pageTitle: String, url: String): Boolean                 = {
    verifyPageLoadedId(url)
    val actualTitle = getTitle
    if (actualTitle != pageTitle) {
      println(s"[Title Mismatch] Expected: '$pageTitle' | Actual: '$actualTitle'")
      false
    } else {
      true
    }
  }
  def verifyClientDetails(
    titleLocator: By,
    valueLocator: By,
    expectedTitle: String,
    expectedValue: String
  ): Boolean = {

    val actualTitle = Driver.instance.findElement(titleLocator).getText.trim
    val actualValue = Driver.instance.findElement(valueLocator).getText.trim

    if (actualTitle != expectedTitle || actualValue != expectedValue) {
      println(
        s"[Client Details Mismatch] Expected: '$expectedTitle' - '$expectedValue' | Actual: '$actualTitle' - '$actualValue'"
      )
      false
    } else {
      true
    }
  }
  def verifyZrefNumber(locator: By, expectedValue: String): Boolean            = {
    val actualText = Driver.instance.findElement(locator).getText.trim

    if (actualText != expectedValue) {
      println(s"[Z-reference Mismatch] Expected: '$expectedValue' | Actual: '$actualText'")
      false
    } else {
      true
    }
  }
  def verifyZrefPrepopulated(expectedValue: String): Boolean                   = {
    val actualValue = Driver.instance.findElement(clientZrefInput).getAttribute("value")
    if (actualValue != expectedValue) {
      println(s"[Z-reference Mismatch] Expected: '$expectedValue' | Actual: '$actualValue'")
      false
    } else {
      true
    }
  }
  def updateZrefNumber(newValue: String): Unit                                 = {
    val zrefInput = Driver.instance.findElement(clientZrefInput)
    zrefInput.clear()
    zrefInput.sendKeys(newValue)
  }
  def verifyPageLoadedWithHeader(pageHeaderText: String, url: String): Boolean = {
    verifyPageLoaded(url)
    val actualHeader = getText(pageHeader)
    if (actualHeader != pageHeaderText) {
      println(s"[Header Mismatch] Expected: '$pageHeaderText' | Actual: '$actualHeader'")
      false
    } else {
      true
    }
  }

  def verifyTaskStatus(taskName: String, expectedStatus: String): Unit = {
    val actualStatus = getText(taskStatusLocator(taskName))
    actualStatus should include(expectedStatus)
  }

  private def fluentWait: Wait[WebDriver] = new FluentWait[WebDriver](Driver.instance)
    .withTimeout(Duration.ofSeconds(2))
    .pollingEvery(Duration.ofMillis(200))

  // PageObject's own wait doesn't ignore NoSuchElementException, so it fails on the first poll instead of waiting
  private def clickWait: Wait[WebDriver] = new FluentWait[WebDriver](Driver.instance)
    .withTimeout(Duration.ofSeconds(5))
    .pollingEvery(Duration.ofMillis(200))
    .ignoring(classOf[NoSuchElementException])

  override protected def click(locator: By): Unit =
    try clickWait.until(ExpectedConditions.presenceOfElementLocated(locator)).click()
    catch {
      // the page navigated between finding and clicking the element, so find it again on the new page
      case _: StaleElementReferenceException =>
        clickWait.until(ExpectedConditions.presenceOfElementLocated(locator)).click()
    }

  def verifyPageLoaded(url: String = this.pageUrl): Unit = fluentWait.until(ExpectedConditions.urlToBe(url))

  def navigateTo(url: String): Unit = {
    Driver.instance.get(url)
    verifyPageLoaded(url)
  }

  def verifyPageLoadedId(url: String = this.pageUrl): Unit = fluentWait.until(ExpectedConditions.urlMatches(url))

  def goTo(page: BasePage): Unit = navigateTo(page.pageUrl)

  def enterText(id: String, textToEnter: String): Unit =
    sendKeys(By.id(id), textToEnter)

  def clickOnByPartialLinkText(partialLinkText: String): Unit =
    click(By.partialLinkText(partialLinkText))

  def clickLinkWithHref(text: String): Unit = {
    val locator = By.xpath(s"//*[contains(@href, '$text')]")
    click(locator)
  }
  def clickSubmit(): Unit                   =
    Driver.instance.findElement(By.id("submit-top")).click()

  def clickRadioButton(text: String): Unit =
    Driver.instance.findElements(By.tagName("label")).asScala.filter(_.getText.trim == text).head.click()

  def isElementPresent(locator: By): Boolean =
    Driver.instance.findElements(locator).size() > 0

  def clickConfirmAndSave(): Unit =
    click(confirmAndSaveButton)

  def clickConfirmAndSaveForCheckOrgDetails(): Unit =
    click(confirmAndSaveButtonForOrgDetails)

  def clickContinue(): Unit =
    click(continueButton)

  def clickSaveAndContinue(): Unit =
    click(saveAndContinueButton)

  def clickConfirmAndContinue(): Unit =
    click(confirmAndContinueButton)

  def clickAgreeSubmit(): Unit =
    click(AgreeAndSubmitButton)

  def signOut(): Unit =
    click(signOutButton)

  def generate7DigitString(): String =
    f"${Random.nextInt(10000000)}%07d"
}
