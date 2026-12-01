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

package uk.gov.hmrc.ui.utils

import org.openqa.selenium.{By, NoSuchElementException, WebElement}
import uk.gov.hmrc.ui.pages.BasePage

import scala.jdk.CollectionConverters.*
import scala.util.control.NonFatal

object WelshPageVerifier {

  def normalize(s: String): String =
    Option(s).getOrElse("").replaceAll("\\s+", " ").trim

  def stripErrorPrefix(title: String): String =
    Option(title).getOrElse("").replaceFirst("""^\s*Gwall:\s*""", "").trim

  def verify(sheetName: String, page: BasePage, screenshotFileName: Option[String] = None): Unit = {
    val screenshotPath =
      WelshScreenshotHelper.capture(
        screenshotFileName.getOrElse(s"${sheetName}_welsh.png")
      )

    val data = WelshExcelReader.readSheet(sheetName)

    if (data.pageTitle.isEmpty && data.pageHeading.isEmpty && data.messages.isEmpty) {
      WelshVerificationReport.add(
        WelshVerificationResult(
          sheetName = sheetName,
          key = s"$sheetName.__sheet__",
          expected = "",
          actual = "",
          status = "MISSING",
          notes = s"No Welsh content found in Excel for sheet: $sheetName",
          screenshotPath = screenshotPath
        )
      )
      return
    }

    verifyPageTitle(sheetName, page, data.pageTitle, screenshotPath)
    verifyPageHeading(sheetName, page, data.pageHeading, screenshotPath)

    data.messages.foreach { msg =>
      val expected = normalize(msg.expectedWelsh)

      if (expected.isEmpty) {
        addResult(
          sheetName,
          msg.key,
          "",
          "",
          "MISSING",
          s"Expected Welsh content is empty in Excel for key=${msg.key}, sheet=$sheetName",
          screenshotPath
        )
      } else {
        val actual = safeNormalizeTextFor(msg.key, page)

        val (status, notes) =
          if (actual.startsWith("[ERROR]")) ("MISSING", actual)
          else if (actual.isEmpty) ("MISSING", s"Rendered Welsh content is empty on page for key=${msg.key}, sheet=$sheetName")
          else if (actual == expected) ("PASS", "")
          else ("FAIL", "Translation mismatch")

        addResult(
          sheetName,
          msg.key,
          expected,
          actual,
          status,
          notes,
          screenshotPath
        )
      }
    }
  }

  private def verifyPageTitle(
                               sheetName: String,
                               page: BasePage,
                               expectedTitle: String,
                               screenshotPath: String
                             ): Unit =
    if (expectedTitle.nonEmpty) {
      val expected = normalize(expectedTitle)
      val actual   = safeNormalize(() => stripErrorPrefix(page.getPageTitle))

      val (status, notes) =
        if (actual.startsWith("[ERROR]")) ("MISSING", actual)
        else if (actual == expected) ("PASS", "")
        else ("FAIL", "Page title mismatch")

      addResult(sheetName, s"$sheetName.title", expected, actual, status, notes, screenshotPath)
    }

  private def verifyPageHeading(
                                 sheetName: String,
                                 page: BasePage,
                                 expectedHeading: String,
                                 screenshotPath: String
                               ): Unit =
    if (expectedHeading.nonEmpty) {
      val expected = normalize(expectedHeading)
      val actual   = safeNormalize(() => page.waitForVisibilityOfElement(By.cssSelector("h1")).getText)

      val (status, notes) =
        if (actual.startsWith("[ERROR]")) ("MISSING", actual)
        else if (actual.isEmpty) ("MISSING", s"Rendered page heading is empty for sheet: $sheetName")
        else if (actual == expected) ("PASS", "")
        else ("FAIL", "Page heading mismatch")

      addResult(sheetName, s"$sheetName.heading", expected, actual, status, notes, screenshotPath)
    }

  private def addResult(
                         sheetName: String,
                         key: String,
                         expected: String,
                         actual: String,
                         status: String,
                         notes: String,
                         screenshotPath: String
                       ): Unit = {
    WelshVerificationReport.add(
      WelshVerificationResult(
        sheetName = sheetName,
        key = key,
        expected = expected,
        actual = actual,
        status = status,
        notes = notes,
        screenshotPath = screenshotPath
      )
    )
    println(s"[$status] key=$key | expected='$expected' | actual='$actual' | notes='$notes'")
  }

  private def safeNormalize(getValue: () => String): String =
    try normalize(getValue())
    catch {
      case NonFatal(e) =>
        s"[ERROR] ${e.getClass.getSimpleName}: ${Option(e.getMessage).getOrElse("No message")}"
    }

  private def safeNormalizeTextFor(key: String, page: BasePage): String =
    try normalize(textFor(key, page))
    catch {
      case NonFatal(e) =>
        s"[ERROR] ${e.getClass.getSimpleName}: ${Option(e.getMessage).getOrElse("No message")}"
    }

