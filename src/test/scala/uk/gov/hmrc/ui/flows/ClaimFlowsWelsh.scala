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

package uk.gov.hmrc.ui.flows

import uk.gov.hmrc.ui.pages.*
import uk.gov.hmrc.ui.pages.claim.{RefundPeriod, *}
import uk.gov.hmrc.ui.utils.{CacheHelper, FlowLogging, WelshPageVerifier}

trait ClaimFlowsWelsh extends FlowLogging {

  def loginAndOpenClaimWelsh(vrn: String): Unit = {
    logStep("I login and open a claim")
    AuthorityWizard.login("Organisation", vrn)
    ClaimAnEUVATRefund.verifyPageTitle(ClaimAnEUVATRefund.pageTitle)
    ClaimAnEUVATRefund.clickLinkByPartialText("CYM")
    //WelshPageVerifier.verify("AA1.0", ClaimAnEUVATRefund, Some("required_AA1.0_claim_an_eu_vat_refund_welsh.png"))
    ClaimAnEUVATRefund.clickLinkByPartialText("ENG")
    ClaimAnEUVATRefund.clickLinkByText("Make a claim for an EU VAT refund")

    MakeEuvatClaim.verifyPageTitle(MakeEuvatClaim.pageTitle)
    MakeEuvatClaim.clickLinkByPartialText("CYM")
    WelshPageVerifier.verify("RA1.1", MakeEuvatClaim, Some("required_RA1.1_make_euvat_claim_welsh.png"))
    MakeEuvatClaim.clickLinkByPartialText("ENG")
    MakeEuvatClaim.clickLinkByText("Claim details")
  }

  def addClaimDetailsWelsh(data: ClaimData): Unit = {
    logStep("I add claim details")
    EUMemberState.verifyPageTitle(EUMemberState.pageTitle)
    EUMemberState.clickLinkByPartialText("CYM")
    EUMemberState.continue()
    WelshPageVerifier.verifyOnly(
      "RA2.1",
      EUMemberState,
      Set(
        "claim.caption.add",
        "refundingCountry.title",
        "refundingCountry.hint",
        "refundingCountry.error.summary",
        "refundingCountry.error.summary.1"
      ),
      Some("required_RA2.1_eu_member_state_welsh.png"),
      includePageChrome = true
    )
    EUMemberState.clickLinkByPartialText("ENG")
    EUMemberState.selectCountry(data.country)

    data.language.foreach { lang =>
      Language.verifyPageTitle(Language.pageTitle)
      Language.clickLinkByPartialText("CYM")
      Language.continue()
      WelshPageVerifier.verifyOnly(
        "RA2.2",
        Language,
        Set(
          "claim.caption.add",
          "refundingLanguage.title",
          "refundingLanguage.hint",
          "site.continue",
          "refundingLanguage.error.required"
        ),
        Some("required_RA2.2_language_welsh.png"),
        includePageChrome = true
      )
      Language.clickLinkByPartialText("ENG")
      Language.selectLanguage(lang)
    }

    RefundPeriod.verifyPageTitle(RefundPeriod.pageTitle)
    RefundPeriod.clickLinkByPartialText("CYM")
    RefundPeriod.continue()
    WelshPageVerifier.verifyOnly(
      "RA2.3",
      RefundPeriod,
      Set(
        "site.back",
        "claim.caption.add",
        "refundPeriod.title",
        "refundPeriod.rules.heading",
        "refundPeriod.rule.1",
        "refundPeriod.rule.2",
        "refundPeriod.rule.3",
        "refundPeriod.rule.4",
        "refundPeriod.start.heading",
        "refundPeriod.start.hint",
        "date.month",
        "date.year",
        "refundPeriod.end.heading",
        "refundPeriod.end.hint",
        "refundPeriod.start.error.required",
        "refundPeriod.end.error.required"
      ),
      Some("required_RA2.3_refund_period_welsh.png"),
      includePageChrome = true
    )
    RefundPeriod.clickLinkByPartialText("ENG")
    RefundPeriod.submitRefundPeriodUsingDynamicValidYear(data.fromMonth, data.toMonth)

    ContactDetails.verifyPageTitle(ContactDetails.pageTitle)
    ContactDetails.clickLinkByPartialText("CYM")
    ContactDetails.continue()
    WelshPageVerifier.verifyOnly(
      "RA2.4",
      ContactDetails,
      Set(
        "site.back",
        "claim.caption.add",
        "contactDetails.title",
        "contactDetails.contactEmail.label",
        "contactDetails.contactTelephone.label",
        "contactDetails.contactTelephone.hint",
        "site.continue",
        "contactDetails.error.email.required"
      ),
      Some("required_RA2.4_contact_details_welsh.png"),
      includePageChrome = true
    )
    ContactDetails.clickLinkByPartialText("ENG")
    ContactDetails.submitContactDetails(data.email, data.phone)

    AddBusinessActivity.verifyPageTitle(AddBusinessActivity.pageTitle)
    AddBusinessActivity.clickLinkByPartialText("CYM")
    AddBusinessActivity.continue()
    //      WelshPageVerifier.verify("RA", AddBusinessActivity, Some("required_RA_add_business_activity_welsh.png"))
    AddBusinessActivity.clickLinkByPartialText("ENG")
    
    data.businessActivity match {
      case Some(activity) =>
        AddBusinessActivity.continueAsYes()
        addBusinessActivityDetailsWelsh(activity)
      case None           =>
        AddBusinessActivity.continueAsNo()
    }
  }

