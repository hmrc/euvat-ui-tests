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

package uk.gov.hmrc.ui.pages.imports

import uk.gov.hmrc.ui.pages.BasePage

object ImportType extends BasePage {

  override def pageUrl: String = "import/category"

  override def pageTitle: String =
    "Which category best describes the item on your import document? - EU VAT - GOV.UK" // whatever the English title is
  def pageTitleWelsh: String     = "Manylion y mewnforio - TAW yr UE - GOV.UK" // use actual Welsh title

  val rdoFuel      = "#value_0"
  val rdoTransport = "#value_1"
  val rdoFood      = "#value_2"
  val rdoLuxuries  = "#value_3"
  val rdoOther     = "#value_4"

  def selectImportType(radio: String): this.type = {
    val selector = radio match {
      case "Fuel" | "Tanwydd"                                                             => rdoFuel
      case "Transport costs" | "Costau teithio"                                           => rdoTransport
      case "Food, drink and restaurant services" | "Bwyd, diod a gwasanaethau bwytai"     => rdoFood
      case "Luxuries, entertainment and hospitality" | "Moethau, adloniant a lletygarwch" => rdoLuxuries
      case "Other" | "Arall"                                                              => rdoOther
      case _                                                                              => throw new IllegalArgumentException(s"Invalid option: $radio")
    }
    radioButton(selector)
    continue()
    this
  }

}