  private def textFor(key: String, page: BasePage): String = key match {

    case "ite.back" | "site.back" =>
      page.waitForVisibilityOfElement(By.cssSelector("a.govuk-back-link")).getText

    case k if k.contains(".caption.") =>
      page.waitForVisibilityOfElement(By.cssSelector(".govuk-caption-l")).getText

    case k if k.endsWith(".title") && !k.contains(".error.") =>
      page.waitForVisibilityOfElement(By.cssSelector("h1")).getText

    case k if k.endsWith(".heading") && !k.contains(".error.") =>
      page.waitForVisibilityOfElement(By.cssSelector("h1")).getText

    case k if k.endsWith(".hint") =>
      page.waitForVisibilityOfElement(By.cssSelector(".govuk-hint")).getText

    case "site.continue" =>
      page.waitForVisibilityOfElement(By.cssSelector(".govuk-button")).getText

    case "site.yes" =>
      page.waitForVisibilityOfElement(
        By.xpath("//*[normalize-space()='Iawn' or normalize-space()='Yes']")
      ).getText

    case "site.no" =>
      page.waitForVisibilityOfElement(
        By.xpath("//*[normalize-space()='Na' or normalize-space()='No']")
      ).getText

    case "refundingCurrency.euro" =>
      page.waitForVisibilityOfElement(By.cssSelector("label[for='value']")).getText

    case "refundingCurrency.estonianKroon" =>
      page.waitForVisibilityOfElement(
        By.cssSelector("label[for='value_1'], label[for='value-2']")
      ).getText

    case k if k.contains(".error.summary.title") =>
      page.waitForVisibilityOfElement(By.cssSelector(".govuk-error-summary__title")).getText

    case k if k.contains(".error.summary.") =>
      errorSummaryTextForIndexedKey(k, page)

    case k if k.contains(".error.") =>
      fieldErrorTextForKey(k, page)

    case other =>
      throw new IllegalArgumentException(s"Add Welsh locator mapping for key: $other")
  }

  private def errorSummaryTextForIndexedKey(key: String, page: BasePage): String = {
    val summaryItems = page.driver.findElements(
      By.cssSelector(".govuk-error-summary__list a, .govuk-error-summary__list li")
    ).asScala.toList.map(_.getText).map(normalize).filter(_.nonEmpty)

    val index = trailingNumber(key).getOrElse(1) - 1

    summaryItems.lift(index).getOrElse {
      throw new NoSuchElementException(
        s"No error summary item at index ${index + 1} for key: $key. Found ${summaryItems.size} item(s)."
      )
    }
  }

  private def fieldErrorTextForKey(key: String, page: BasePage): String = {
    val fieldId = extractFieldIdFromErrorKey(key).getOrElse {
      throw new IllegalArgumentException(
        s"Could not extract field id from error key: $key. Expected format like supplierName.error.value.required"
      )
    }

    findFieldSpecificError(fieldId, page)
      .orElse(findErrorSummaryLinkForField(fieldId, page))
      .orElse(findAnyMatchingErrorByFieldIdToken(fieldId, page))
      .getOrElse {
        throw new NoSuchElementException(s"No field-specific error found for field id: $fieldId from key: $key")
      }
  }

  private def extractFieldIdFromErrorKey(key: String): Option[String] = {
    val errorIndex = key.indexOf(".error.")
    if (errorIndex <= 0) None
    else {
      val prefix = key.substring(0, errorIndex)
      Some(prefix.split('.').last)
    }
  }

  private def findFieldSpecificError(fieldId: String, page: BasePage): Option[String] = {
    val selectors = Seq(
      s"#${cssEscape(fieldId)}-error",
      s"[id='${fieldId}-error']",
      s"[data-for='${fieldId}'] .govuk-error-message",
      s".govuk-form-group--error [id='${fieldId}-error']"
    )

    selectors.view.flatMap { selector =>
      findVisibleText(page, By.cssSelector(selector))
    }.headOption
  }

  private def findErrorSummaryLinkForField(fieldId: String, page: BasePage): Option[String] = {
    val hrefVariants = Seq(
      s"#$fieldId",
      s"#${fieldId.replace("_", "-")}",
      s"#${fieldId.replace("-", "_")}"
    )

    hrefVariants.view.flatMap { href =>
      findVisibleText(page, By.cssSelector(s".govuk-error-summary__list a[href='$href']"))
    }.headOption
  }

  private def findAnyMatchingErrorByFieldIdToken(fieldId: String, page: BasePage): Option[String] = {
    val tokens = relatedFieldTokens(fieldId)

    val allErrors = page.driver.findElements(By.cssSelector(".govuk-error-message")).asScala.toList
      .map(e => Option(e.getAttribute("id")).getOrElse("") -> normalize(e.getText))

    allErrors.collectFirst {
      case (id, text) if text.nonEmpty && tokens.exists(t => id.contains(t)) => text
    }
  }

  private def relatedFieldTokens(fieldId: String): Seq[String] =
    Seq(
      fieldId,
      fieldId.replace("-", "_"),
      fieldId.replace("_", "-")
    ).distinct.filter(_.nonEmpty)

  private def findVisibleText(page: BasePage, by: By): Option[String] =
    page.driver.findElements(by).asScala.toList
      .find(_.isDisplayed)
      .map(_.getText)
      .map(normalize)
      .filter(_.nonEmpty)

  private def trailingNumber(key: String): Option[Int] =
    """(\d+)$""".r.findFirstMatchIn(key).map(_.group(1).toInt)

  private def cssEscape(value: String): String =
    value.replace(":", "\\:").replace(".", "\\.")

}