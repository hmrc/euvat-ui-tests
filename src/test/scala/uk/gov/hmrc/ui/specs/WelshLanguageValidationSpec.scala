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

package uk.gov.hmrc.ui.specs

import org.scalatest.*
import org.scalatest.featurespec.AnyFeatureSpec
import org.scalatest.verbs.ShouldVerb
import uk.gov.hmrc.selenium.webdriver.{Browser, Driver, ScreenshotOnFailure}
import uk.gov.hmrc.ui.pages.*
import uk.gov.hmrc.ui.pages.claim.*
import uk.gov.hmrc.ui.pages.purchase.*
import uk.gov.hmrc.ui.tags.WIP
import uk.gov.hmrc.ui.utils.*

class WelshLanguageValidationSpec
    extends AnyFeatureSpec
    with BaseSpec
    with GivenWhenThen
    with ShouldVerb
    with BeforeAndAfterAll
    with BeforeAndAfterEach
    with Browser
    with ScreenshotOnFailure
    with MongoHelper
    with DatabaseHelper {

  override def beforeEach(): Unit = {
    super.beforeEach()
    dropMongoCollections()
    cleanupDatabaseIfNotStub()
  }

  override def beforeAll(): Unit = {
    super.beforeAll()
    WelshVerificationReport.clear()
  }

  override def afterAll(): Unit = {
    val results    = WelshVerificationReport.all
    val reportPath = WelshVerificationExcelWriter.write(results)
    println(s"[INFO] Welsh verification report written to: $reportPath")
    super.afterAll()
    val failures   = results.filter(_.status != "PASS")
    assert(failures.isEmpty, s"Welsh translation issues found. See report: $reportPath")
  }

  Feature("Validate Welsh content - Required content") {

    Scenario("01 - Validate Welsh content", WIP) {
      Given("I login as an organisation")
      AuthorityWizard.login("Organisation", "999900001")
      ClaimAnEUVATRefund.verifyPageTitle(ClaimAnEUVATRefund.pageTitle)
      ClaimAnEUVATRefund.clickLinkByPartialText("CYM")

      WelshPageVerifier.verify("AA1.0", ClaimAnEUVATRefund)
      ClaimAnEUVATRefund.clickLinkByPartialText("ENG")

      When("I start new EUVAT claim")
      ClaimAnEUVATRefund.clickLinkByText("Make a claim for an EU VAT refund")

      MakeEuvatClaim.verifyPageTitle(MakeEuvatClaim.pageTitle)
      MakeEuvatClaim.clickLinkByPartialText("CYM")
//      WelshPageVerifier.verify("RA1.1", MakeEuvatClaim)
      MakeEuvatClaim.clickLinkByPartialText("ENG")

      And("I add claim details")
      MakeEuvatClaim.clickLinkByText("Claim details")

      EUMemberState.verifyPageTitle(EUMemberState.pageTitle)
      EUMemberState.clickLinkByPartialText("CYM")
      EUMemberState.continue()
//      WelshPageVerifier.verify("RA2.1", EUMemberState)
      EUMemberState.clickLinkByPartialText("ENG")
      EUMemberState.selectCountry("Estonia")

      Language.verifyPageTitle(Language.pageTitle)
      Language.clickLinkByPartialText("CYM")
      Language.continue()
      WelshPageVerifier.verify("RA3.0", Language)
      Language.clickLinkByPartialText("ENG")
      Language.selectLanguage("Estonian")

      RefundPeriod.verifyPageTitle(RefundPeriod.pageTitle)
      RefundPeriod.clickLinkByPartialText("CYM")
      RefundPeriod.continue()
      WelshPageVerifier.verify("RA2.2", RefundPeriod)
      RefundPeriod.clickLinkByPartialText("ENG")
      RefundPeriod.submitRefundPeriodUsingDynamicValidYear("01", "03")

      ContactDetails.verifyPageTitle(ContactDetails.pageTitle)
      ContactDetails.clickLinkByPartialText("CYM")
      ContactDetails.continue()
      WelshPageVerifier.verify("RA2.3", ContactDetails)
      ContactDetails.clickLinkByPartialText("ENG")
      ContactDetails.submitContactDetails("Test@test.com", "9876543210")

      AddBusinessActivity.verifyPageTitle(AddBusinessActivity.pageTitle)
      AddBusinessActivity.clickLinkByPartialText("CYM")
      AddBusinessActivity.continue()
//      WelshPageVerifier.verify("RA", AddBusinessActivity)
      AddBusinessActivity.clickLinkByPartialText("ENG")
      AddBusinessActivity.continueAsYes()

      SecondBusinessActivity.verifyPageTitle(SecondBusinessActivity.pageTitle)
      SecondBusinessActivity.clickLinkByPartialText("CYM")
      SecondBusinessActivity.continue()
      //      WelshPageVerifier.verify("RA2.5", SecondBusinessActivity)
      SecondBusinessActivity.clickLinkByPartialText("ENG")
      SecondBusinessActivity.enterSecondBusinessActivityCode("4711")

      AddSecondBusinessActivity.verifyPageTitle(AddSecondBusinessActivity.pageTitle)
      AddSecondBusinessActivity.clickLinkByPartialText("CYM")
      AddSecondBusinessActivity.continue()
      //      WelshPageVerifier.verify("RA1.7", AddSecondBusinessActivity)
      AddSecondBusinessActivity.clickLinkByPartialText("ENG")
      AddSecondBusinessActivity.continueAsYes()

      ThirdBusinessActivity.verifyPageTitle(ThirdBusinessActivity.pageTitle)
      ThirdBusinessActivity.clickLinkByPartialText("CYM")
      ThirdBusinessActivity.continue()
//      WelshPageVerifier.verify("RA2.6", ThirdBusinessActivity)
      ThirdBusinessActivity.clickLinkByPartialText("ENG")
      ThirdBusinessActivity.enterThirdBusinessActivityCode("2534")

      AddThirdBusinessActivity.verifyPageTitle(AddThirdBusinessActivity.pageTitle)
      AddThirdBusinessActivity.clickLinkByPartialText("CYM")
//      WelshPageVerifier.verify("RA1.10", AddThirdBusinessActivity)
      AddThirdBusinessActivity.clickLinkByPartialText("ENG")

      AddThirdBusinessActivity.clickLink("Remove Third SIC code")
      RemoveThirdBusinessActivity.verifyPageTitle(RemoveThirdBusinessActivity.pageTitle)
      RemoveThirdBusinessActivity.clickLinkByPartialText("CYM")
      RemoveThirdBusinessActivity.continue()
//      WelshPageVerifier.verify("RA1.11", RemoveThirdBusinessActivity)
      RemoveThirdBusinessActivity.clickLinkByPartialText("ENG")
      RemoveThirdBusinessActivity.continueAsYes()

      AddSecondBusinessActivity.clickLink("Remove Second SIC code")
      RemoveSecondBusinessActivity.verifyPageTitle(RemoveSecondBusinessActivity.pageTitle)
      RemoveSecondBusinessActivity.clickLinkByPartialText("CYM")
      RemoveSecondBusinessActivity.continue()
      WelshPageVerifier.verify("RA2.7", RemoveSecondBusinessActivity)
      RemoveSecondBusinessActivity.clickLinkByPartialText("ENG")
      RemoveSecondBusinessActivity.continueAsYes()

      AddBusinessActivity.continueAsNo()

      And("I change claim details")
      CheckYourClaimDetails.verifyPageTitle(CheckYourClaimDetails.pageTitle)
      CheckYourClaimDetails.clickLinkByPartialText("CYM")
//      WelshPageVerifier.verify("RA4.0", CheckYourClaimDetails)
      CheckYourClaimDetails.clickLinkByPartialText("ENG")
      CheckYourClaimDetails.saveAndContinue()
      MakeEuvatClaim.verifyPageTitle(MakeEuvatClaim.pageTitle)

      And("I add purchase details")
      MakeEuvatClaim.clickLinkByText("Add a purchase")

      BeforeYouStart.verifyPageTitle(BeforeYouStart.pageTitle)
      BeforeYouStart.clickLinkByPartialText("CYM")
//      WelshPageVerifier.verify("RA2.1", BeforeYouStart)
      BeforeYouStart.clickLinkByPartialText("ENG")
      BeforeYouStart.continue()

      AddPurchaseImport.verifyPageTitle(AddPurchaseImport.pageTitle)
      AddPurchaseImport.clickLinkByPartialText("CYM")
      AddPurchaseImport.continue()
      //      WelshPageVerifier.verify("RA3.1", AddPurchaseImport)
      AddPurchaseImport.clickLinkByPartialText("ENG")
      AddPurchaseImport.selectPurchaseOrImport("Purchase")

      PurchaseType.verifyPageTitle(PurchaseType.pageTitle)
      PurchaseType.clickLinkByPartialText("CYM")
      PurchaseType.continue()
//      WelshPageVerifier.verify("RA2.2", PurchaseType)
      PurchaseType.clickLinkByPartialText("ENG")
      PurchaseType.selectPurchaseType("Food, drink and restaurant services")

      PurchaseSubcodeFood.verifyPageTitle(PurchaseSubcodeFood.pageTitle)
      PurchaseSubcodeFood.clickLinkByPartialText("CYM")
      PurchaseSubcodeFood.continue()
//      WelshPageVerifier.verify("RA2.3", FoodDrink)
      PurchaseSubcodeFood.clickLinkByPartialText("ENG")
      PurchaseSubcodeFood.selectFoodCostType("Food and drink from hotels")

      PurchaseSubcategoryFood.verifyPageTitle(PurchaseSubcategoryFood.pageTitle)
      PurchaseSubcategoryFood.clickLinkByPartialText("CYM")
      PurchaseSubcategoryFood.continue()
//      WelshPageVerifier.verify("RA2.4", WhoFoodDrink)
      PurchaseSubcategoryFood.clickLinkByPartialText("ENG")
      PurchaseSubcategoryFood.selectWhoFoodFor("The taxable person")

      InvoiceType.verifyPageTitle(InvoiceType.pageTitle)
      InvoiceType.clickLinkByPartialText("CYM")
      InvoiceType.continue()
//      WelshPageVerifier.verify("RA2.5", InvoiceType)
      InvoiceType.clickLinkByPartialText("ENG")
      InvoiceType.selectInvoiceType("Standard invoice")

      InvoiceNumber.verifyPageTitle(InvoiceNumber.pageTitle)
      InvoiceNumber.clickLinkByPartialText("CYM")
      InvoiceNumber.continue()
//      WelshPageVerifier.verify("RA2.6", InvoiceNumber)
      InvoiceNumber.clickLinkByPartialText("ENG")
      InvoiceNumber.submitInvoiceNumber("DUP")

      InvoiceDate.verifyPageTitle(InvoiceDate.pageTitle)
      InvoiceDate.clickLinkByPartialText("CYM")
      InvoiceDate.continue()
//      WelshPageVerifier.verify("RA2.7", InvoiceDate)
      InvoiceDate.clickLinkByPartialText("ENG")
      InvoiceDate.submitInvoiceDate("08", "12", "2025")

      SupplierName.verifyPageTitle(SupplierName.pageTitle)
      SupplierName.clickLinkByPartialText("CYM")
      SupplierName.continue()
//      WelshPageVerifier.verify("RA2.8", SupplierName)
      SupplierName.clickLinkByPartialText("ENG")
      SupplierName.submitSupplierName("Test Supplier Name")

      SupplierAddress.verifyPageTitle(SupplierAddress.pageTitle)
      SupplierAddress.clickLinkByPartialText("CYM")
      SupplierAddress.continue()
//      WelshPageVerifier.verify("RA2.9", SupplierAddress)
      SupplierAddress.clickLinkByPartialText("ENG")
      SupplierAddress.submitSupplierAddress("Test address one", "Test address two", "Test address three")

      VATRegistrationNumber.verifyPageTitle(VATRegistrationNumber.pageTitle)
      VATRegistrationNumber.clickLinkByPartialText("CYM")
      VATRegistrationNumber.continue()
//      WelshPageVerifier.verify("RA2.10", VATRegistrationNumber)
      VATRegistrationNumber.clickLinkByPartialText("ENG")
      VATRegistrationNumber.submitVATRegistrationNumber("EE0000000111")

      CheckSupplierVRN.verifyPageTitle(CheckSupplierVRN.pageTitle)
      CheckSupplierVRN.clickLinkByPartialText("CYM")
//      WelshPageVerifier.verify("RA2.10", CheckSupplierVRN)
      CheckSupplierVRN.clickLinkByPartialText("ENG")
      CheckSupplierVRN.continue()

      Currency.verifyPageTitle(Currency.pageTitle)
      Currency.clickLinkByPartialText("CYM")
      Currency.continue()
      WelshPageVerifier.verify("RA3.1", Currency)
      Currency.clickLinkByPartialText("ENG")
      Currency.selectCurrencyType("Euro")

      TotalPurchaseAmount.verifyPageTitle(TotalPurchaseAmount.pageTitle)
      TotalPurchaseAmount.clickLinkByPartialText("CYM")
      TotalPurchaseAmount.continue()
//      WelshPageVerifier.verify("RA3.2", TotalPurchaseAmount)
      TotalPurchaseAmount.clickLinkByPartialText("ENG")
      TotalPurchaseAmount.submitTotalPurchaseAmount("100.01")

      TotalVatPaid.verifyPageTitle(TotalVatPaid.pageTitle)
      TotalVatPaid.clickLinkByPartialText("CYM")
      TotalVatPaid.continue()
//      WelshPageVerifier.verify("RA3.3", TotalVatPaid)
      TotalVatPaid.clickLinkByPartialText("ENG")
      TotalVatPaid.submitTotalVatPaid("200.01")

      CheckVATAmount.verifyPageTitle(CheckVATAmount.pageTitle)
      CheckVATAmount.clickLinkByPartialText("CYM")
      //      WelshPageVerifier.verify("RA3.3", CheckVATAmount)
      CheckVATAmount.clickLinkByPartialText("ENG")
      CheckVATAmount.continue()

      TotalVatClaim.verifyPageTitle(TotalVatClaim.pageTitle)
      TotalVatClaim.clickLinkByPartialText("CYM")
      TotalVatClaim.continue()
//      WelshPageVerifier.verify("RA3.4", TotalVatClaim)
      TotalVatClaim.clickLinkByPartialText("ENG")
      TotalVatClaim.submitTotalVatClaim("300.01")

      CheckVATClaim.verifyPageTitle(CheckVATClaim.pageTitle)
      CheckVATClaim.clickLinkByPartialText("CYM")
      //      WelshPageVerifier.verify("RA3.3", CheckVATClaim)
      CheckVATClaim.clickLinkByPartialText("ENG")
      CheckVATClaim.continue()

      CheckYourPurchaseDetails.verifyPageTitle(CheckYourPurchaseDetails.pageTitle)
      CheckYourPurchaseDetails.clickLinkByPartialText("CYM")
      //      WelshPageVerifier.verify("RA3.3", CheckYourPurchaseDetails)
      CheckYourPurchaseDetails.clickLinkByPartialText("ENG")
      clickSignOut(Driver.instance)
    }

    Scenario("02 - Validate Welsh content for Germany - Required content") {
      Given("I login as an organisation")
      AuthorityWizard.login("Organisation", "999900001")
      ClaimAnEUVATRefund.verifyPageTitle(ClaimAnEUVATRefund.pageTitle)

      When("I start new EUVAT claim")
      ClaimAnEUVATRefund.clickLinkByText("Make a claim for an EU VAT refund")
      MakeEuvatClaim.verifyPageTitle(MakeEuvatClaim.pageTitle)

      And("I add claim details")
      MakeEuvatClaim.clickLinkByText("Claim details")
      EUMemberState.verifyPageTitle(EUMemberState.pageTitle)
      EUMemberState.selectCountry("Germany")
      Language.verifyPageTitle(Language.pageTitle)
      Language.selectLanguage("English")
      RefundPeriod.verifyPageTitle(RefundPeriod.pageTitle)
      RefundPeriod.submitRefundPeriodUsingDynamicValidYear("01", "03")
      ContactDetails.verifyPageTitle(ContactDetails.pageTitle)
      ContactDetails.submitContactDetails("Test@test.com", "9876543210")
      AddBusinessActivity.verifyPageTitle(AddBusinessActivity.pageTitle)
      AddBusinessActivity.continueAsNo()
      CheckYourClaimDetails.verifyPageTitle(CheckYourClaimDetails.pageTitle)
      CheckYourClaimDetails.saveAndContinue()
      MakeEuvatClaim.verifyPageTitle(MakeEuvatClaim.pageTitle)

      And("I add purchase details")
      MakeEuvatClaim.clickLinkByText("Add a purchase")
      BeforeYouStart.verifyPageTitle(BeforeYouStart.pageTitle)
      BeforeYouStart.continue()
      AddPurchaseImport.verifyPageTitle(AddPurchaseImport.pageTitle)
      AddPurchaseImport.selectPurchaseOrImport("Purchase")
      PurchaseType.verifyPageTitle(PurchaseType.pageTitle)
      PurchaseType.selectPurchaseType("Other")
      PurchaseSubcodeOther.verifyPageTitle(PurchaseSubcodeOther.pageTitle)
      PurchaseSubcodeOther.selectSubcategoryOther("None of these - give more details")

      InvoiceItemDescription.verifyPageTitle(InvoiceItemDescription.pageTitle)
      InvoiceItemDescription.clickLinkByPartialText("CYM")
      //      WelshPageVerifier.verify("RA3.3", InvoiceItemDescription)
      InvoiceItemDescription.clickLinkByPartialText("ENG")
      InvoiceItemDescription.submitItemDescription("")

      CheckPurchaseDetails.verifyPageTitle(CheckPurchaseDetails.pageTitle)
      CheckPurchaseDetails.clickLinkByPartialText("CYM")
      //      WelshPageVerifier.verify("RA3.3", CheckPurchaseDetails)
      CheckPurchaseDetails.clickLinkByPartialText("ENG")
      CheckPurchaseDetails.continue()

      InvoiceType.verifyPageTitle(InvoiceType.pageTitle)
      InvoiceType.selectInvoiceType("Simplified invoice")
      InvoiceNumber.verifyPageTitle(InvoiceNumber.pageTitle)
      InvoiceNumber.submitInvoiceNumber("INV-1")
      InvoiceDate.verifyPageTitle(InvoiceDate.pageTitle)
      InvoiceDate.submitInvoiceDate("08", "12", "2025")
      SupplierName.verifyPageTitle(SupplierName.pageTitle)
      SupplierName.submitSupplierName("Test Supplier Name")
      SupplierAddress.verifyPageTitle(SupplierAddress.pageTitle)
      SupplierAddress.submitSupplierAddress("Test address one", "Test address two", "Test address three")

      SupplierTaxNumbers.verifyPageTitle(SupplierTaxNumbers.pageTitle)
      SupplierTaxNumbers.clickLinkByPartialText("CYM")
      SupplierTaxNumbers.continue()
      WelshPageVerifier.verify("RA8.1.1", SupplierTaxNumbers)
      SupplierTaxNumbers.clickLinkByPartialText("ENG")
      SupplierTaxNumbers.selectTaxNumber("Tax ID Number")

      SupplierTaxIDNumber.verifyPageTitle(SupplierTaxIDNumber.pageTitle)
      SupplierTaxIDNumber.clickLinkByPartialText("CYM")
      SupplierTaxIDNumber.continue()
      WelshPageVerifier.verify("RA8.1.2", SupplierTaxIDNumber)
      SupplierTaxIDNumber.clickLinkByPartialText("ENG")
      SupplierTaxIDNumber.submitSupplierTaxID("TID-1")

      CheckSupplierTaxIDNumber.verifyPageTitle(CheckSupplierTaxIDNumber.pageTitle)
      CheckSupplierTaxIDNumber.clickLinkByPartialText("CYM")
//      WelshPageVerifier.verify("RA8.1.2", CheckSupplierTaxIDNumber)
      CheckSupplierTaxIDNumber.clickLinkByPartialText("ENG")
      CheckSupplierTaxIDNumber.continue()
      clickSignOut(Driver.instance)
    }
  }
}
