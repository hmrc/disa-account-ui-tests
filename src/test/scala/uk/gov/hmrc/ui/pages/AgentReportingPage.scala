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
import uk.gov.hmrc.selenium.webdriver.Driver

object AgentReportingPage extends BasePage {
  val pageUrl: String                          = s"$baseUrl/manage-isas"
  val excelTemplateLink: By                    = By.linkText("Download Excel template file")
  val fullReportLink: By                       = By.linkText("download the full report")
  val uploadReportLink: By                     = By.linkText("upload your report")
  val changeClientLink: By                     = By.linkText("Change client")
  def isExcelTemplateAvailable: Boolean        = Driver.instance.findElements(excelTemplateLink).size() > 0
  def isFullReportAvailable: Boolean           = Driver.instance.findElements(fullReportLink).size() > 0
  def isUploadReportAvailable: Boolean         = Driver.instance.findElements(uploadReportLink).size() > 0
  def isChangeClientAvailable: Boolean         = Driver.instance.findElements(changeClientLink).size() > 0
  def downloadExcelTemplate(): Unit            = Driver.instance.findElement(excelTemplateLink).click()
  def downloadFullReport(): Unit               = Driver.instance.findElement(fullReportLink).click()
  def clickChangeClient(): Unit                = Driver.instance.findElement(changeClientLink).click()
  val uploadReportFileInput: By                = By.cssSelector("input[type='file']")
  val submitUploadButton: By                   = By.id("submit") // Replace with the actual button ID
  def clickUploadReport(): Unit                = Driver.instance.findElement(uploadReportLink).click()
  def selectReportFile(filePath: String): Unit = Driver.instance.findElement(uploadReportFileInput).sendKeys(filePath)
  def submitReportUpload(): Unit               = Driver.instance.findElement(submitUploadButton).click()
  
}
