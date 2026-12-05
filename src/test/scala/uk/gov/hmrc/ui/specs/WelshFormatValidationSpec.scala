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
import uk.gov.hmrc.ui.flows.*
import uk.gov.hmrc.ui.flows.TestData.*
import uk.gov.hmrc.ui.pages.*
import uk.gov.hmrc.ui.pages.claim.*
import uk.gov.hmrc.ui.pages.purchase.*
import uk.gov.hmrc.ui.tags.*
import uk.gov.hmrc.ui.utils.*

class WelshFormatValidationSpec
    extends AnyFeatureSpec
    with BaseSpec
    with GivenWhenThen
    with ShouldVerb
    with BeforeAndAfterAll
    with BeforeAndAfterEach
    with Browser
    with ScreenshotOnFailure
    with MongoHelper
    with DatabaseHelper
    with ClaimFlows {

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

  Feature("Validate Welsh content - Incorrect format") {

    Scenario("01 - Validate Welsh content", Welsh) {
      Given("I login as an organisation")
      AuthorityWizard.login("Organisation", "999900001")
      ClaimAnEUVATRefund.verifyPageTitle(ClaimAnEUVATRefund.pageTitle)
      ClaimAnEUVATRefund.clickLinkByText("Make a claim for an EU VAT refund")

      MakeEuvatClaim.verifyPageTitle(MakeEuvatClaim.pageTitle)
      MakeEuvatClaim.clickLinkByText("Claim details")

      EUMemberState.verifyPageTitle(EUMemberState.pageTitle)
      EUMemberState.clickLinkByPartialText("CYM")
      EUMemberState.selectCountry("!£$%^&*()_")
      WelshPageVerifier.verifyOnly(
        "RA2.1",
        EUMemberState,
        Set(
          "refundingCountry.error.invalid.summary"
        ),
        Some("format_RA2.1_eu_member_state_welsh.png")
      )
      EUMemberState.clickLinkByPartialText("ENG")
      EUMemberState.selectCountry("Estonia")

      Language.verifyPageTitle(Language.pageTitle)
      Language.selectLanguage("Estonian")

      RefundPeriod.verifyPageTitle(RefundPeriod.pageTitle)
      RefundPeriod.clickLinkByPartialText("CYM")
      RefundPeriod.submitRefundPeriodUsingDynamicValidYear("x", "x")
      WelshPageVerifier.verifyOnly(
        "RA2.3",
        RefundPeriod,
        Set(
          "refundPeriod.start.error.invalidDateFormat",
          "refundPeriod.end.error.invalidDateFormat"
        ),
        Some("format_RA2.3_refund_period_welsh.png")
      )
      RefundPeriod.clickLinkByPartialText("ENG")
      RefundPeriod.submitRefundPeriodUsingDynamicValidYear("01", "03")

      ContactDetails.verifyPageTitle(ContactDetails.pageTitle)
      ContactDetails.clickLinkByPartialText("CYM")
      ContactDetails.submitContactDetails("!£$%^&*()_", "!£$%^&*()_")
      WelshPageVerifier.verifyOnly(
        "RA2.4",
        ContactDetails,
        Set(
          "contactDetails.error.email.invalidFormat",
          "contactDetails.error.telephone.format"
        ),
        Some("format_RA2.4_contact_details_welsh.png")
      )
      ContactDetails.clickLinkByPartialText("ENG")
      ContactDetails.submitContactDetails("Test@test.com", "9876543210")

      AddBusinessActivity.verifyPageTitle(AddBusinessActivity.pageTitle)
      AddBusinessActivity.continueAsYes()

      SecondBusinessActivity.verifyPageTitle(SecondBusinessActivity.pageTitle)
      SecondBusinessActivity.clickLinkByPartialText("CYM")
      SecondBusinessActivity.enterSecondBusinessActivityCode("!£$%")
//      WelshPageVerifier.verifyOnly(
//        "RA2.5.2",
//        SecondBusinessActivity,
//        Set(
//          "businessActivityCodeTwo.error.invalid",
//          "businessActivityCodeTwo.error.invalid.summary"
//        ),
//        Some("format_RA2.5.2_second_business_activity_welsh.png")
//      )
      SecondBusinessActivity.clickLinkByPartialText("ENG")
      SecondBusinessActivity.enterSecondBusinessActivityCode("4711")

      AddSecondBusinessActivity.verifyPageTitle(AddSecondBusinessActivity.pageTitle)
      AddSecondBusinessActivity.continueAsYes()

      ThirdBusinessActivity.verifyPageTitle(ThirdBusinessActivity.pageTitle)
      ThirdBusinessActivity.clickLinkByPartialText("CYM")
      ThirdBusinessActivity.enterThirdBusinessActivityCode("!£$%")
//      WelshPageVerifier.verifyOnly(
//        "RA2.5.3",
//        ThirdBusinessActivity,
//        Set(
//          "businessActivityCodeThree.error.invalid",
//          "businessActivityCodeThree.error.invalid.summary"
//        ),
//        Some("format_RA2.5.3_third_business_activity_welsh.png")
//      )
      ThirdBusinessActivity.clickLinkByPartialText("ENG")
      ThirdBusinessActivity.enterThirdBusinessActivityCode("2534")

      AddThirdBusinessActivity.verifyPageTitle(AddThirdBusinessActivity.pageTitle)
      AddThirdBusinessActivity.continue()

      And("I change claim details")
      CheckYourClaimDetails.verifyPageTitle(CheckYourClaimDetails.pageTitle)
      CheckYourClaimDetails.saveAndContinue()

      MakeEuvatClaim.verifyPageTitle(MakeEuvatClaim.pageTitle)
      And("I add purchase details")
      MakeEuvatClaim.clickLinkByText("Purchases and imports")

      BeforeYouStart.verifyPageTitle(BeforeYouStart.pageTitle)
      BeforeYouStart.continue()

      AddPurchaseImport.verifyPageTitle(AddPurchaseImport.pageTitle)
      AddPurchaseImport.selectPurchaseOrImport("Purchase")
      PurchaseType.verifyPageTitle(PurchaseType.pageTitle)
      PurchaseType.selectPurchaseType("Food, drink and restaurant services")
      PurchaseSubcodeFood.verifyPageTitle(PurchaseSubcodeFood.pageTitle)
      PurchaseSubcodeFood.selectFoodCostType("Food and drink from hotels")
      PurchaseSubcategoryFood.verifyPageTitle(PurchaseSubcategoryFood.pageTitle)
      PurchaseSubcategoryFood.selectWhoFoodFor("The taxable person")

      InvoiceType.verifyPageTitle(InvoiceType.pageTitle)
      InvoiceType.selectInvoiceType("Standard invoice")

      InvoiceNumber.verifyPageTitle(InvoiceNumber.pageTitle)
      InvoiceNumber.clickLinkByPartialText("CYM")
      InvoiceNumber.submitInvoiceNumber("!£$%^&*()_")
      //      WelshPageVerifier.verify("RA2.6", InvoiceNumber, Some("format_RA2.6_invoice_number_welsh.png"))
      InvoiceNumber.clickLinkByPartialText("ENG")
      InvoiceNumber.submitInvoiceNumber("1234567890")

      InvoiceDate.verifyPageTitle(InvoiceDate.pageTitle)
      InvoiceDate.clickLinkByPartialText("CYM")
      InvoiceDate.submitInvoiceDate("x", "x", "x")
      //      WelshPageVerifier.verify("RA2.7", InvoiceDate, Some("format_RA2.7_invoice_date_welsh.png"))
      InvoiceDate.clickLinkByPartialText("ENG")
      InvoiceDate.submitInvoiceDate("08", "12", "2025")

      SupplierName.verifyPageTitle(SupplierName.pageTitle)
      SupplierName.submitSupplierName("Test Supplier Name")
      SupplierAddress.verifyPageTitle(SupplierAddress.pageTitle)
      SupplierAddress.submitSupplierAddress("Test address one", "Test address two", "Test address three")

      VATRegistrationNumber.verifyPageTitle(VATRegistrationNumber.pageTitle)
      VATRegistrationNumber.clickLinkByPartialText("CYM")
      VATRegistrationNumber.submitVATRegistrationNumber("!£$%^&*()_")
      //      WelshPageVerifier.verify("RA2.10", VATRegistrationNumber, Some("format_RA2.10_vat_registration_number_welsh.png"))
      VATRegistrationNumber.clickLinkByPartialText("ENG")
      VATRegistrationNumber.submitVATRegistrationNumber("EE0000000112")

      Currency.verifyPageTitle(Currency.pageTitle)
      Currency.selectCurrencyType("Euro")

      TotalPurchaseAmount.verifyPageTitle(TotalPurchaseAmount.pageTitle)
      TotalPurchaseAmount.clickLinkByPartialText("CYM")
      TotalPurchaseAmount.submitTotalPurchaseAmount("!£$%^&*()_")
      //      WelshPageVerifier.verify("RA3.2", TotalPurchaseAmount, Some("format_RA3.2_total_purchase_amount_welsh.png"))
      TotalPurchaseAmount.clickLinkByPartialText("ENG")
      TotalPurchaseAmount.submitTotalPurchaseAmount("1000.01")

      TotalVatPaid.verifyPageTitle(TotalVatPaid.pageTitle)
      TotalVatPaid.clickLinkByPartialText("CYM")
      TotalVatPaid.submitTotalVatPaid("!£$%^&*()_")
      //      WelshPageVerifier.verify("RA3.3", TotalVatPaid, Some("format_RA3.3_total_vat_paid_welsh.png"))
      TotalVatPaid.clickLinkByPartialText("ENG")
      TotalVatPaid.submitTotalVatPaid("200.01")

      TotalVatClaim.verifyPageTitle(TotalVatClaim.pageTitle)
      TotalVatClaim.clickLinkByPartialText("CYM")
      TotalVatClaim.submitTotalVatClaim("!£$%^&*()_")
      //      WelshPageVerifier.verify("RA3.4", TotalVatClaim, Some("format_RA3.4_total_vat_claim_welsh.png"))
      TotalVatClaim.clickLinkByPartialText("ENG")
      TotalVatClaim.submitTotalVatClaim("100.01")

      CheckYourPurchaseDetails.verifyPageTitle(CheckYourPurchaseDetails.pageTitle)
      clickSignOut(Driver.instance)
    }

    Scenario("02 - Validate Welsh content for Germany - Incorrect format", Welsh) {
      loginAndOpenClaim("999900001")
      addClaimDetails(germanyClaim)
      saveClaimDetails()

      And("I add import details")
      MakeEuvatClaim.clickLinkByText("Purchases and imports")
      BeforeYouStart.verifyPageTitle(BeforeYouStart.pageTitle)
      BeforeYouStart.continue()
      AddPurchaseImport.verifyPageTitle(AddPurchaseImport.pageTitle)
      AddPurchaseImport.selectPurchaseOrImport("Import")

      clickSignOut(Driver.instance)
    }
  }
}
