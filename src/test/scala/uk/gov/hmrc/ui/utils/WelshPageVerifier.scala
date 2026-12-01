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

import org.openqa.selenium.By
import uk.gov.hmrc.ui.pages.BasePage

import scala.util.control.NonFatal

object WelshPageVerifier {

  def normalize(s: String): String =
    Option(s).getOrElse("").replaceAll("\\s+", " ").trim

  def stripErrorPrefix(title: String): String =
    Option(title).getOrElse("").replaceFirst("""^\s*Gwall:\s*""", "").trim

  def verify(sheetName: String, page: BasePage): Unit = {
    val data = WelshExcelReader.readSheet(sheetName)

    if (data.pageTitle.isEmpty && data.pageHeading.isEmpty && data.messages.isEmpty) {
      WelshVerificationReport.add(
        WelshVerificationResult(
          sheetName = sheetName,
          key = s"$sheetName.__sheet__",
          expected = "",
          actual = "",
          status = "MISSING",
          notes = s"No Welsh content found in Excel for sheet: $sheetName"
        )
      )
      println(s"[WARN] No Welsh content found in Excel for sheet: $sheetName")
      return
    }

    verifyPageTitle(sheetName, page, data.pageTitle)
    verifyPageHeading(sheetName, page, data.pageHeading)

    if (data.messages.isEmpty) {
      WelshVerificationReport.add(
        WelshVerificationResult(
          sheetName = sheetName,
          key = s"$sheetName.__messages__",
          expected = "",
          actual = "",
          status = "MISSING",
          notes = s"No Welsh message rows found in Excel for sheet: $sheetName"
        )
      )
      println(s"[WARN] No Welsh message rows found in Excel for sheet: $sheetName")
      return
    }

    data.messages.foreach { msg =>
      if (!msg.key.contains(".error.")) {
        val expected = normalize(msg.expectedWelsh)

        if (expected.isEmpty) {
          WelshVerificationReport.add(
            WelshVerificationResult(
              sheetName = sheetName,
              key = msg.key,
              expected = "",
              actual = "",
              status = "MISSING",
              notes = s"Expected Welsh content is empty in Excel for key=${msg.key}, sheet=$sheetName"
            )
          )
          println(s"[WARN] Expected Welsh content is empty for key=${msg.key}, sheet=$sheetName")
        } else {
          val actual = safeNormalizeTextFor(msg.key, page)

          val (status, notes) =
            if (actual.startsWith("[ERROR]")) {
              ("MISSING", actual)
            } else if (actual.isEmpty) {
              ("MISSING", s"Rendered Welsh content is empty on page for key=${msg.key}, sheet=$sheetName")
            } else if (actual == expected) {
              ("PASS", "")
            } else {
              ("FAIL", "Translation mismatch")
            }

          WelshVerificationReport.add(
            WelshVerificationResult(
              sheetName = sheetName,
              key = msg.key,
              expected = expected,
              actual = actual,
              status = status,
              notes = notes
            )
          )

          println(s"[$status] key=${msg.key} | expected='$expected' | actual='$actual' | notes='$notes'")
        }
      } else {
        println(s"[INFO] Skipping error key during standard verification: ${msg.key}")
      }
    }

    println(s"[INFO] Welsh verification completed for sheet: $sheetName")
  }

  private def verifyPageTitle(sheetName: String, page: BasePage, expectedTitle: String): Unit =
    if (expectedTitle.nonEmpty) {
      val expected = normalize(expectedTitle)
      val actual   =
        safeNormalize(() => stripErrorPrefix(page.getPageTitle))

      val (status, notes) =
        if (actual.startsWith("[ERROR]")) {
          ("MISSING", actual)
        } else if (actual == expected) {
          ("PASS", "")
        } else {
          ("FAIL", "Page title mismatch")
        }

      WelshVerificationReport.add(
        WelshVerificationResult(
          sheetName = sheetName,
          key = s"$sheetName.title",
          expected = expected,
          actual = actual,
          status = status,
          notes = notes
        )
      )

      println(s"[$status] Title | expected='$expected' | actual='$actual' | notes='$notes'")
    } else {
      println(s"[INFO] No page title found in Excel for sheet: $sheetName")
    }

  private def verifyPageHeading(sheetName: String, page: BasePage, expectedHeading: String): Unit =
    if (expectedHeading.nonEmpty) {
      val expected = normalize(expectedHeading)
      val actual   =
        safeNormalize(() => page.waitForVisibilityOfElement(By.cssSelector("h1")).getText)

      val (status, notes) =
        if (actual.startsWith("[ERROR]")) {
          ("MISSING", actual)
        } else if (actual.isEmpty) {
          ("MISSING", s"Rendered page heading is empty for sheet: $sheetName")
        } else if (actual == expected) {
          ("PASS", "")
        } else {
          ("FAIL", "Page heading mismatch")
        }

      WelshVerificationReport.add(
        WelshVerificationResult(
          sheetName = sheetName,
          key = s"$sheetName.heading",
          expected = expected,
          actual = actual,
          status = status,
          notes = notes
        )
      )

      println(s"[$status] Heading | expected='$expected' | actual='$actual' | notes='$notes'")
    } else {
      println(s"[INFO] No page heading found in Excel for sheet: $sheetName")
    }

  private def safeNormalize(getValue: () => String): String =
    try normalize(getValue())
    catch {
      case NonFatal(e) => s"[ERROR] ${e.getClass.getSimpleName}: ${Option(e.getMessage).getOrElse("No message")}"
    }

  private def safeNormalizeTextFor(key: String, page: BasePage): String =
    try normalize(textFor(key, page))
    catch {
      case NonFatal(e) => s"[ERROR] ${e.getClass.getSimpleName}: ${Option(e.getMessage).getOrElse("No message")}"
    }

  private def textFor(key: String, page: BasePage): String = key match {
    case "ite.back" | "site.back" =>
      page.waitForVisibilityOfElement(By.cssSelector("a.govuk-back-link")).getText

    case k if k.contains(".caption.") =>
      page.waitForVisibilityOfElement(By.cssSelector(".govuk-caption-l")).getText

    case k if k.endsWith(".title") || k.endsWith(".heading") =>
      page.waitForVisibilityOfElement(By.cssSelector("h1")).getText

    case k if k.endsWith(".hint") =>
      page.waitForVisibilityOfElement(By.cssSelector(".govuk-hint")).getText

    case "site.continue" =>
      page.waitForVisibilityOfElement(By.cssSelector(".govuk-button")).getText

    case "site.yes" =>
      page
        .waitForVisibilityOfElement(
          By.xpath("//*[normalize-space()='Iawn' or normalize-space()='Yes']")
        )
        .getText

    case "site.no" =>
      page
        .waitForVisibilityOfElement(
          By.xpath("//*[normalize-space()='Na' or normalize-space()='No']")
        )
        .getText

    case "refundingCurrency.euro" =>
      page.waitForVisibilityOfElement(By.cssSelector("label[for='value']")).getText

    case "refundingCurrency.estonianKroon" =>
      page.waitForVisibilityOfElement(By.cssSelector("label[for='value_1'], label[for='value-2']")).getText

    case other =>
      throw new IllegalArgumentException(s"Add Welsh locator mapping for key: $other")
  }
}
