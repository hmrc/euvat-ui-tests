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

package uk.gov.hmrc.ui.pages.supportingDocuments

import org.openqa.selenium.By
import uk.gov.hmrc.ui.pages.BasePage

object UploadedFiles extends BasePage {

  override def pageUrl: String = "supporting-documents/uploaded-files"

  override def pageTitle: String = "Your uploaded files - EU VAT - GOV.UK"

  val uploadAFileCTA: By = By.cssSelector(".govuk-button--secondary")

  def clickUploadFileCTA(): this.type = {
    clickBy(uploadAFileCTA)
    this
  }

  def clickRemoveLink(itemText: String): this.type = {
    val xpath =
      s"""//table//tbody//th[normalize-space(.)="invoice.pdf"]/following-sibling::td//a[contains(text(),"Remove")]"""

    clickLinkByXpath(xpath)
    this
  }

}
