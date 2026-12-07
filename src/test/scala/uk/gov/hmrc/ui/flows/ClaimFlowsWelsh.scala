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
import uk.gov.hmrc.ui.pages.claim.*
import uk.gov.hmrc.ui.utils.{FlowLogging, WelshPageVerifier}

trait ClaimFlowsWelsh extends FlowLogging {

  private def verifyWelshIfListed(
    config: WelshVerificationConfig,
    sheetName: String,
    page: BasePage,
    screenshot: String
  ): Unit =
    if (config.shouldVerify(sheetName))
      WelshPageVerifier.verify(sheetName, page, Some(screenshot))

  private def verifyWelshOnlyIfListed(
    config: WelshVerificationConfig,
    sheetName: String,
    page: BasePage,
    keys: Set[String],
    screenshot: String,
    includePageChrome: Boolean = true
  ): Unit =
    if (config.shouldVerify(sheetName))
      WelshPageVerifier.verifyOnly(sheetName, page, keys, Some(screenshot), includePageChrome)

  def loginAndOpenClaimWelsh(vrn: String, config: WelshVerificationConfig): Unit = {
    logStep("I login and open a claim")
    AuthorityWizard.login("Organisation", vrn)
    ClaimAnEUVATRefund.verifyPageTitle(ClaimAnEUVATRefund.pageTitle)
    ClaimAnEUVATRefund.clickLinkByPartialText("CYM")
    // WelshPageVerifier.verify("AA1.0", ClaimAnEUVATRefund, Some("required_AA1.0_claim_an_eu_vat_refund_welsh.png"))
    ClaimAnEUVATRefund.clickLinkByPartialText("ENG")
    ClaimAnEUVATRefund.clickLinkByText("Make a claim for an EU VAT refund")

    MakeEuvatClaim.verifyPageTitle(MakeEuvatClaim.pageTitle)
    MakeEuvatClaim.clickLinkByPartialText("CYM")
    verifyWelshIfListed(
      config,
      "RA1.1",
      MakeEuvatClaim,
      "required_RA1.1_make_euvat_claim_welsh.png"
    )
    MakeEuvatClaim.clickLinkByPartialText("ENG")
    MakeEuvatClaim.clickLinkByText("Claim details")
  }

  def addClaimDetailsWelshDuplicateDraft(data: ClaimData, config: WelshVerificationConfig): Unit = {
    logStep("I add duplicate claim details")
    EUMemberState.verifyPageTitle(EUMemberState.pageTitle)
    EUMemberState.clickLinkByPartialText("CYM")
    EUMemberState.selectCountry(data.country)
    verifyWelshOnlyIfListed(
      config,
      "RA2.1",
      EUMemberState,
      Set(
        "refundingCountry.error.duplicate",
        "refundingCountry.error.duplicate.summary"
      ),
      "required_RA2.1_eu_member_state_welsh.png"
    )
    EUMemberState.clickLinkByPartialText("ENG")
  }

  def validateVATRegDateNotFirstQuarter(data: ClaimData, config: WelshVerificationConfig): Unit = {
    logStep("I add member state for refund period validation")
    RefundPeriod.clickLinkByPartialText("CYM")
    RefundPeriod.submitRefundPeriod("01", "2026", "07", "2026")
    verifyWelshOnlyIfListed(
      config,
      "RA2.3",
      RefundPeriod,
      Set(
//        Refund period start date must be within three months before or anytime after the VAT registration date if you did not register for VAT during the first quarter
        "refundPeriod.start.error.beforeVatRegDate.remainingQuarter",
        "refundPeriod.start.error.beforeVatRegDate.remainingQuarter.summary"
      ),
      "required_RA2.3_refund_period_vat1_welsh.png"
    )
    RefundPeriod.clickLinkByPartialText("ENG")
  }

  def validateVATDeregistrationDate(data: ClaimData, config: WelshVerificationConfig): Unit = {
    logStep("I add member state for refund period validation")
    RefundPeriod.clickLinkByPartialText("CYM")
    RefundPeriod.submitRefundPeriod("05", "2026", "08", "2026")
    verifyWelshOnlyIfListed(
      config,
      "RA2.3",
      RefundPeriod,
      Set(
//        Refund period end date must not be after the VAT deregistration date
        "refundPeriod.end.error.afterVatDeRegDate",
        "refundPeriod.end.error.afterVatDeRegDate.summary"
      ),
      "required_RA2.3_refund_period_vat2_welsh.png"
    )
    RefundPeriod.clickLinkByPartialText("ENG")
  }

