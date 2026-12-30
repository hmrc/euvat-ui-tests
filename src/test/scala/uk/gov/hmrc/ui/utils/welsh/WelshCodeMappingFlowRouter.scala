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

import uk.gov.hmrc.ui.pages.GenericRadioPage

object WelshCodeMappingFlowRouter {

  sealed trait FlowType {
    def pathSegment: String
    def entrySlug: String
  }

  case object PurchaseFlow extends FlowType {
    override val pathSegment: String = "purchase"
    override val entrySlug: String   = "category"
  }

  case object ImportFlow extends FlowType {
    override val pathSegment: String = "import"
    override val entrySlug: String   = "category"
  }

  private def slug(flowType: FlowType, page: String): String =
    s"${flowType.pathSegment}/$page"

  private def otherTitle(flowType: FlowType): String = flowType match {
    case PurchaseFlow => "Pa gategori arall sy’n disgrifio’r eitem ar eich anfoneb orau? - TAW yr UE - GOV.UK"
    case ImportFlow   => "Pa gategori arall sy’n disgrifio’r eitem orau? - TAW yr UE - GOV.UK"
  }

  // Top-level sub-code pages

  private def fuelUsePage(flowType: FlowType) =
    new GenericRadioPage(
      slug(flowType, "fuel-use"),
      "Ar gyfer beth mae’r tanwydd yn cael ei ddefnyddio? - TAW yr UE - GOV.UK"
    )

  private def transportCostPage(flowType: FlowType) =
    new GenericRadioPage(slug(flowType, "transport-cost"), "Beth yw’r math o gost cludiant? - TAW yr UE - GOV.UK")

  private def foodDrinkPage(flowType: FlowType) =
    new GenericRadioPage(
      slug(flowType, "food-drink-restaurant-cost"),
      "Beth yw’r math o gost bwyd, diod neu fwyty? - TAW yr UE - GOV.UK"
    )

  private def luxuriesPage(flowType: FlowType) =
    new GenericRadioPage(
      slug(flowType, "luxury-entertainment-hospitality-cost"),
      "Beth yw’r math o gost moethusrwydd, adloniant neu letygarwch? - TAW yr UE - GOV.UK"
    )

  private def otherPage(flowType: FlowType) =
    new GenericRadioPage(
      slug(flowType, "other"),
      otherTitle(flowType)
    )

  // Sub-category pages

  private def fuelTypePage(flowType: FlowType) =
    new GenericRadioPage(slug(flowType, "fuel-type"), "Beth yw’r math o danwydd? - TAW yr UE - GOV.UK")

  private def fuelTypeOrVehiclePage(flowType: FlowType) =
    new GenericRadioPage(
      slug(flowType, "fuel-type-or-vehicle"),
      "Beth yw’r math o danwydd neu gerbyd? - TAW yr UE - GOV.UK"
    )

  private def vehicleUsePage(flowType: FlowType) =
    new GenericRadioPage(slug(flowType, "vehicle-use"), "Sut mae’r cerbyd yn cael ei ddefnyddio? - TAW yr UE - GOV.UK")

  private def whatTransportCostPage(flowType: FlowType) =
    new GenericRadioPage(
      slug(flowType, "what-transport-cost"),
      "Pa opsiwn sy’n disgrifio’r gost cludiant hon orau? - TAW yr UE - GOV.UK"
    )

  private def whoFoodDrinkForPage(flowType: FlowType) =
    new GenericRadioPage(slug(flowType, "who-food-drink-for"), "Ar gyfer pwy mae’r bwyd a’r diod? - TAW yr UE - GOV.UK")

  private def publicityPage(flowType: FlowType) =
    new GenericRadioPage(
      slug(flowType, "cost-for-publicity-purposes"),
      "A yw’r gost hon at ddibenion cyhoeddusrwydd? - TAW yr UE - GOV.UK"
    )

  private def propertyPurchaseTypePage(flowType: FlowType) =
    new GenericRadioPage(
      slug(flowType, "property-purchase-type"),
      "Beth yw’r math o bryniant eiddo? - TAW yr UE - GOV.UK"
    )

  private def propertyCostTypePage(flowType: FlowType) =
    new GenericRadioPage(
      slug(flowType, "property-cost-type"),
      "Beth yw’r math o gost eiddo? - TAW yr UE - GOV.UK"
    )

  def entryPageSlug(flowType: FlowType = PurchaseFlow): String =
    s"${flowType.pathSegment}/${flowType.entrySlug}"

  def topLevelPageFor(code: String, flowType: FlowType = PurchaseFlow): GenericRadioPage = code match {
    case "1"  => fuelUsePage(flowType)
    case "3"  => transportCostPage(flowType)
    case "7"  => foodDrinkPage(flowType)
    case "9"  => luxuriesPage(flowType)
    case "10" => otherPage(flowType)
    case x    => throw new IllegalArgumentException(s"No top-level page mapping for code: $x")
  }

  def subCategoryPageFor(code: String, subCode: String, flowType: FlowType = PurchaseFlow): GenericRadioPage =
    (code, subCode) match {
      case ("1", "1") | ("1", "3") | ("1", "10") | ("1", "11") => fuelTypePage(flowType)
      case ("1", "2")                                          => fuelTypeOrVehiclePage(flowType)
      case ("1", "8") | ("1", "9")                             => vehicleUsePage(flowType)

      case ("3", "1") | ("3", "2") | ("3", "3") | ("3", "4") => whatTransportCostPage(flowType)
      case ("3", "5") | ("3", "6") | ("3", "7") | ("3", "8") => vehicleUsePage(flowType)

      case ("7", "1") | ("7", "2") => whoFoodDrinkForPage(flowType)
      case ("9", "3")              => publicityPage(flowType)
      case ("10", "5")             => propertyPurchaseTypePage(flowType)
      case ("10", "17")            => propertyCostTypePage(flowType)

      case x => throw new IllegalArgumentException(s"No subcategory page mapping for: $x")
    }

  def topLevelCategoryLabelFor(code: String): String = code match {
    case "1"  => "Tanwydd"
    case "3"  => "Costau teithio"
    case "7"  => "Bwyd, diod a gwasanaethau bwytai"
    case "9"  => "Moethau, adloniant a lletygarwch"
    case "10" => "Arall"
    case x    => throw new IllegalArgumentException(s"No purchase type label for code: $x")
  }
}