  def addBusinessActivityDetailsWelsh(activity: BusinessActivityData): Unit = {
    logStep("I add business activity details")
    SecondBusinessActivity.verifyPageTitle(SecondBusinessActivity.pageTitle)
    SecondBusinessActivity.clickLinkByPartialText("CYM")
    SecondBusinessActivity.continue()
    //      WelshPageVerifier.verify("RA2.5", SecondBusinessActivity, Some("required_RA2.5_second_business_activity_welsh.png"))
    SecondBusinessActivity.clickLinkByPartialText("ENG")
    SecondBusinessActivity.enterSecondBusinessActivityCode(activity.secondSicCode)

    AddSecondBusinessActivity.verifyPageTitle(AddSecondBusinessActivity.pageTitle)
    AddSecondBusinessActivity.clickLinkByPartialText("CYM")
    AddSecondBusinessActivity.continue()
    //      WelshPageVerifier.verify("RA1.7", AddSecondBusinessActivity, Some("required_RA1.7_add_second_business_activity_welsh.png"))
    AddSecondBusinessActivity.clickLinkByPartialText("ENG")
    AddSecondBusinessActivity.continueAsYes()

    ThirdBusinessActivity.verifyPageTitle(ThirdBusinessActivity.pageTitle)
    ThirdBusinessActivity.clickLinkByPartialText("CYM")
    ThirdBusinessActivity.continue()
    //      WelshPageVerifier.verify("RA2.6", ThirdBusinessActivity, Some("required_RA2.6_third_business_activity_welsh.png"))
    ThirdBusinessActivity.clickLinkByPartialText("ENG")
    ThirdBusinessActivity.enterThirdBusinessActivityCode(activity.thirdSicCode)

    AddThirdBusinessActivity.verifyPageTitle(AddThirdBusinessActivity.pageTitle)
    AddThirdBusinessActivity.clickLinkByPartialText("CYM")
    //      WelshPageVerifier.verify("RA1.10", AddThirdBusinessActivity, Some("required_RA1.10_add_third_business_activity_welsh.png"))
    AddThirdBusinessActivity.clickLinkByPartialText("ENG")
    AddThirdBusinessActivity.continue()
  }

  def checkClaimDetailsWelsh(): Unit = {
    logStep("I check claim details")
    CheckYourClaimDetails.verifyPageTitle(CheckYourClaimDetails.pageTitle)
    CheckYourClaimDetails.clickLinkByPartialText("CYM")
    //      WelshPageVerifier.verify("RA4.0", CheckYourClaimDetails, Some("required_RA4.0_check_your_claim_details_welsh.png"))
    CheckYourClaimDetails.clickLinkByPartialText("ENG")
  }

  def saveClaimDetailsWelsh(): Unit = {
    logStep("I save claim details")
    CheckYourClaimDetails.saveAndContinue()
    MakeEuvatClaim.verifyPageTitle(MakeEuvatClaim.pageTitle)
    MakeEuvatClaim.clickLinkByPartialText("CYM")
    WelshPageVerifier.verify(
      "RA1.2",
      MakeEuvatClaim,
      Some("required_RA1.2_make_euvat_claim_welsh.png")
    )
    MakeEuvatClaim.clickLinkByPartialText("ENG")
  }