  def validateStartDateFirstQuarter(data: ClaimData, config: WelshVerificationConfig): Unit = {
    logStep("I add member state for refund period validation")
    RefundPeriod.clickLinkByPartialText("CYM")
    RefundPeriod.submitRefundPeriod("01", "2023", "03", "2023")
    verifyWelshOnlyIfListed(
      config,
      "RA2.3",
      RefundPeriod,
      Set(
        //        Refund period start date must be after the VAT registration date if you registered for VAT during the first quarter
        "refundPeriod.start.error.beforeVatRegDate.firstQuarter",
        "refundPeriod.start.error.beforeVatRegDate.firstQuarter.summary"
      ),
      "required_RA2.3_refund_period_vat3_welsh.png"
    )
    RefundPeriod.clickLinkByPartialText("ENG")
  }

  def validateStartDateBeforeEndDate(data: ClaimData, config: WelshVerificationConfig): Unit = {
    logStep("I add member state for refund period validation")
    RefundPeriod.clickLinkByPartialText("CYM")
    RefundPeriod.submitRefundPeriodUsingDynamicValidYear("02", "01")
    verifyWelshOnlyIfListed(
      config,
      "RA2.3",
      RefundPeriod,
      Set(
        //        Refund period start date must be earlier than the refund period end date"
        "refundPeriod.error.startDateNotAfterEndDate",
        "refundPeriod.error.startDateNotAfterEndDate.summary"
      ),
      "required_RA2.3_refund_period_vat4_welsh.png"
    )
    RefundPeriod.clickLinkByPartialText("ENG")
  }

  def validateSameCalendarYear(data: ClaimData, config: WelshVerificationConfig): Unit = {
    logStep("I add member state for refund period validation")
    RefundPeriod.clickLinkByPartialText("CYM")
    RefundPeriod.submitRefundPeriodUsingDynamicValidYear("02", "01")
    verifyWelshOnlyIfListed(
      config,
      "RA2.3",
      RefundPeriod,
      Set(
        //        Refund period start date must be earlier than the refund period end date"
        "refundPeriod.error.startAndEndInSameYear",
        "refundPeriod.error.startAndEndInSameYear.summary"
      ),
      "required_RA2.3_refund_period_vat4_welsh.png"
    )
    RefundPeriod.clickLinkByPartialText("ENG")
  }

//  def validate30thSeptemberRule(data: ClaimData, config: WelshVerificationConfig): Unit = {
//    logStep("I add member state for refund period validation")
////    RefundPeriod.clickLinkByPartialText("CYM")
//    RefundPeriod.submitRefundPeriodUsingTwoYearsAgo("01", "03")
//    if (RefundPeriod.isOnOrBefore30September()) {
//      CheckRefundStartDate.clickLinkByPartialText("CYM")
//      CheckRefundStartDate.verifyPageTitle(CheckRefundStartDate.pageTitle)
//      CheckRefundStartDate.textDisplayed(
//        RefundPeriod.checkRefundStartDateMessageUsingTwoYearsAgo("01")
//      )
//    verifyWelshOnlyIfListed(
//      config,
//      "RA2.3",
//      RefundPeriod,
//      Set(
//        //        Refund period start date must be earlier than the refund period end date"
//        "refundPeriod.start.error.30SeptOrEarlier",
//        "refundPeriod.start.error.30SeptOrEarlier.summary"
//      ),
//      "required_RA2.3_refund_period_vat4_welsh.png"
//    )
//    RefundPeriod.clickLinkByPartialText("ENG")
//  }  else {
//      CheckRefundStartDate.verifyPageTitle(CheckRefundStartDate.pageTitle)
//      CheckRefundStartDate.textDisplayed(
//        RefundPeriod.checkRefundStartDateMessageUsingTwoYearsAgoAndCurrentYear("01")
//      )
//      verifyWelshOnlyIfListed(
//        config,
//        "RA2.3",
//        RefundPeriod,
//        Set(
//          //        Refund period start date must be earlier than the refund period end date"
//          "refundPeriod.start.error.after30Sept",
//          "refundPeriod.start.error.after30Sept.summary"
//        ),
//        "required_RA2.3_refund_period_vat4_welsh.png"
//      )
//      RefundPeriod.clickLinkByPartialText("ENG")
//    }

