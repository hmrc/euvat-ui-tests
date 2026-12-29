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

import org.openqa.selenium.{OutputType, TakesScreenshot}
import uk.gov.hmrc.selenium.webdriver.Driver

import java.nio.file.{Files, Path, Paths, StandardCopyOption}

object WelshScreenshotHelper {

  private val outputDir: Path = Paths.get("target", "screenshots")

  def capture(fileName: String): String = {
    Files.createDirectories(outputDir)

    val safeFileName =
      fileName.replaceAll("""[^\w\-.]""", "_")

    val target = outputDir.resolve(safeFileName).normalize()

    val screenshot =
      Driver.instance.asInstanceOf[TakesScreenshot].getScreenshotAs(OutputType.FILE)

    Files.copy(screenshot.toPath, target, StandardCopyOption.REPLACE_EXISTING)

    target.toString
  }
}
