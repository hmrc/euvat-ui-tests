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

package uk.gov.hmrc.ui.utils.welsh

import org.openqa.selenium.{By, NoSuchElementException}
import uk.gov.hmrc.ui.pages.BasePage
import uk.gov.hmrc.ui.utils.welsh.{WelshScreenshotHelper, WelshVerificationReport, WelshVerificationResult}

import scala.jdk.CollectionConverters.*
import scala.util.control.NonFatal

object WelshPageVerifier {

  def normalize(s: String): String =
    Option(s)
      .getOrElse("")
      .replace('\u00A0', ' ')
      .replace('\u2019', '\'')
      .replace('\u2018', '\'')
      .replace('\u201B', '\'')
      .replace('\u2032', '\'')
      .replace('\u201C', '"')
      .replace('\u201D', '"')
      .replaceAll("\\s+", " ")
      .trim

  def stripErrorPrefix(title: String): String =
    Option(title)
      .getOrElse("")
      .replaceFirst("""^\s*(Gwall:|Error:)\s*""", "")
      .trim

  def stripErrorMessagePrefix(text: String): String =
    normalize(
      Option(text)
        .getOrElse("")
        .replaceFirst("""^\s*(Error:|Gwall:)\s*""", "")
    )

  def verify(sheetName: String, page: BasePage, screenshotFileName: Option[String] = None): Unit = {
    val data = WelshExcelReader.readSheet(sheetName)
    verifyMessages(sheetName, page, data, data.messages, screenshotFileName, includePageChrome = true)
  }

  def verifyOnly(
    sheetName: String,
    page: BasePage,
    keysToCheck: Set[String],
    screenshotFileName: Option[String] = None,
    includePageChrome: Boolean = false
  ): Unit = {
    val data     = WelshExcelReader.readSheet(sheetName)
    val filtered = data.messages.filter(msg => keysToCheck.contains(msg.key))
    verifyMessages(sheetName, page, data, filtered, screenshotFileName, includePageChrome)
  }

  def verifyByPrefix(
    sheetName: String,
    page: BasePage,
    prefixes: Seq[String],
    screenshotFileName: Option[String] = None,
    includePageChrome: Boolean = false
  ): Unit = {
    val data     = WelshExcelReader.readSheet(sheetName)
    val filtered = data.messages.filter(msg => prefixes.exists(prefix => msg.key.startsWith(prefix)))
    verifyMessages(sheetName, page, data, filtered, screenshotFileName, includePageChrome)
  }

