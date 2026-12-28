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
import uk.gov.hmrc.ui.utils.FlowLogging

trait ErrorFlows extends FlowLogging {

  def addClaimDetailsErrors(data: ClaimData): Unit = {
    logStep("I add member state for refund period validation")
    ClaimAnEUVATRefund.start()
    MakeEuvatClaim.verifyPageTitle(MakeEuvatClaim.pageTitle)
    MakeEuvatClaim.clickLinkByText("Claim details")
    EUMemberState.verifyPageTitle(EUMemberState.pageTitle)
    EUMemberState.selectCountry(data.country)

    data.language.foreach { lang =>
      Language.verifyPageTitle(Language.pageTitle)
      Language.selectLanguage(lang)
    }
  }

  def validateRefundStartAndEndDates(): Unit = {
    RefundPeriod.verifyPageTitle(RefundPeriod.pageTitle)
    RefundPeriod.submitRefundPeriodUsingDynamicValidYear("02", "01")
    RefundPeriod.errorSummaryDisplayed("Refund period start date must be earlier than the refund period end date")
    RefundPeriod.errorMessageDisplayed("Refund period start date must be earlier than the refund period end date")

//    Refund period too short
    RefundPeriod.submitRefundPeriodUsingDynamicValidYear("01", "02")
    CheckRefundTooShort.verifyPageTitle(CheckRefundTooShort.pageTitle)
    CheckRefundTooShort.textDisplayed(
      CheckRefundTooShort.checkRefundPeriodTooShort()
    )
    CheckRefundTooShort.clickLinkByText("No, change the refund period")

    RefundPeriod.submitRefundPeriodUsingStartLastYear("01", "02")
    RefundPeriod.errorSummaryDisplayed("Refund period start date and end date must be in the same calendar year")
    RefundPeriod.errorMessageDisplayed("Refund period start date and end date must be in the same calendar year")

//    30 September rule
    RefundPeriod.submitRefundPeriodUsingTwoYearsAgo("01", "03")
    if (RefundPeriod.isOnOrBefore30September()) {
      CheckRefundStartDate.verifyPageTitle(CheckRefundStartDate.pageTitle)
      CheckRefundStartDate.textDisplayed(
        CheckRefundStartDate.checkRefundStartDateMessageUsingTwoYearsAgo("01")
      )
      CheckRefundStartDate.clickLinkByText("No, change the start date")
    } else {
      CheckRefundStartDate.verifyPageTitle(CheckRefundStartDate.pageTitle)
      CheckRefundStartDate.textDisplayed(
        CheckRefundStartDate.checkRefundStartDateMessageUsingTwoYearsAgoAndCurrentYear("01")
      )
      CheckRefundStartDate.clickLinkByText("No, change the start date")
    }

    RefundPeriod.verifyPageTitle(RefundPeriod.pageTitle)
    RefundPeriod.submitRefundPeriod("01", "2023", "03", "2023")
    RefundPeriod.errorSummaryDisplayed(
      "Refund period start date must be after the VAT registration date if you registered for VAT during the first quarter"
    )
    RefundPeriod.errorMessageDisplayed(
      "Refund period start date must be after the VAT registration date if you registered for VAT during the first quarter"
    )

//    End date must be in the past
    RefundPeriod.submitRefundPeriodUsingNextYear("06", "12")
    CheckRefundEndDate.verifyPageTitle(CheckRefundEndDate.pageTitle)
    CheckRefundEndDate.textDisplayed(
      CheckRefundEndDate.checkRefundEndDateMessageUsingNextYear("12")
    )
    CheckRefundEndDate.continue()
    ContactDetails.verifyPageTitle(ContactDetails.pageTitle)
  }

  def validateDuplicateDraft(): Unit = {
    EUMemberState.errorSummaryDisplayed("You cannot have more than one draft claim for each EU member state")
    EUMemberState.errorMessageDisplayed("You cannot have more than one draft claim for each EU member state")
  }

  def validateVATRegPeriod(): Unit = {
    RefundPeriod.verifyPageTitle(RefundPeriod.pageTitle)
    RefundPeriod.submitRefundPeriod("01", "2026", "07", "2026")
    RefundPeriod.errorSummaryDisplayed(
      "Refund period start date must be within three months before or anytime after the VAT registration date if you did not register for VAT during the first quarter"
    )
    RefundPeriod.errorMessageDisplayed(
      "Refund period start date must be within three months before or anytime after the VAT registration date if you did not register for VAT during the first quarter"
    )
    RefundPeriod.submitRefundPeriod("05", "2026", "08", "2026")
    RefundPeriod.errorSummaryDisplayed(
      "Refund period end date must not be after the VAT deregistration date"
    )
    RefundPeriod.errorMessageDisplayed(
      "Refund period end date must not be after the VAT deregistration date"
    )
  }

}
