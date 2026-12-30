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

package uk.gov.hmrc.ui.specs.welsh

import org.apache.poi.ss.usermodel.{CellStyle, FillPatternType, IndexedColors}
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.openqa.selenium.By
import org.scalatest.featurespec.AnyFeatureSpec
import org.scalatest.verbs.ShouldVerb
import org.scalatest.{BeforeAndAfterAll, BeforeAndAfterEach, GivenWhenThen}
import uk.gov.hmrc.selenium.webdriver.{Browser, Driver, ScreenshotOnFailure}
import uk.gov.hmrc.ui.pages.claim.*
import uk.gov.hmrc.ui.pages.purchase.*
import uk.gov.hmrc.ui.pages.{AuthorityWizard, ClaimAnEUVATRefund}
import uk.gov.hmrc.ui.specs.BaseSpec
import uk.gov.hmrc.ui.utils.*
import uk.gov.hmrc.ui.utils.welsh.{CountryCodeMappingWelshReader, LanguageToggleHelper, WelshCodeMappingFlowRouter, WelshMappingRow}

import java.io.{File, FileOutputStream}
import scala.collection.mutable.ListBuffer
import scala.jdk.CollectionConverters.*

final case class WelshPurchaseMappingFailure(
  countryCode: String,
  countryName: String,
  code: String,
  subCode: Option[String],
  expectedPage: String,
  actualPage: String,
  expectedLabels: Seq[String],
  actualLabels: Seq[String],
  message: String
)