  private def verifyMessages(
    sheetName: String,
    page: BasePage,
    data: WelshPageData,
    messagesToCheck: Seq[WelshMessage],
    screenshotFileName: Option[String],
    includePageChrome: Boolean
  ): Unit = {
    val screenshotPath =
      WelshScreenshotHelper.capture(
        screenshotFileName.getOrElse(s"${sheetName}_welsh.png")
      )

    if (data.pageTitle.isEmpty && data.pageHeading.isEmpty && messagesToCheck.isEmpty) {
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

    if (includePageChrome) {
      verifyPageTitle(sheetName, page, data.pageTitle, screenshotPath)
      verifyPageHeading(sheetName, page, data.pageHeading, screenshotPath)
    }

    messagesToCheck.foreach { msg =>
      val expected = normalize(msg.expectedWelsh)

      if (expected.nonEmpty) {
        val actual = safeNormalizeTextFor(msg.key, expected, page)

        val (status, notes) =
          if (actual.startsWith("[ERROR]")) ("MISSING", actual)
          else if (actual.isEmpty)
            ("MISSING", s"Rendered Welsh content is empty on page for key=${msg.key}, sheet=$sheetName")
          else if (actual == expected) ("PASS", "")
          else ("FAIL", "Translation mismatch")

        addResult(sheetName, msg.key, expected, actual, status, notes, screenshotPath)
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
  ): Unit =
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

  private def safeNormalize(getValue: () => String): String =
    try normalize(getValue())
    catch {
      case NonFatal(e) =>
        s"[ERROR] ${e.getClass.getSimpleName}: ${Option(e.getMessage).getOrElse("No message")}"
    }

  private def safeNormalizeTextFor(key: String, expected: String, page: BasePage): String =
    try {
      val raw        = textFor(key, expected, page)
      val normalized = normalize(raw)
      if (key.contains(".error.")) stripErrorMessagePrefix(normalized) else normalized
    } catch {
      case NonFatal(e) =>
        s"[ERROR] ${e.getClass.getSimpleName}: ${Option(e.getMessage).getOrElse("No message")}"
    }

  private def textFor(key: String, expected: String, page: BasePage): String = key match {

    case "site.back" | "ite.back" =>
      page.waitForVisibilityOfElement(By.cssSelector("a.govuk-back-link")).getText

    case k if k == "claim.caption" || k == "claim.caption.add" || k.contains(".caption.") =>
      findMatchingVisibleText(
        page,
        Seq(
          By.cssSelector(".govuk-caption-l"),
          By.cssSelector(".govuk-caption-m"),
          By.cssSelector(".govuk-caption-xl")
        ),
        expected
      )

    case "error.summary.title" =>
      page.waitForVisibilityOfElement(By.cssSelector(".govuk-error-summary__title")).getText

    case k if k.contains(".error.summary.title") =>
      page.waitForVisibilityOfElement(By.cssSelector(".govuk-error-summary__title")).getText

    case k if k.endsWith(".title") && !k.contains(".error.") && k != "error.summary.title" =>
      if (expected.contains("GOV.UK")) stripErrorPrefix(page.getPageTitle)
      else page.waitForVisibilityOfElement(By.cssSelector("h1")).getText

    case "refundPeriod.rules.heading" =>
      findMatchingVisibleText(
        page,
        Seq(
          By.cssSelector("main p"),
          By.cssSelector(".govuk-body"),
          By.cssSelector(".govuk-body-m"),
          By.cssSelector(".govuk-body-l")
        ),
        expected
      )

    case k if k.endsWith(".heading") && !k.contains(".error.") =>
      findMatchingVisibleText(
        page,
        Seq(
          By.cssSelector("h1"),
          By.cssSelector("h2"),
          By.cssSelector("legend"),
          By.cssSelector(".govuk-fieldset__legend")
        ),
        expected
      )

    case k if k.endsWith(".hint") || k.endsWith(".hintHtml") =>
      findMatchingVisibleText(
        page,
        Seq(
          By.cssSelector(".govuk-hint"),
          By.cssSelector("[class*='hint']"),
          By.cssSelector("main p"),
          By.cssSelector(".govuk-body"),
          By.cssSelector(".govuk-body-m"),
          By.cssSelector(".govuk-body-l")
        ),
        expected
      )

    case "site.continue" =>
      findMatchingVisibleText(
        page,
        Seq(
          By.cssSelector(".govuk-button"),
          By.cssSelector("button"),
          By.cssSelector("input[type='submit']")
        ),
        expected
      )

    case "site.yes" =>
      findByExactText(page, Seq(expected, "Iawn", "Yes"))

    case "site.no" =>
      findByExactText(page, Seq(expected, "Na", "No"))

    case "site.change" =>
      findExactLinkText(page, expected)

    case "site.remove" =>
      findExactLinkText(page, expected)

    case "site.view" =>
      findExactLinkText(page, expected)

    case k
        if k.endsWith(".label") || k.endsWith(".legend") || k
          .endsWith(".checkYourAnswersLabel") || k.endsWith(".subLabel") =>
      findMatchingVisibleText(
        page,
        Seq(
          By.cssSelector("label"),
          By.cssSelector("legend"),
          By.cssSelector(".govuk-label"),
          By.cssSelector(".govuk-fieldset__legend"),
          By.cssSelector(".govuk-summary-list__key"),
          By.cssSelector("dt"),
          By.cssSelector("h2")
        ),
        expected
      )

    case k if k.endsWith(".hidden") =>
      findMatchingVisibleText(
        page,
        Seq(
          By.cssSelector(".govuk-visually-hidden"),
          By.cssSelector(".govuk-summary-list__actions .govuk-visually-hidden")
        ),
        expected
      )

    case k
        if k.endsWith(".p") || k.endsWith(".paragraph") || k.contains(".rule.") || k
          .contains(".lead") || k.contains(".insetText") =>
      findMatchingVisibleText(
        page,
        Seq(
          By.cssSelector("main p"),
          By.cssSelector(".govuk-body"),
          By.cssSelector(".govuk-body-m"),
          By.cssSelector(".govuk-body-l"),
          By.cssSelector(".govuk-inset-text"),
          By.cssSelector("li"),
          By.cssSelector(".govuk-summary-list__value"),
          By.cssSelector("dd")
        ),
        expected
      )

    case k if k.contains(".error.summary.") || k.endsWith(".error.summary") =>
      errorSummaryTextForIndexedKey(k, expected, page)

    case k if k.contains(".error.") =>
      fieldErrorTextForKey(k, expected, page)

    case "taskListDashboard.listItem1" =>
      taskListTextByExpected(page, expected)

    case "taskListDashboard.listItem2" =>
      taskListTextByExpected(page, expected)

    case "taskListDashboard.listItem3" =>
      taskListTextByExpected(page, expected)

    case "taskListDashboard.listItem4" =>
      taskListTextByExpected(page, expected)

    case "taskListDashboard.listItem5" =>
      taskListTextByExpected(page, expected)

    case "taskListDashboard.status1" =>
      taskListTextByExpected(page, expected)

    case "taskListDashboard.status2" =>
      taskListTextByExpected(page, expected)

    case "taskListDashboard.status3" =>
      taskListTextByExpected(page, expected)

    case "taskListDashboard.dashboardLink" =>
      findMatchingVisibleText(page, Seq(By.cssSelector("a")), expected)
    case _                                 =>
      findMatchingVisibleText(
        page,
        Seq(
          By.cssSelector("h1"),
          By.cssSelector("h2"),
          By.cssSelector("p"),
          By.cssSelector("label"),
          By.cssSelector("legend"),
          By.cssSelector("li"),
          By.cssSelector("a"),
          By.cssSelector("dt"),
          By.cssSelector("dd"),
          By.cssSelector(".govuk-inset-text"),
          By.cssSelector(".govuk-hint"),
          By.cssSelector(".govuk-caption-l"),
          By.cssSelector(".govuk-caption-m"),
          By.cssSelector(".govuk-button")
        ),
        expected
      )
  }

  private def findExactLinkText(page: BasePage, expected: String): String = {
    val normalizedExpected = normalize(expected)

    page.driver
      .findElements(By.cssSelector("a"))
      .asScala
      .toList
      .filter(_.isDisplayed)
      .map(_.getText)
      .map(normalize)
      .find(_ == normalizedExpected)
      .getOrElse {
        throw new NoSuchElementException(s"No visible link text found matching exactly: $expected")
      }
  }

  private def errorSummaryTextForIndexedKey(key: String, expected: String, page: BasePage): String = {
    val summaryItems = page.driver
      .findElements(By.cssSelector(".govuk-error-summary__list a, .govuk-error-summary__list li"))
      .asScala
      .toList
      .filter(_.isDisplayed)
      .map(_.getText)
      .map(stripErrorMessagePrefix)
      .filter(_.nonEmpty)

    val expectedNormalized = normalize(expected)

    trailingNumber(key)
      .flatMap(n => summaryItems.lift(n - 1))
      .orElse(summaryItems.find(_ == expectedNormalized))
      .orElse(summaryItems.find(_.contains(expectedNormalized)))
      .getOrElse(throw new NoSuchElementException(s"No error summary item found for key: $key"))
  }

  private def fieldErrorTextForKey(key: String, expected: String, page: BasePage): String = {
    val fieldId = extractFieldIdFromErrorKey(key)

    fieldId
      .flatMap(findFieldSpecificError(_, page))
      .orElse(fieldId.flatMap(findErrorSummaryLinkForField(_, page)))
      .orElse(fieldId.flatMap(findAnyMatchingErrorByFieldIdToken(_, page)))
      .orElse(findMatchingErrorMessageByText(page, expected))
      .orElse(findVisibleTextAnywhere(page, expected))
      .map(stripErrorMessagePrefix)
      .getOrElse(throw new NoSuchElementException(s"No field-specific error found for key: $key"))
  }

  private def findMatchingErrorMessageByText(page: BasePage, expected: String): Option[String] = {
    val normalizedExpected = normalize(expected)

    page.driver
      .findElements(By.cssSelector(".govuk-error-message, .govuk-error-summary__list a, .govuk-error-summary__list li"))
      .asScala
      .toList
      .filter(_.isDisplayed)
      .map(_.getText)
      .map(stripErrorMessagePrefix)
      .find(t => t == normalizedExpected || t.contains(normalizedExpected))
  }

  private def extractFieldIdFromErrorKey(key: String): Option[String] = {
    val errorIndex = key.indexOf(".error.")
    if (errorIndex <= 0) None
    else Some(key.substring(0, errorIndex).split('.').last.trim)
  }

  private def findFieldSpecificError(fieldId: String, page: BasePage): Option[String] = {
    val selectors = Seq(
      s"#${cssEscape(fieldId)}-error",
      s"[id='$fieldId-error']",
      s"[data-for='$fieldId'] .govuk-error-message",
      s".govuk-form-group--error [id='$fieldId-error']"
    )

    selectors.view.flatMap(selector => findVisibleText(page, By.cssSelector(selector))).headOption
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
    val tokens = Seq(fieldId, fieldId.replace("-", "_"), fieldId.replace("_", "-")).distinct.filter(_.nonEmpty)

    val allErrors = page.driver
      .findElements(By.cssSelector(".govuk-error-message"))
      .asScala
      .toList
      .map(e => Option(e.getAttribute("id")).getOrElse("") -> stripErrorMessagePrefix(e.getText))

    allErrors.collectFirst {
      case (id, text) if text.nonEmpty && tokens.exists(t => id.contains(t)) => text
    }
  }

  private def findVisibleText(page: BasePage, by: By): Option[String] =
    page.driver
      .findElements(by)
      .asScala
      .toList
      .find(_.isDisplayed)
      .map(_.getText)
      .map(normalize)
      .filter(_.nonEmpty)

  private def findByExactText(page: BasePage, texts: Seq[String]): String =
    texts.view
      .flatMap { text =>
        val normalizedText = normalize(text)
        page.driver
          .findElements(By.cssSelector("main *"))
          .asScala
          .toSeq
          .filter(_.isDisplayed)
          .map(_.getText)
          .find(t => normalize(t) == normalizedText)
      }
      .headOption
      .getOrElse(throw new NoSuchElementException(s"No element found with text in: ${texts.mkString(", ")}"))

  private def findMatchingVisibleText(page: BasePage, bys: Seq[By], expected: String): String = {
    val normalizedExpected = normalize(expected)

    bys.view
      .flatMap(by => page.driver.findElements(by).asScala.toSeq)
      .filter(_.isDisplayed)
      .map(_.getText)
      .map(normalize)
      .find(_ == normalizedExpected)
      .orElse {
        bys.view
          .flatMap(by => page.driver.findElements(by).asScala.toSeq)
          .filter(_.isDisplayed)
          .map(_.getText)
          .map(normalize)
          .find(_.contains(normalizedExpected))
      }
      .getOrElse(throw new NoSuchElementException(s"No visible text found matching: $expected"))
  }

  private def findVisibleTextAnywhere(page: BasePage, expected: String): Option[String] = {
    val normalizedExpected = normalize(expected)

    page.driver
      .findElements(By.cssSelector("main *"))
      .asScala
      .toList
      .filter(_.isDisplayed)
      .map(_.getText)
      .map(normalize)
      .filter(_.nonEmpty)
      .find(_ == normalizedExpected)
      .orElse {
        page.driver
          .findElements(By.cssSelector("main *"))
          .asScala
          .toList
          .filter(_.isDisplayed)
          .map(_.getText)
          .map(normalize)
          .filter(_.nonEmpty)
          .find(_.contains(normalizedExpected))
      }
  }

  private def trailingNumber(key: String): Option[Int] =
    """(\d+)$""".r.findFirstMatchIn(key).map(_.group(1).toInt)

  private def cssEscape(value: String): String =
    value.replace(":", "\\:").replace(".", "\\.")

  private def taskListTextByExpected(page: BasePage, expected: String): String =
    findMatchingVisibleText(
      page,
      Seq(
        By.cssSelector("li"),
        By.cssSelector("a"),
        By.cssSelector("span"),
        By.cssSelector("strong"),
        By.cssSelector("div")
      ),
      expected
    )
}
