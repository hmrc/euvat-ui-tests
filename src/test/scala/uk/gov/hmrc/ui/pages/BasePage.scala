/*
 * Copyright 2023 HM Revenue & Customs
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

import com.typesafe.scalalogging.LazyLogging
import driver.BrowserDriver
import org.openqa.selenium.*
import org.openqa.selenium.support.ui.{ExpectedConditions, FluentWait, Wait, WebDriverWait}
import org.scalatest.concurrent.Eventually
import org.scalatest.matchers.must.Matchers
import uk.gov.hmrc.selenium.component.PageObject
import uk.gov.hmrc.selenium.webdriver.Driver
import uk.gov.hmrc.ui.utils.Retry

import java.time.{Duration, LocalDate}
import java.util.function.Function
import scala.concurrent.duration.*
import scala.jdk.CollectionConverters.*

trait BasePage extends PageObject with Eventually with Matchers with LazyLogging with BrowserDriver {

  /** Implicit wait */
  implicit def w: WebDriverWait = new WebDriverWait(driver, Duration.ofSeconds(30))

  logger.info(
    s"Instantiating Browser: ${sys.props.getOrElse("browser", "'browser' System property not set. This is required")}"
  )

  /** Locator values */
  object Locators {
    val btnSubmit = "button.govuk-button[type='submit']"
    val rdoYes    = "#value_0"
    val rdoNo     = "#value_1"
  }

  def pageUrl: String

  def pageTitle: String = throw new NotImplementedError("Static pageTitle not implemented")

  def pageTitle(args: String*): String = throw new NotImplementedError("Dynamic pageTitle not implemented")

  def partialPageTitle: String = throw new NotImplementedError("Static partialPageTitle not implemented")

  /** Wait for visibility of an element */
  def waitForVisibilityOfElement(selector: By): WebElement =
    w.until(ExpectedConditions.visibilityOfElementLocated(selector))

  /** Generic input method */
  def input(selector: By, value: String): Unit = {
    val element = waitForVisibilityOfElement(selector)
    element.clear()
    element.sendKeys(value)
  }

  /** Generic click method */
  override def click(selector: By): Unit =
    clickWithRetry(selector)

  def clickBy(by: By): Unit =
    clickWithRetry(by)

  /** Generic clear method */
  def clear(selector: By): Unit = {
    val element = waitForVisibilityOfElement(selector)
    element.clear()
  }

  /** Specific actions */
  def saveAndContinue(): Unit = clickWithRetry(By.cssSelector(Locators.btnSubmit))

  def continue(): Unit = clickWithRetry(By.cssSelector(Locators.btnSubmit))

  /** Navigation methods */
  def navigateBack(): Unit = {
    driver.navigate().back()
    waitForPage()
  }

  def navigateBackTo(expectedTitle: String): Unit = {
    driver.navigate().back()
    waitForPartialPageTitle(expectedTitle)
  }

  def navigateToPage(url: String): Unit = {
    driver.navigate().to(url)
    logger.info(s"Navigated to: $url")
  }

  def navigateToPageWithRetry(url: String, expectedTitle: String): Unit = {
    val loaded = Retry.eventually(
      timeout = 30.seconds,
      interval = 2.seconds,
      description = s"page [$url] to load with title [$expectedTitle]"
    ) {
      navigateToPage(url)
      getPageTitle == expectedTitle
    }
    assert(
      loaded,
      s"Page did not load correctly. Expected title: $expectedTitle, Actual title: $getPageTitle, Url: $getCurrentUrlInBrowser"
    )
  }

  /** Page validation methods */
  def isCurrentPage: Boolean = pageTitle.startsWith(getPageTitle)

  def isCurrentUrl: Boolean = getCurrentUrlInBrowser.contains(pageUrl)

  def getCurrentUrlInBrowser: String = driver.getCurrentUrl

  def getPageTitle: String = driver.getTitle

  /** Wait for page to load */
  def waitForPage(): Unit = fluentWait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("footer")))

  def fluentWait: Wait[WebDriver] = new FluentWait[WebDriver](Driver.instance)
    .withTimeout(Duration.ofSeconds(120))
    .pollingEvery(Duration.ofMillis(500))
    .ignoring(classOf[NoSuchElementException], classOf[StaleElementReferenceException])

  /** Radio button interaction */
  def radioButton(optionalValue: String): Unit = {
    val by = By.cssSelector(optionalValue)

    fluentWait.until { (d: WebDriver) =>
      d.findElements(by).size() > 0
    }

    val element: WebElement    = driver.findElement(by)
    val ex: JavascriptExecutor = driver.asInstanceOf[JavascriptExecutor]
    ex.executeScript("arguments[0].click()", element)
  }

  /** Checkbox interaction */
  def checkbox(optionalValue: String, shouldSelect: Boolean): Unit = {
    val element: WebElement    = driver.findElement(By.cssSelector(optionalValue))
    val ex: JavascriptExecutor = driver.asInstanceOf[JavascriptExecutor]
    val isChecked: Boolean     = element.isSelected
    if (shouldSelect && !isChecked) {
      ex.executeScript("arguments[0].click()", element)
    } else if (!shouldSelect && isChecked) {
      ex.executeScript("arguments[0].click()", element)
    }
  }

  def clickLinkById(linkId: String): Unit =
    try {
      click(By.id(linkId))
      logger.info(s"Successfully clicked the link with ID: $linkId")
    } catch {
      case e: Exception =>
        logger.info(s"Failed to click the link with ID: $linkId. Error: ${e.getMessage}")
        throw e
    }

  def clickLinkByCSS(linkCSS: String): Unit =
    try {
      click(By.cssSelector(linkCSS))
      logger.info(s"Successfully clicked the link with CSS Selector: $linkCSS")
    } catch {
      case e: Exception =>
        logger.error(s"Failed to click the link with CSS Selector: $linkCSS. Error: ${e.getMessage}")
        throw e
    }

  def clickLinkByText(linkText: String): Unit =
    try {
      click(By.linkText(linkText))
      logger.info(s"Successfully clicked the link with text: $linkText")
    } catch {
      case e: Exception =>
        logger.info(s"Failed to click the link with text: $linkText. Error: ${e.getMessage}")
        throw e
    }

  def clickLinkByPartialText(linkText: String): Unit =
    try {
      click(By.partialLinkText(linkText))
      logger.info(s"Successfully clicked the link with partial text: $linkText")
    } catch {
      case e: Exception =>
        logger.info(s"Failed to click the link with partial text: $linkText. Error: ${e.getMessage}")
        throw e
    }

  def clickLinkByXpath(xpath: String): Unit =
    try {
      click(By.xpath(xpath))
      logger.info(s"Successfully clicked the link with XPath: $xpath")
    } catch {
      case e: Exception =>
        logger.info(s"Failed to click the link with XPath: $xpath. Error: ${e.getMessage}")
        throw e
    }

  def verifyPageTitle(expectedTitle: String): Unit = {
    waitForPageTitle(expectedTitle)

    val actualTitle = getPageTitle
    assert(
      actualTitle == expectedTitle,
      s"Page title mismatch! Expected: $expectedTitle, Actual: $actualTitle, Url: $getCurrentUrlInBrowser"
    )

    logger.info(s"Actual page title is: $actualTitle")
  }

  def verifyDynamicPageTitle(expectedPart1: String, expectedPart2: String): Unit = {
    waitForPage()

    // Null safety check
    require(expectedPart1 != null && expectedPart2 != null, "Expected parts cannot be null")

    // Check both substrings are present
    val containsBoth =
      getPageTitle.contains(expectedPart1) &&
        getPageTitle.contains(expectedPart2)

    // Assert both substrings are found
    assert(
      containsBoth,
      s"Page Title mismatch! Expected parts: '$expectedPart1' and '$expectedPart2', Actual: '$getPageTitle'"
    )

    // Log the actual title
    logger.info(s"Actual page title is: $getPageTitle")
  }

  def verifyPartialPageTitle(expectedTitle: String): Unit = {
    waitForPartialPageTitle(expectedTitle)

    val actualTitle = getPageTitle
    assert(
      actualTitle.endsWith(expectedTitle),
      s"Page title mismatch! Expected to end with: $expectedTitle, Actual: $actualTitle, Url: $getCurrentUrlInBrowser"
    )

    logger.info(s"Actual page title is: $actualTitle")
  }

  def waitForPartialPageTitle(expectedTitle: String): Unit =
    try
      fluentWait.until { (d: WebDriver) =>
        val actualTitle = safe(d.getTitle)
        val actualUrl   = safe(d.getCurrentUrl)

        if (isFallbackErrorPage(actualTitle, actualUrl)) {
          throw new IllegalStateException(
            s"Reached fallback error page while waiting for partial title. Expected ending: $expectedTitle, Actual: $actualTitle, Url: $actualUrl"
          )
        }

        actualTitle.endsWith(expectedTitle)
      }
    catch {
      case e: org.openqa.selenium.TimeoutException =>
        val actualTitle = safe(driver.getTitle)
        val actualUrl   = safe(driver.getCurrentUrl)

        throw new AssertionError(
          s"Timed out waiting for page title to end with. Expected ending: $expectedTitle, Actual: $actualTitle, Url: $actualUrl",
          e
        )
    }

  def waitForPageTitle(expectedTitle: String): Unit =
    try
      fluentWait.until { (d: WebDriver) =>
        val actualTitle = safe(d.getTitle)
        val actualUrl   = safe(d.getCurrentUrl)

        if (isFallbackErrorPage(actualTitle, actualUrl)) {
          throw new IllegalStateException(
            s"Reached fallback error page while waiting for title. Expected: $expectedTitle, Actual: $actualTitle, Url: $actualUrl"
          )
        }

        actualTitle == expectedTitle
      }
    catch {
      case e: org.openqa.selenium.TimeoutException =>
        val actualTitle = safe(driver.getTitle)
        val actualUrl   = safe(driver.getCurrentUrl)

        throw new AssertionError(
          s"Timed out waiting for page title. Expected: $expectedTitle, Actual: $actualTitle, Url: $actualUrl",
          e
        )
    }

  def verifyNotOnErrorPage(): Unit = {
    val actualTitle = safe(driver.getTitle)
    val actualUrl   = safe(driver.getCurrentUrl)

    assert(
      !isFallbackErrorPage(actualTitle, actualUrl),
      s"Unexpected fallback error page detected. Title: $actualTitle, Url: $actualUrl"
    )
  }

  private def isFallbackErrorPage(title: String, url: String): Boolean =
    title.contains("global.error.fallbackClientError4xx.title") ||
      url.contains("/problem-with-service") ||
      url.contains("/page-not-found")

  private def safe(value: String): String =
    Option(value).getOrElse("")

  private def scrollIntoView(element: WebElement): Unit =
    driver
      .asInstanceOf[JavascriptExecutor]
      .executeScript("arguments[0].scrollIntoView({block:'center'});", element)

  protected def clickWithRetry(by: By, timeoutSeconds: Long = 15, maxRetries: Int = 3): Unit = {
    val wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
    wait.pollingEvery(Duration.ofMillis(300))
    wait.ignoring(classOf[StaleElementReferenceException])

    @annotation.tailrec
    def attempt(remaining: Int): Unit =
      try {
        val element = wait.until(ExpectedConditions.elementToBeClickable(by))
        scrollIntoView(element)
        element.click()
      } catch {
        case e @ (_: StaleElementReferenceException | _: TimeoutException | _: ElementClickInterceptedException) =>
          if (remaining > 1) attempt(remaining - 1)
          else throw new RuntimeException(s"Failed to click element: $by after retries", e)
      }

    attempt(maxRetries)
  }

  def clickByXpath(xpath: String): Unit = clickBy(By.xpath(xpath))

  def findByXpath(xpath: String): String = driver.findElement(By.xpath(xpath)).getText

  def clickSignOut(driver: WebDriver): Unit = {
    val signOut = By.linkText("Sign out")

    val wait = new FluentWait[WebDriver](driver)
      .withTimeout(Duration.ofSeconds(10))
      .pollingEvery(Duration.ofMillis(200))
      .ignoring(classOf[StaleElementReferenceException])

    val condition = new Function[WebDriver, Boolean] {
      override def apply(driver: WebDriver): Boolean = {
        val el = driver.findElement(signOut)
        if (el.isDisplayed && el.isEnabled) {
          el.click()
          true
        } else {
          false
        }
      }
    }
    wait.until(condition)
  }

  def pause(seconds: Int): Unit = {
    require(seconds >= 0, "seconds must be >= 0")
    Thread.sleep(seconds * 1000L)
  }

  def normaliseErrorText(text: String): String =
    text.replaceFirst("^Error:\\s*", "").trim

  def errorMessageDisplayed(expectedMessage: String): Unit = {
    val locator = By.cssSelector(".govuk-error-message")

    val found = new FluentWait[WebDriver](driver)
      .withTimeout(Duration.ofSeconds(10))
      .pollingEvery(Duration.ofMillis(200))
      .ignoring(classOf[StaleElementReferenceException])
      .ignoring(classOf[NoSuchElementException])
      .until { (d: WebDriver) =>
        val texts = d.findElements(locator).asScala.map(e => normaliseErrorText(e.getText))
        texts.contains(expectedMessage)
      }

    assert(found, s"Expected error message not found: $expectedMessage")
  }

  def errorSummaryDisplayed(expectedMessage: String): Unit = {
    val locator = By.cssSelector(".govuk-error-summary__list a")

    val found = new FluentWait[WebDriver](driver)
      .withTimeout(Duration.ofSeconds(10))
      .pollingEvery(Duration.ofMillis(200))
      .ignoring(classOf[StaleElementReferenceException])
      .ignoring(classOf[NoSuchElementException])
      .until { (d: WebDriver) =>
        val texts = d.findElements(locator).asScala.map(_.getText.trim)
        texts.contains(expectedMessage)
      }

    assert(found, s"Expected error summary message not found: $expectedMessage")
  }

  def textDisplayed(expectedText: String): Unit = {
    val locator = By.tagName("body")

    val found = new FluentWait[WebDriver](driver)
      .withTimeout(Duration.ofSeconds(10))
      .pollingEvery(Duration.ofMillis(200))
      .ignoring(classOf[StaleElementReferenceException])
      .ignoring(classOf[NoSuchElementException])
      .until { (d: WebDriver) =>
        val bodyText = d.findElement(locator).getText.trim
        bodyText.contains(expectedText.trim)
      }

    assert(found, s"Expected text not found in page body: $expectedText")
  }

  // to use when there are multiple similar text links on the page
  def clickActionLinkByColumn(itemText: String, action: String): this.type = {
    val xpath =
      s"""//div[contains(@class,'govuk-summary-card')]
         |[.//h2[normalize-space(.)="$itemText"]]
         |//div[contains(@class,'summary-card__actions')]
         |//a[text()[normalize-space(.)="$action"]]""".stripMargin
        .replace("\n", "")

    clickLinkByXpath(xpath)
    this
  }

  def clickActionLink(itemText: String, action: String): this.type = {
    val xpath =
      s"""//div[contains(@class,'govuk-summary-list__row')][
         |  .//dt[contains(@class,'govuk-summary-list__key')][normalize-space(.)="$itemText"]
         |]//a[starts-with(normalize-space(.), "$action")]""".stripMargin
        .replace("\n", "")

    clickLinkByXpath(xpath)
    this
  }

  def twoYearsAgoString: String = (currentYear - 2).toString

  def currentYear: Int = LocalDate.now().getYear

  def currentYearString: String = currentYear.toString

  def lastYearString: String = (currentYear - 1).toString

  def nextYearString: String = (currentYear + 1).toString

}
