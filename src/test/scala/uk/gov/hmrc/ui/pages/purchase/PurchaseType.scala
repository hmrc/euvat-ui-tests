package uk.gov.hmrc.ui.pages.purchase

import uk.gov.hmrc.ui.pages.BasePage

object PurchaseType extends BasePage {

  override def pageUrl: String = "purchase/category"

  override def pageTitle: String = "Purchase type - EU VAT - GOV.UK"
  def pageTitleWelsh: String = "Math o bryniant - TAW yr UE - GOV.UK"

  val rdoFuel      = "#value_0"
  val rdoTransport = "#value_1"
  val rdoFood      = "#value_2"
  val rdoLuxuries  = "#value_3"
  val rdoOther     = "#value_4"

  def selectPurchaseType(radio: String): this.type = {
    val selector = radio match {
      case "Fuel" | "Tanwydd"                                                                  => rdoFuel
      case "Transport costs" | "Costau teithio"                                                => rdoTransport
      case "Food, drink and restaurant services" | "Bwyd, diod a gwasanaethau bwytai"          => rdoFood
      case "Luxuries, entertainment and hospitality" | "Moethau, adloniant a lletygarwch"      => rdoLuxuries
      case "Other" | "Arall"                                                                   => rdoOther
      case _                                                                                   => throw new IllegalArgumentException(s"Invalid option: $radio")
    }

    radioButton(selector)
    continue()
    this
  }
}