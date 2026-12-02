package uk.gov.hmrc.ui.utils

import org.openqa.selenium.By
import uk.gov.hmrc.selenium.webdriver.Driver

trait LanguageToggleHelper {

  private def clickIfPresent(partialText: String): Boolean = {
    val links = Driver.instance.findElements(By.partialLinkText(partialText))
    if (!links.isEmpty) {
      links.get(0).click()
      true
    } else false
  }

  def switchToWelshIfNeeded(): Unit =
    clickIfPresent("CYM")

  def switchToEnglishIfNeeded(): Unit =
    clickIfPresent("ENG")
}