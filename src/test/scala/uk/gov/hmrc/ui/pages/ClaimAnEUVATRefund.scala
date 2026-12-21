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

import org.openqa.selenium.By

object ClaimAnEUVATRefund extends BasePage {

  override def pageUrl: String = "claim-eu-vat-refund"

  override def pageTitle: String = "Claim an EU VAT refund - EU VAT - GOV.UK"

  val btnStart = "#main-content > div > div > div:nth-child(1) > div > a"

  def start(): Unit = clickWithRetry(By.cssSelector(btnStart))

  def clickClaimActionLink(country: String, reference: String, status: String, action: String): this.type = {
    val xpath =
      s"""//table[contains(@class,'govuk-table')]
         |//tbody/tr[
         |  ./td[1][normalize-space(.)="$country"]
         |  and
         |  ./td[3][normalize-space(.)="$reference"]
         |  and
         |  ./td[4][normalize-space(.)="$status" or .//strong[normalize-space(.)="$status"]]
         |]
         |//td[5]//a[starts-with(normalize-space(.), "$action")]""".stripMargin
        .replace("\n", "")

    clickLinkByXpath(xpath)
    this
  }
}