class PurchaseCodeMappingWelshSpec
    extends AnyFeatureSpec
    with BaseSpec
    with GivenWhenThen
    with ShouldVerb
    with BeforeAndAfterEach
    with BeforeAndAfterAll
    with Browser
    with MongoHelper
    with ScreenshotOnFailure
    with LanguageToggleHelper {

  override def beforeEach(): Unit = {
    super.beforeEach()
    dropMongoCollections()
  }

  override def afterEach(): Unit = {
    try switchToEnglishIfNeeded()
    catch { case _: Throwable => () }
    super.afterEach()
  }

  private val NoneLabel = "None"
  private val rows      = CountryCodeMappingWelshReader.loadFromResource()
  private val failures  = ListBuffer.empty[WelshPurchaseMappingFailure]

  private def radioLabelsOnPage(): Seq[String] =
    Driver.instance
      .findElements(By.cssSelector(".govuk-radios__item label"))
      .asScala
      .map(_.getText.trim)
      .filter(_.nonEmpty)
      .toSeq

  private def writeXlsxReport(): Unit = {
    val dir = new File("target")
    if (!dir.exists()) dir.mkdirs()

    val file     = new File(dir, "purchase-code-mapping-welsh-failures.xlsx")
    val workbook = new XSSFWorkbook()
    try {
      val sheet = workbook.createSheet("Failures")

      val headerStyle: CellStyle = {
        val style = workbook.createCellStyle()
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex)
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND)
        style
      }

      val wrapStyle: CellStyle = {
        val style = workbook.createCellStyle()
        style.setWrapText(true)
        style
      }

      val headers = Seq(
        "countryCode",
        "countryName",
        "code",
        "subCode",
        "expectedPage",
        "actualPage",
        "message",
        "expectedLabels",
        "actualLabels"
      )

      val headerRow = sheet.createRow(0)
      headers.zipWithIndex.foreach { case (h, i) =>
        val cell = headerRow.createCell(i)
        cell.setCellValue(h)
        cell.setCellStyle(headerStyle)
      }

      failures.zipWithIndex.foreach { case (f, idx) =>
        val row = sheet.createRow(idx + 1)
        row.createCell(0).setCellValue(f.countryCode)
        row.createCell(1).setCellValue(f.countryName)
        row.createCell(2).setCellValue(f.code)
        row.createCell(3).setCellValue(f.subCode.getOrElse(""))
        row.createCell(4).setCellValue(f.expectedPage)
        row.createCell(5).setCellValue(f.actualPage)

        val messageCell = row.createCell(6)
        messageCell.setCellValue(f.message)
        messageCell.setCellStyle(wrapStyle)

        val expectedCell = row.createCell(7)
        expectedCell.setCellValue(f.expectedLabels.mkString(" | "))
        expectedCell.setCellStyle(wrapStyle)

        val actualCell = row.createCell(8)
        actualCell.setCellValue(f.actualLabels.mkString(" | "))
        actualCell.setCellStyle(wrapStyle)
      }

      sheet.createFreezePane(0, 1)
      sheet.setAutoFilter(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, headers.size - 1))
      headers.indices.foreach(sheet.autoSizeColumn)

      val out = new FileOutputStream(file)
      try workbook.write(out)
      finally out.close()
    } finally workbook.close()
  }

  private def topLevelRows(countryCode: String, code: String): Seq[WelshMappingRow] =
    rows.filter(r => r.countryCode == countryCode && r.code == code)

  private def expectedSubCodeLabels(countryCode: String, code: String): Seq[String] =
    topLevelRows(countryCode, code).flatMap(_.subCodeLabel).filter(_.nonEmpty).distinct

  private def expectedSubCategoryLabels(countryCode: String, code: String, subCode: String): Seq[String] =
    rows
      .filter(r => r.countryCode == countryCode && r.code == code && r.subCode.contains(subCode))
      .flatMap(_.subCategoryLabel)
      .filter(_.nonEmpty)
      .distinct

  private def navigateToPurchaseType(countryName: String): Unit = {
    AuthorityWizard.login("Organisation", "999900001")
    ClaimAnEUVATRefund.verifyPageTitle(ClaimAnEUVATRefund.pageTitle)
    ClaimAnEUVATRefund.start()
    MakeEuvatClaim.verifyPageTitle(MakeEuvatClaim.pageTitle)

    MakeEuvatClaim.clickLinkByText("Claim details")
    EUMemberState.verifyPageTitle(EUMemberState.pageTitle)
    EUMemberState.selectCountry(countryName)

    println(
      s"[DEBUG] After country select | title='${Driver.instance.getTitle}' | url='${Driver.instance.getCurrentUrl}'"
    )

    countryName match {
      case "Croatia" | "Czech Republic" =>
        RefundPeriod.waitForPage()
        println(
          s"[DEBUG] Before Welsh toggle on RefundPeriod | title='${Driver.instance.getTitle}' | url='${Driver.instance.getCurrentUrl}'"
        )
        switchToWelshIfNeeded()
        println(
          s"[DEBUG] After Welsh toggle on RefundPeriod | title='${Driver.instance.getTitle}' | url='${Driver.instance.getCurrentUrl}'"
        )
      case _                            =>
        Language.waitForPage()
        println(
          s"[DEBUG] Before Welsh toggle on Language | title='${Driver.instance.getTitle}' | url='${Driver.instance.getCurrentUrl}'"
        )
        switchToWelshIfNeeded()
        println(
          s"[DEBUG] After Welsh toggle on Language | title='${Driver.instance.getTitle}' | url='${Driver.instance.getCurrentUrl}'"
        )
    }

    val purchaseTypeUrl =
      s"http://localhost:18501/file-eu-vat/${WelshCodeMappingFlowRouter.entryPageSlug(WelshCodeMappingFlowRouter.PurchaseFlow)}"

    println(s"[DEBUG] Before navigateToPage(purchase/category) | target='$purchaseTypeUrl'")
    PurchaseType.navigateToPage(purchaseTypeUrl)
    println(
      s"[DEBUG] After navigateToPage(purchase/category) | title='${Driver.instance.getTitle}' | url='${Driver.instance.getCurrentUrl}'"
    )

    println("[DEBUG] Before PurchaseType.waitForPage()")
    PurchaseType.waitForPage()
    println(
      s"[DEBUG] After PurchaseType.waitForPage() | title='${Driver.instance.getTitle}' | url='${Driver.instance.getCurrentUrl}'"
    )

    println(
      s"[DEBUG] Before PurchaseType.verifyPageTitle(pageTitleWelsh='${PurchaseType.pageTitleWelsh}') | actual='${Driver.instance.getTitle}'"
    )
    PurchaseType.verifyPageTitle(PurchaseType.pageTitleWelsh)
    println("[DEBUG] After PurchaseType.verifyPageTitle(pageTitleWelsh)")
  }

  private def possibleRoutingHint(actualLabels: Seq[String]): String =
    if (actualLabels.isEmpty) "\nHint: possible page load/routing issue" else ""

  private def recordFailure(
    countryCode: String,
    countryName: String,
    code: String,
    subCode: Option[String],
    expectedPage: String,
    actualPage: String,
    expectedLabels: Seq[String],
    actualLabels: Seq[String],
    message: String
  ): Unit =
    failures += WelshPurchaseMappingFailure(
      countryCode,
      countryName,
      code,
      subCode,
      expectedPage,
      actualPage,
      expectedLabels.sorted,
      actualLabels.sorted,
      message + possibleRoutingHint(actualLabels)
    )

  Feature("Purchase mapping labels from CountryCodeMappingWelsh.xlsx") {

    rows.map(r => (r.countryCode, r.country)).distinct.foreach { case (countryCode, countryName) =>
      Seq("1", "3", "7", "9", "10").foreach { code =>
        val subLabels = expectedSubCodeLabels(countryCode, code)

        if (subLabels.nonEmpty) {
          Scenario(s"Validate purchase sub code labels for country=$countryCode code=$code") {
            navigateToPurchaseType(countryName)

            val topLevelLabel = WelshCodeMappingFlowRouter.topLevelCategoryLabelFor(code)
            println(
              s"[DEBUG] Before PurchaseType.selectPurchaseType | code='$code' | label='$topLevelLabel' | title='${Driver.instance.getTitle}' | url='${Driver.instance.getCurrentUrl}'"
            )
            println(
              s"[DEBUG] PurchaseType available labels before select = ${radioLabelsOnPage().mkString("[", ", ", "]")}"
            )

            PurchaseType.selectPurchaseType(topLevelLabel)

            println(
              s"[DEBUG] After PurchaseType.selectPurchaseType | title='${Driver.instance.getTitle}' | url='${Driver.instance.getCurrentUrl}'"
            )

            val page = WelshCodeMappingFlowRouter.topLevelPageFor(code, WelshCodeMappingFlowRouter.PurchaseFlow)

            try {
              page.waitForPage()
              page.assertCurrentPage()
              page.assertLabelsContain(subLabels)
            } catch {
              case e: Throwable =>
                val actual =
                  try page.availableLabels()
                  catch { case _: Throwable => Seq.empty[String] }
                recordFailure(
                  countryCode,
                  countryName,
                  code,
                  None,
                  page.pageTitle,
                  page.getPageTitle,
                  subLabels,
                  actual,
                  e.getMessage
                )
                throw e
            }
          }
        }
      }

      val subCodeGroups = rows
        .filter(r =>
          r.countryCode == countryCode &&
            r.subCode.nonEmpty &&
            r.subCodeLabel.nonEmpty &&
            !r.subCode.contains(NoneLabel)
        )
        .groupBy(r => (r.code, r.subCode.get))

      subCodeGroups.foreach { case ((code, subCode), groupedRows) =>
        val expectedLabels = expectedSubCategoryLabels(countryCode, code, subCode)

        if (expectedLabels.nonEmpty) {
          Scenario(s"Validate purchase sub category labels for country=$countryCode code=$code subCode=$subCode") {
            navigateToPurchaseType(countryName)

            val topLevelLabel = WelshCodeMappingFlowRouter.topLevelCategoryLabelFor(code)
            println(
              s"[DEBUG] Before PurchaseType.selectPurchaseType | code='$code' | label='$topLevelLabel' | title='${Driver.instance.getTitle}' | url='${Driver.instance.getCurrentUrl}'"
            )
            println(
              s"[DEBUG] PurchaseType available labels before select = ${radioLabelsOnPage().mkString("[", ", ", "]")}"
            )

            PurchaseType.selectPurchaseType(topLevelLabel)

            println(
              s"[DEBUG] After PurchaseType.selectPurchaseType | title='${Driver.instance.getTitle}' | url='${Driver.instance.getCurrentUrl}'"
            )

            val topPage      = WelshCodeMappingFlowRouter.topLevelPageFor(code, WelshCodeMappingFlowRouter.PurchaseFlow)
            val subCodeLabel = groupedRows.head.subCodeLabel.get

            println(
              s"[DEBUG] Before topPage.selectByVisibleLabel | subCode='$subCode' | label='$subCodeLabel' | available=${topPage.availableLabels().mkString("[", ", ", "]")}"
            )

            topPage.waitForPage()
            topPage.assertCurrentPage()
            topPage.selectByVisibleLabel(subCodeLabel)

            println(
              s"[DEBUG] After topPage.selectByVisibleLabel | title='${Driver.instance.getTitle}' | url='${Driver.instance.getCurrentUrl}'"
            )

            val subPage =
              WelshCodeMappingFlowRouter.subCategoryPageFor(code, subCode, WelshCodeMappingFlowRouter.PurchaseFlow)

            try {
              subPage.waitForPage()
              subPage.assertCurrentPage()
              subPage.assertLabelsContain(expectedLabels)
            } catch {
              case e: Throwable =>
                val actual =
                  try subPage.availableLabels()
                  catch { case _: Throwable => Seq.empty[String] }
                recordFailure(
                  countryCode,
                  countryName,
                  code,
                  Some(subCode),
                  subPage.pageTitle,
                  subPage.getPageTitle,
                  expectedLabels,
                  actual,
                  e.getMessage
                )
                throw e
            }
          }
        }
      }
    }
  }

  override def afterAll(): Unit =
    try
      if (failures.nonEmpty) writeXlsxReport()
    finally super.afterAll()
}
