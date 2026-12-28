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

import org.apache.poi.ss.usermodel.{Cell, Row}
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import uk.gov.hmrc.ui.utils.welsh.{WelshMessage, WelshPageData}

import java.io.InputStream
import scala.collection.mutable.ListBuffer
import scala.jdk.CollectionConverters.*

case class WelshPageData(
  url: String,
  pageTitle: String,
  pageHeading: String,
  messages: Seq[WelshMessage]
)

case class WelshMessage(
  key: String,
  messageType: String,
  expectedWelsh: String
)

object WelshExcelReader {

  def readSheet(sheetName: String, fileName: String = "welsh-data.xlsx"): WelshPageData = {
    val stream: InputStream =
      getClass.getClassLoader.getResourceAsStream(fileName)

    require(stream != null, s"$fileName not found in test resources")

    val workbook = new XSSFWorkbook(stream)

    try {
      val sheet =
        Option(workbook.getSheet(sheetName)).getOrElse {
          workbook
            .sheetIterator()
            .asScala
            .find(s => s.getSheetName.trim.contains(sheetName))
            .orNull
        }

      require(sheet != null, s"Sheet not found: $sheetName")

      val rows = sheet.iterator().asScala.toSeq.map(rowValues)

      val messages = parseMessages(rows)

      val pageTitle =
        messages
          .find(m => isTitleKey(m.key) && looksLikeBrowserTitle(m.expectedWelsh))
          .map(_.expectedWelsh)
          .getOrElse("")

      val pageHeading =
        messages
          .find(m => isTopLevelHeadingKey(m.key))
          .map(_.expectedWelsh)
          .getOrElse("")

      WelshPageData(
        url = "",
        pageTitle = pageTitle,
        pageHeading = pageHeading,
        messages = messages
      )
    } finally {
      workbook.close()
      stream.close()
    }
  }

  private def parseMessages(rows: Seq[Seq[String]]): Seq[WelshMessage] = {
    val out            = ListBuffer.empty[WelshMessage]
    var lastSummaryKey = Option.empty[String]

    rows.foreach { r =>
      val rawKey  = r.headOption.getOrElse("").trim
      val english = r.lift(1).getOrElse("").trim
      val welsh   = r.lift(2).getOrElse("").trim

      val key = normaliseKey(rawKey)

      val lowerKey   = normalize(key)
      val lowerType  = normalize(english)
      val lowerWelsh = normalize(welsh)

      val skip =
        isHeaderRow(rawKey, english, welsh) ||
          lowerKey.contains("languages table") ||
          lowerKey.contains("table below") ||
          lowerKey.contains("components") ||
          lowerKey.startsWith("ba ") ||
          lowerKey.startsWith("when the user tries") ||
          lowerType == "text input" ||
          lowerType == "input field" ||
          lowerWelsh.startsWith("[ user input ]") ||
          lowerWelsh.startsWith("[ dynamically populates") ||
          lowerWelsh.startsWith("[ \"not provided\"") ||
          welsh.isEmpty

      if (!skip) {
        if (key.nonEmpty) {
          out += WelshMessage(key, english, welsh)
          if (key.contains(".error.summary")) lastSummaryKey = Some(key)
          else lastSummaryKey = None
        } else {
          lastSummaryKey.foreach { summaryKey =>
            out += WelshMessage(s"$summaryKey.1", english, welsh)
          }
        }
      }
    }

    out.groupBy(_.key).values.map(_.last).toSeq
  }

  private def isHeaderRow(rawKey: String, english: String, welsh: String): Boolean = {
    val k = normalize(rawKey)
    val e = normalize(english)
    val w = normalize(welsh)

    k == "message label" ||
    (k == "message label" && e == "english content") ||
    (k == "message label" && w == "welsh content tbc") ||
    (k == "message label" && e == "english content" && w == "welsh content tbc")
  }

  private def normaliseKey(raw: String): String =
    Option(raw)
      .getOrElse("")
      .replaceAll("[\\r\\n\"]", "")
      .trim

  private def isTitleKey(key: String): Boolean =
    key.endsWith(".title")

  private def isTopLevelHeadingKey(key: String): Boolean =
    key match {
      case "refundingCountry.heading"  => true
      case "refundingLanguage.heading" => true
      case "refundPeriod.heading"      => true
      case "contactDetails.heading"    => true
      case "taskListDashboard.heading" => true
      case _                           => false
    }

  private def looksLikeBrowserTitle(value: String): Boolean =
    normalize(value).contains("gov.uk")

  private def rowValues(row: Row): Seq[String] = {
    val lastCell = Math.max(row.getLastCellNum.toInt, 0)
    (0 until lastCell).map { i =>
      val cell = row.getCell(i, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL)
      cellValue(cell)
    }
  }

  private def cellValue(cell: Cell): String =
    Option(cell).map(_.toString.trim).getOrElse("")

  private def normalize(value: String): String =
    Option(value).getOrElse("").trim.toLowerCase
}