  def changeClaimDetailsAfterSave(): Unit = {
    logStep("I change claim details after saving to database")
    MakeEuvatClaim.clickLinkByText("Claim details")
    ClaimDetails.verifyPageTitle(ClaimDetails.pageTitle)
    

    //      Change SIC Codes
    ClaimDetails.clickChangeLink("View first SIC code")
    AddThirdBusinessActivity.verifyPageTitle(AddThirdBusinessActivity.pageTitle)
    AddThirdBusinessActivity.clickLink("Change Third SIC code")
    ThirdBusinessActivity.verifyPageTitle(ThirdBusinessActivity.pageTitle)
    ThirdBusinessActivity.enterThirdBusinessActivityCode("5555")
    AddThirdBusinessActivity.verifyPageTitle(AddThirdBusinessActivity.pageTitle)

    AddThirdBusinessActivity.clickLink("Change Second SIC code")
    SecondBusinessActivity.verifyPageTitle(SecondBusinessActivity.pageTitle)
    SecondBusinessActivity.enterSecondBusinessActivityCode("4444")
    AddThirdBusinessActivity.verifyPageTitle(AddThirdBusinessActivity.pageTitle)
    AddThirdBusinessActivity.continue()
    ClaimDetails.verifyPageTitle(ClaimDetails.pageTitle)
  }

  def changeClaimDetailsAddSicCodesAfterSave(): Unit = {
    logStep("I add business activities after saving to database")
    MakeEuvatClaim.clickLinkByText("Claim details")
    ClaimDetails.verifyPageTitle(ClaimDetails.pageTitle)

    ClaimDetails.clickChangeLink("Phone number")
    ContactDetails.verifyPageTitle(ContactDetails.pageTitle)
    ContactDetails.submitContactDetails("germany-update@test.com", "")
    ClaimDetails.verifyPageTitle(ClaimDetails.pageTitle)

    ClaimDetails.clickChangeLink("View first SIC code")
    AddBusinessActivity.verifyPageTitle(AddBusinessActivity.pageTitle)
    AddBusinessActivity.continueAsYes()

    SecondBusinessActivity.verifyPageTitle(SecondBusinessActivity.pageTitle)
    SecondBusinessActivity.enterSecondBusinessActivityCode("2222")
    AddSecondBusinessActivity.verifyPageTitle(AddSecondBusinessActivity.pageTitle)
    AddSecondBusinessActivity.continueAsYes()

    ThirdBusinessActivity.verifyPageTitle(ThirdBusinessActivity.pageTitle)
    ThirdBusinessActivity.enterThirdBusinessActivityCode("3333")
    AddThirdBusinessActivity.verifyPageTitle(AddThirdBusinessActivity.pageTitle)
    AddThirdBusinessActivity.continue()

    ClaimDetails.verifyPageTitle(ClaimDetails.pageTitle)
    ClaimDetails.saveAndContinue()
    MakeEuvatClaim.verifyPageTitle(MakeEuvatClaim.pageTitle)
  }

