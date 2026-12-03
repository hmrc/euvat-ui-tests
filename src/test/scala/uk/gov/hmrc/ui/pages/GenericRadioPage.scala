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

package uk.gov.hmrc.ui.pages

import org.openqa.selenium.{By, JavascriptExecutor, StaleElementReferenceException, WebElement}

import scala.jdk.CollectionConverters.*

class GenericRadioPage(
  override val pageUrl: String,
  override val pageTitle: String
) extends BasePage {

  private val radioLabelsBy = By.cssSelector(".govuk-radios__item label")

  private def fetchLabelsOnce(): Seq[String] =
    driver
      .findElements(radioLabelsBy)
      .asScala
      .map(_.getText.trim)
      .filter(_.nonEmpty)
      .toSeq

  def availableLabels(): Seq[String] = {
    waitForPage()
    var last: Throwable = null
    var attempt         = 0

    while (attempt < 5)
      try return fetchLabelsOnce()
      catch {
        case e: StaleElementReferenceException =>
          last = e
          pause(1)
          attempt += 1
      }

    throw last
  }

  private def clickElementJs(element: WebElement): Unit =
    driver
      .asInstanceOf[JavascriptExecutor]
      .executeScript("arguments[0].click();", element)

  def selectByVisibleLabel(label: String): this.type = {
    waitForPage()

    var last: Throwable = null
    var attempt         = 0

    while (attempt < 5)
      try {
        val labels          = driver.findElements(radioLabelsBy).asScala.toSeq
        val matchedLabelOpt = labels.find(_.getText.trim == label.trim)

        logger.info(
          s"[DEBUG] GenericRadioPage.selectByVisibleLabel | pageUrl='$pageUrl' | expectedLabel='$label' | available=${labels
              .map(_.getText.trim)
              .filter(_.nonEmpty)
              .mkString("[", ", ", "]")}"
        )

        val matchedLabel = matchedLabelOpt.getOrElse {
          throw new IllegalArgumentException(
            s"Label not found on page '$pageUrl': '$label'. Available: ${availableLabels().mkString(", ")}"
          )
        }

        val labelText = matchedLabel.getText.trim
        val forAttr   = Option(matchedLabel.getAttribute("for")).getOrElse("").trim

        logger.info(
          s"[DEBUG] GenericRadioPage.selectByVisibleLabel | matchedLabel='$labelText' | for='$forAttr'"
        )

        if (forAttr.nonEmpty) {
          val input = driver.findElement(By.id(forAttr))
          clickElementJs(input)
          logger.info(
            s"[DEBUG] GenericRadioPage.selectByVisibleLabel | clicked input by id='$forAttr'"
          )
        } else {
          clickElementJs(matchedLabel)
          logger.info(
            s"[DEBUG] GenericRadioPage.selectByVisibleLabel | clicked label directly because no 'for' attribute was present"
          )
        }

        logger.info(
          s"[DEBUG] GenericRadioPage.selectByVisibleLabel | before continue | title='$getPageTitle' | url='$getCurrentUrlInBrowser'"
        )

        continue()

        logger.info(
          s"[DEBUG] GenericRadioPage.selectByVisibleLabel | after continue | title='$getPageTitle' | url='$getCurrentUrlInBrowser'"
        )

        return this
      } catch {
        case e: StaleElementReferenceException =>
          last = e
          logger.info(
            s"[DEBUG] GenericRadioPage.selectByVisibleLabel | stale element retry=${attempt + 1} | label='$label'"
          )
          pause(1)
          attempt += 1

        case e: Throwable =>
          logger.info(
            s"[DEBUG] GenericRadioPage.selectByVisibleLabel | failed retry=${attempt + 1} | label='$label' | error='${e.getMessage}'"
          )
          throw e
      }

    throw last
  }

  def assertLabelsContain(expected: Seq[String]): Unit =
    availableLabels() must contain theSameElementsAs expected

  def assertCurrentPage(): Unit =
    verifyPageTitle(pageTitle)
}
