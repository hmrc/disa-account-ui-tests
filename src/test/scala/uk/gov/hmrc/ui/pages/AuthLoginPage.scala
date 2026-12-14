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

import org.openqa.selenium.By
import uk.gov.hmrc.selenium.webdriver.Driver
import uk.gov.hmrc.ui.conf.TestConfiguration

object AuthLoginPage extends BasePage {
  override val pageUrl: String = TestConfiguration.url("auth-login-stub") + "/gg-sign-in"

  private val redirectionUrlById: By       = By.id("redirectionUrl")
  private val affinityGroupById: By        = By.id("affinityGroupSelect")
  private val authSubmitById: By           = By.id("submit-top")
  private val addDelegatedEnrolmentBtn: By = By.id("js-add-delegated-enrolment")
  private val baseUrl: String              = TestConfiguration.url("disa-account-frontend")

  private def loadPage: this.type = {
    get(pageUrl)
    verifyPageLoaded()
    this
  }

  private def submitAuthPage(): Unit = click(authSubmitById)

  private def submitAuth(redirectionUrl: String): Unit = {
    loadPage
    sendKeys(redirectionUrlById, s"$baseUrl$redirectionUrl")
    selectByVisibleText(affinityGroupById, "Organisation")
    submitAuthPage()
  }

  private def submitAuthWithEnrollmentInfo(
    redirectionUrl: String,
    email: String,
    enrolmentKey: String,
    IdentifierName: String,
    IdentifierValue: String
  ): Unit = {
    loadPage
    sendKeys(redirectionUrlById, s"$baseUrl$redirectionUrl")
    selectByVisibleText(affinityGroupById, "Organisation")
    sendKeys(By.id("email"), email)
    sendKeys(By.id("enrolment[0].name"), enrolmentKey)
    sendKeys(By.id("input-0-0-name"), IdentifierName)
    sendKeys(By.id("input-0-0-value"), IdentifierValue)
    submitAuthPage()
  }

  private def submitAuthWithAgentEnrollmentInfo(
    redirectionUrl: String,
    sessionId: String,
    enrolmentKey: String,
    IdentifierName: String,
    IdentifierValue: String,
    delegatedEnrolmentKey: String,
    delegatedIdentifierName: String,
    delegatedIdentifierValue: String,
    delegatedAuthRule: String,
    delegatedEnrolmentKey1: String,
    delegatedIdentifierName1: String,
    delegatedIdentifierValue1: String,
    delegatedAuthRule1: String
  ): Unit = {
    loadPage
    sendKeys(redirectionUrlById, s"$baseUrl$redirectionUrl")
    selectByVisibleText(affinityGroupById, "Agent")
    sendKeys(By.id("sessionId"), sessionId)
    sendKeys(By.id("enrolment[0].name"), enrolmentKey)
    sendKeys(By.id("input-0-0-name"), IdentifierName)
    sendKeys(By.id("input-0-0-value"), IdentifierValue)
    click(addDelegatedEnrolmentBtn)
    sendKeys(By.id("delegatedEnrolment[0].key"), delegatedEnrolmentKey)
    sendKeys(By.id("input-delegated-0-0-name"), delegatedIdentifierName)
    sendKeys(By.id("input-delegated-0-0-value"), delegatedIdentifierValue)
    sendKeys(By.id("delegatedEnrolment[0].delegatedAuthRule"), delegatedAuthRule)
    click(addDelegatedEnrolmentBtn)
    sendKeys(By.id("delegatedEnrolment[1].key"), delegatedEnrolmentKey1)
    sendKeys(By.id("input-delegated-1-0-name"), delegatedIdentifierName1)
    sendKeys(By.id("input-delegated-1-0-value"), delegatedIdentifierValue1)
    sendKeys(By.id("delegatedEnrolment[1].delegatedAuthRule"), delegatedAuthRule1)
    submitAuthPage()
  }

  private def submitAuthWithGroupId(
    redirectionUrl: String,
    groupId: String
  ): Unit = {
    loadPage
    sendKeys(redirectionUrlById, s"$baseUrl$redirectionUrl")
    selectByVisibleText(affinityGroupById, "Organisation")
    sendKeys(By.id("groupIdentifier"), groupId)
    submitAuthPage()
  }

  def launchAuthPage(redirectionUrl: String): Unit = {
    loadPage
    sendKeys(redirectionUrlById, s"$baseUrl$redirectionUrl")
    selectByVisibleText(affinityGroupById, "Organisation")

  }

  def loginAsAFreshUser(redirectionUrl: String): Unit =
    submitAuth(redirectionUrl)

  def loginAsEnrolledUser(
    redirectionUrl: String,
    email: String,
    enrolmentKey: String,
    IdentifierName: String,
    IdentifierValue: String
  ): Unit =
    submitAuthWithEnrollmentInfo(redirectionUrl, email, enrolmentKey, IdentifierName, IdentifierValue)

  def loginAsAgentUser(
    redirectionUrl: String,
    sessionId: String,
    enrolmentKey: String,
    IdentifierName: String,
    IdentifierValue: String,
    delegatedEnrolmentKey: String,
    delegatedIdentifierName: String,
    delegatedIdentifierValue: String,
    delegatedAuthRule: String,
    delegatedEnrolmentKey1: String,
    delegatedIdentifierName1: String,
    delegatedIdentifierValue1: String,
    delegatedAuthRule1: String
  ): Unit =
    submitAuthWithAgentEnrollmentInfo(
      redirectionUrl,
      sessionId,
      enrolmentKey,
      IdentifierName,
      IdentifierValue,
      delegatedEnrolmentKey,
      delegatedIdentifierName,
      delegatedIdentifierValue,
      delegatedAuthRule,
      delegatedEnrolmentKey1,
      delegatedIdentifierName1,
      delegatedIdentifierValue1,
      delegatedAuthRule1
    )

  def loginAsPendingEnrollmentUser(redirectionUrl: String, groupId: String): Unit =
    submitAuthWithGroupId(redirectionUrl, groupId)

  def enterCredId(credId: String): Unit =
    Driver.instance.findElement(By.id("authorityId")).sendKeys(credId)

}