  def changeClaimDetailsRemoveSicCodesAfterSaveWelsh(): Unit = {
    logStep("I remove business activities after saving to database")
    MakeEuvatClaim.clickLinkByText("Claim details")
    ClaimDetails.verifyPageTitle(ClaimDetails.pageTitle)

    ClaimDetails.clickChangeLink("View first SIC code")
    AddThirdBusinessActivity.verifyPageTitle(AddThirdBusinessActivity.pageTitle)

    AddThirdBusinessActivity.clickLink("Remove Third SIC code")
    RemoveThirdBusinessActivity.verifyPageTitle(RemoveThirdBusinessActivity.pageTitle)
    RemoveThirdBusinessActivity.clickLinkByPartialText("CYM")
    RemoveThirdBusinessActivity.continue()
    //      WelshPageVerifier.verify("RA1.11", RemoveThirdBusinessActivity, Some("required_RA1.11_remove_third_business_activity_welsh.png"))
    RemoveThirdBusinessActivity.clickLinkByPartialText("ENG")
    RemoveThirdBusinessActivity.continueAsYes()

    AddSecondBusinessActivity.clickLink("Remove Second SIC code")
    RemoveSecondBusinessActivity.verifyPageTitle(RemoveSecondBusinessActivity.pageTitle)
    RemoveSecondBusinessActivity.clickLinkByPartialText("CYM")
    RemoveSecondBusinessActivity.continue()
    //      WelshPageVerifier.verify(
    //        "RA2.7",
    //        RemoveSecondBusinessActivity,
    //        Some("required_RA2.7_remove_second_business_activity_welsh.png")
    //      )
    RemoveSecondBusinessActivity.clickLinkByPartialText("ENG")
    RemoveSecondBusinessActivity.continueAsYes()

    AddBusinessActivity.verifyPageTitle(AddBusinessActivity.pageTitle)
    AddBusinessActivity.continueAsNo()

    ClaimDetails.verifyPageTitle(ClaimDetails.pageTitle)
    ClaimDetails.saveAndContinue()
    MakeEuvatClaim.verifyPageTitle(MakeEuvatClaim.pageTitle)
  }

  def addClaimDetailsErrors(data: ClaimData): Unit = {
    logStep("I add member state for refund period validation")
    MakeEuvatClaim.clickLinkByText("Claim details")
    EUMemberState.verifyPageTitle(EUMemberState.pageTitle)
    EUMemberState.selectCountry(data.country)

    data.language.foreach { lang =>
      Language.verifyPageTitle(Language.pageTitle)
      Language.selectLanguage(lang)
    }

    RefundPeriod.verifyPageTitle(RefundPeriod.pageTitle)
  }

  def loginAndInjectClaimDetails(vrn: String): String = {
    logStep("I login and inject claim details")
    val sharedId = AuthorityWizard.login("Organisation", vrn)
    ClaimAnEUVATRefund.verifyPageTitle(ClaimAnEUVATRefund.pageTitle)
    CacheHelper.submitUserAnswers("claimDetails.json", sharedId)
    ClaimAnEUVATRefund.clickLinkByText("Make a claim for an EU VAT refund")
    MakeEuvatClaim.verifyPageTitle(MakeEuvatClaim.pageTitle)
    sharedId
  }

  def loginAndInjectClaimDetailsGermany(vrn: String): String = {
    logStep("I login and inject claim details for Germany")
    val sharedId = AuthorityWizard.login("Organisation", vrn)
    ClaimAnEUVATRefund.verifyPageTitle(ClaimAnEUVATRefund.pageTitle)
    CacheHelper.submitUserAnswers("claimDetailsGermany.json", sharedId)
    ClaimAnEUVATRefund.clickLinkByText("Make a claim for an EU VAT refund")
    MakeEuvatClaim.verifyPageTitle(MakeEuvatClaim.pageTitle)
    sharedId
  }

  def goToCheckYourClaimDetails(): Unit = {
    logStep("I navigate to claim details CYA")
    MakeEuvatClaim.navigateToPage("http://localhost:18501/file-eu-vat/claim-details/check-your-answers")
    CheckYourClaimDetails.verifyPageTitle(CheckYourClaimDetails.pageTitle)
  }

  def deleteClaimFromClaimDetails(): Unit = {
    logStep("I delete a claim from Claim details CYA")
    MakeEuvatClaim.clickLinkByText("Claim details")
    ClaimDetails.verifyPageTitle(ClaimDetails.pageTitle)
    ClaimDetails.clickChangeLink("EU member state")
    CannotChangeEUMemberState.verifyPageTitle(CannotChangeEUMemberState.pageTitle)
    CannotChangeEUMemberState.continueAsYes()
    ClaimAnEUVATRefund.verifyPageTitle(ClaimAnEUVATRefund.pageTitle)
  }

  def deleteClaimFromMakeClaim(): Unit = {
    logStep("I delete application from Make a claim page")
    MakeEuvatClaim.verifyPageTitle(MakeEuvatClaim.pageTitle)
    MakeEuvatClaim.clickLinkByText("Delete this claim")
    DeleteClaim.verifyPageTitle(DeleteClaim.pageTitle)
    DeleteClaim.continueAsYes()
    ClaimAnEUVATRefund.verifyPageTitle(ClaimAnEUVATRefund.pageTitle)
  }

}
