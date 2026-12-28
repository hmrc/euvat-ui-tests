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

import org.apache.poi.xssf.usermodel.XSSFWorkbook
import uk.gov.hmrc.ui.utils.welsh.WelshVerificationResult

import java.io.FileOutputStream
import java.nio.file.{Files, Path, Paths}

object WelshVerificationExcelWriter {

  def write(
    results: List[WelshVerificationResult],
    fileName: String = "welsh-verification-report.xlsx",
    outputDir: String = "target/test-reports"
  ): Path = {
    val workbook = new XSSFWorkbook()
    val sheet    = workbook.createSheet("Welsh Report")

    val header = sheet.createRow(0)
    header.createCell(0).setCellValue("Sheet")
    header.createCell(1).setCellValue("Key")
    header.createCell(2).setCellValue("Expected")
    header.createCell(3).setCellValue("Actual")
    header.createCell(4).setCellValue("Status")
    header.createCell(5).setCellValue("Notes")
    header.createCell(6).setCellValue("Screenshot Path")

    results.zipWithIndex.foreach { case (result, index) =>
      val row = sheet.createRow(index + 1)
      row.createCell(0).setCellValue(result.sheetName)
      row.createCell(1).setCellValue(result.key)
      row.createCell(2).setCellValue(result.expected)
      row.createCell(3).setCellValue(result.actual)
      row.createCell(4).setCellValue(result.status)
      row.createCell(5).setCellValue(result.notes)
      row.createCell(6).setCellValue(result.screenshotPath)
    }

    (0 to 6).foreach(sheet.autoSizeColumn)

    val dir = Paths.get(outputDir)
    Files.createDirectories(dir)

    val outputPath = dir.resolve(fileName)
    val fos        = new FileOutputStream(outputPath.toFile)

    try workbook.write(fos)
    finally {
      fos.close()
      workbook.close()
    }

    outputPath
  }
}
