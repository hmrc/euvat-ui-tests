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
import uk.gov.hmrc.ui.utils.*

trait ManageClaimFlows extends FlowLogging {

  def loginAndManageClaim(vrn: String): Unit = {
    logStep("I login and manage a claim")
    AuthorityWizard.login("Organisation", vrn)
    ClaimAnEUVATRefund.verifyPageTitle(ClaimAnEUVATRefund.pageTitle)
  }

  def viewSubmittedClaim(): Unit = {
    logStep("I view a submitted claim for Finland")
//    ClaimAnEUVATRefund.clickClaimActionLink("Finland", "GB0000000000000789", "Submitted", "View")
    ClaimAnEUVATRefund.clickClaimActionLink("Finland", "GB0000000000000108", "Submitted", "View")
//    ClaimSummary.verifyPageTitle(ClaimSummary.pageTitle)
//    ClaimSummary.clickActionLinkByColumn("Purchases and imports", "View")
//    ViewPurchaseAndImportsSummary.verifyPageTitle(ViewPurchaseAndImportsSummary.pageTitle)
  }

  def amendSubmittedClaim(): Unit = {
    logStep("I amend a submitted claim for Finland")
//    ClaimAnEUVATRefund.clickClaimActionLink("Finland", "GB0000000000000789", "Submitted", "Amend")
    ClaimAnEUVATRefund.clickClaimActionLink("Finland", "GB0000000000000108", "Submitted", "Amend")
  }

  def viewInProgressClaim(): Unit = {
    logStep("I view an in-progress claim for Latvia")
    ClaimAnEUVATRefund.clickClaimActionLink("Latvia", "Details not added", "In progress", "View")
  }

  def deleteInProgressClaim(): Unit = {
    logStep("I delete an in-progress claim for Latvia")
    ClaimAnEUVATRefund.clickClaimActionLink("Latvia", "Details not added", "In progress", "Delete")
  }

  def viewAmendInProgressClaim(): Unit = {
    logStep("I view an amend in-progress claim for Sweden")
//    ClaimAnEUVATRefund.clickClaimActionLink("Sweden", "GB0000000000000567", "Amend in progress", "View")
    ClaimAnEUVATRefund.clickClaimActionLink("Sweden", "XI0000000001568048", "Amend in progress", "Delete")
  }

  def deleteAmendInProgressClaim(): Unit = {
    logStep("I delete an amend in-progress claim for Sweden")
//    ClaimAnEUVATRefund.clickClaimActionLink("Sweden", "GB0000000000000567", "Amend in progress", "Delete")
    ClaimAnEUVATRefund.clickClaimActionLink("Sweden", "XI0000000001568048", "Amend in progress", "Delete")
  }

}