  def addClaimDetailsWelsh(data: ClaimData, config: WelshVerificationConfig): Unit = {
    logStep("I add claim details")
    EUMemberState.verifyPageTitle(EUMemberState.pageTitle)
    EUMemberState.clickLinkByPartialText("CYM")
    EUMemberState.continue()
    verifyWelshOnlyIfListed(
      config,
      "RA2.1",
      EUMemberState,
      Set(
        "claim.caption.add",
        "refundingCountry.title",
        "refundingCountry.hint",
        "refundingCountry.error.summary",
        "refundingCountry.error.summary.1"
      ),
      "required_RA2.1_eu_member_state_welsh.png"
    )
    EUMemberState.clickLinkByPartialText("ENG")
    EUMemberState.selectCountry(data.country)

    data.language.foreach { lang =>
      Language.verifyPageTitle(Language.pageTitle)
      Language.clickLinkByPartialText("CYM")
      Language.continue()
      verifyWelshOnlyIfListed(
        config,
        "RA2.2",
        Language,
        Set(
          "claim.caption.add",
          "refundingLanguage.title",
          "refundingLanguage.hint",
          "site.continue",
          "refundingLanguage.error.required"
        ),
        "required_RA2.2_language_welsh.png"
      )
      Language.clickLinkByPartialText("ENG")
      Language.selectLanguage(lang)
    }

    RefundPeriod.verifyPageTitle(RefundPeriod.pageTitle)
    RefundPeriod.clickLinkByPartialText("CYM")
    RefundPeriod.continue()
    verifyWelshOnlyIfListed(
      config,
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
      "required_RA2.3_refund_period_welsh.png"
    )
    RefundPeriod.clickLinkByPartialText("ENG")
    RefundPeriod.submitRefundPeriodUsingDynamicValidYear(data.fromMonth, data.toMonth)

    ContactDetails.verifyPageTitle(ContactDetails.pageTitle)
    ContactDetails.clickLinkByPartialText("CYM")
    ContactDetails.continue()
    verifyWelshOnlyIfListed(
      config,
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
      "required_RA2.4_contact_details_welsh.png"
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
        addBusinessActivityDetailsWelsh(activity, config)
      case None           =>
        AddBusinessActivity.continueAsNo()
    }
  }

