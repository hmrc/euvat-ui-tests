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

import org.openqa.selenium.By
import uk.gov.hmrc.selenium.webdriver.Driver

trait LanguageToggleHelper {

  private def clickIfPresent(partialText: String): Boolean = {
    val driver = Driver.instance
    val links  = driver.findElements(By.partialLinkText(partialText))

    println(
      s"[DEBUG] Language toggle search | partialText='$partialText' | matches=${links
          .size()} | title='${driver.getTitle}' | url='${driver.getCurrentUrl}'"
    )

    if (!links.isEmpty) {
      links.get(0).click()
      Thread.sleep(1000)
      println(
        s"[DEBUG] Clicked language toggle '$partialText' | title='${driver.getTitle}' | url='${driver.getCurrentUrl}'"
      )
      true
    } else {
      false
    }
  }

  def switchToWelshIfNeeded(): Unit = {
    val driver  = Driver.instance
    val clicked = clickIfPresent("CYM")
    println(
      s"[DEBUG] switchToWelshIfNeeded | clicked=$clicked | finalTitle='${driver.getTitle}' | finalUrl='${driver.getCurrentUrl}'"
    )
  }

  def switchToEnglishIfNeeded(): Unit = {
    val driver  = Driver.instance
    val clicked = clickIfPresent("ENG")
    println(
      s"[DEBUG] switchToEnglishIfNeeded | clicked=$clicked | finalTitle='${driver.getTitle}' | finalUrl='${driver.getCurrentUrl}'"
    )
  }
}