  def addBusinessActivityDetailsWelsh(activity: BusinessActivityData, config: WelshVerificationConfig): Unit = {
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

  def addClaimDetailsWelshFormat(data: ClaimData, config: WelshVerificationConfig): Unit = {
    logStep("I add claim details")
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
    EUMemberState.selectCountry(data.country)

    data.language.foreach { lang =>
      Language.verifyPageTitle(Language.pageTitle)
      Language.selectLanguage(lang)
    }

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
    RefundPeriod.submitRefundPeriodUsingDynamicValidYear(data.fromMonth, data.toMonth)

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
    ContactDetails.submitContactDetails(data.email, data.phone)

    AddBusinessActivity.verifyPageTitle(AddBusinessActivity.pageTitle)
    data.businessActivity match {
      case Some(activity) =>
        AddBusinessActivity.continueAsYes()
        addBusinessActivityDetailsWelshFormat(activity, config)
      case None           =>
        AddBusinessActivity.continueAsNo()
    }
  }

  def addBusinessActivityDetailsWelshFormat(activity: BusinessActivityData, config: WelshVerificationConfig): Unit = {
    logStep("I add business activity details")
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
    SecondBusinessActivity.enterSecondBusinessActivityCode(activity.secondSicCode)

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
    ThirdBusinessActivity.enterThirdBusinessActivityCode(activity.thirdSicCode)

    AddThirdBusinessActivity.verifyPageTitle(AddThirdBusinessActivity.pageTitle)
    AddThirdBusinessActivity.continue()
  }

  def addClaimDetailsWelshLength(data: ClaimData, config: WelshVerificationConfig): Unit = {
    logStep("I add claim details")
    EUMemberState.verifyPageTitle(EUMemberState.pageTitle)
    EUMemberState.selectCountry(data.country)

    data.language.foreach { lang =>
      Language.verifyPageTitle(Language.pageTitle)
      Language.selectLanguage(lang)
    }

    RefundPeriod.verifyPageTitle(RefundPeriod.pageTitle)
    RefundPeriod.submitRefundPeriodUsingDynamicValidYear(data.fromMonth, data.toMonth)

    ContactDetails.verifyPageTitle(ContactDetails.pageTitle)
    ContactDetails.clickLinkByPartialText("CYM")
    //      Email 100 char, Telephone 20 char
    ContactDetails.submitContactDetails(
      "12345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012@test.com",
      "123456789012345678901"
    )
    WelshPageVerifier.verifyOnly(
      "RA2.4",
      ContactDetails,
      Set(
        "contactDetails.error.email.maxLength",
        "contactDetails.error.telephone.maxLength"
      ),
      Some("length_RA2.4_contact_details_welsh.png")
    )
    ContactDetails.clickLinkByPartialText("ENG")
    ContactDetails.submitContactDetails(data.email, data.phone)

    AddBusinessActivity.verifyPageTitle(AddBusinessActivity.pageTitle)
    data.businessActivity match {
      case Some(activity) =>
        AddBusinessActivity.continueAsYes()
        addBusinessActivityDetailsWelshLength(activity, config)
      case None           =>
        AddBusinessActivity.continueAsNo()
    }
  }

  def addBusinessActivityDetailsWelshLength(activity: BusinessActivityData, config: WelshVerificationConfig): Unit = {
    logStep("I add business activity details")
    SecondBusinessActivity.verifyPageTitle(SecondBusinessActivity.pageTitle)
    SecondBusinessActivity.clickLinkByPartialText("CYM")
    SecondBusinessActivity.enterSecondBusinessActivityCode("12345")
    //      WelshPageVerifier.verifyOnly(
    //        "RA2.5.2",
    //        SecondBusinessActivity,
    //        Set(
    //          "businessActivityCodeTwo.error.length"
    //        ),
    //        Some("length_RA2.5.2_second_business_activity_welsh.png")
    //      )
    SecondBusinessActivity.clickLinkByPartialText("ENG")
    SecondBusinessActivity.enterSecondBusinessActivityCode(activity.secondSicCode)

    AddSecondBusinessActivity.verifyPageTitle(AddSecondBusinessActivity.pageTitle)
    AddSecondBusinessActivity.continueAsYes()

    ThirdBusinessActivity.verifyPageTitle(ThirdBusinessActivity.pageTitle)
    ThirdBusinessActivity.clickLinkByPartialText("CYM")
    ThirdBusinessActivity.enterThirdBusinessActivityCode("12345")
    //      WelshPageVerifier.verifyOnly(
    //        "RA2.5.3",
    //        ThirdBusinessActivity,
    //        Set(
    //          "businessActivityCodeThree.error.length"
    //        ),
    //        Some("length_RA2.5.3_third_business_activity_welsh.png")
    //      )
    ThirdBusinessActivity.clickLinkByPartialText("ENG")
    ThirdBusinessActivity.enterThirdBusinessActivityCode(activity.thirdSicCode)

    AddThirdBusinessActivity.verifyPageTitle(AddThirdBusinessActivity.pageTitle)
    AddThirdBusinessActivity.continue()
  }

  def checkClaimDetailsWelsh(config: WelshVerificationConfig): Unit = {
    logStep("I check claim details")
    CheckYourClaimDetails.verifyPageTitle(CheckYourClaimDetails.pageTitle)
    CheckYourClaimDetails.clickLinkByPartialText("CYM")
    //      WelshPageVerifier.verify("RA4.0", CheckYourClaimDetails, Some("required_RA4.0_check_your_claim_details_welsh.png"))
    CheckYourClaimDetails.clickLinkByPartialText("ENG")
  }

  def saveClaimDetailsWelsh(config: WelshVerificationConfig): Unit = {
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

  def changeClaimDetailsRemoveSicCodesAfterSaveWelsh(config: WelshVerificationConfig): Unit = {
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

}
