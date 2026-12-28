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

package uk.gov.hmrc.ui.specs.welsh

import org.scalatest.*
import org.scalatest.featurespec.AnyFeatureSpec
import org.scalatest.verbs.ShouldVerb
import uk.gov.hmrc.selenium.webdriver.{Browser, Driver, ScreenshotOnFailure}
import uk.gov.hmrc.ui.flows.*
import uk.gov.hmrc.ui.flows.TestData.*
import uk.gov.hmrc.ui.flows.welsh.{ClaimFlowsWelsh, PurchaseFlowsWelsh}
import uk.gov.hmrc.ui.specs.BaseSpec
import uk.gov.hmrc.ui.tags.*
import uk.gov.hmrc.ui.utils.*
import uk.gov.hmrc.ui.utils.welsh.{WelshVerificationExcelWriter, WelshVerificationReport}

class WelshEmptyValidationSpec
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
    with ClaimFlows
    with ClaimFlowsWelsh
    with PurchaseFlows
    with PurchaseFlowsWelsh
    with ManageClaimFlows {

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

  Feature("Validate Welsh content") {

    Scenario("01 - Validate Welsh content - Required content", Welsh) {
      loginAndOpenClaimWelsh("999900001", requiredWelshPages)
      addClaimDetailsWelsh(croatiaClaim, requiredWelshPages)
      checkClaimDetailsWelsh(requiredWelshPages)
      saveClaimDetailsWelsh(requiredWelshPages)

//      startPurchaseFlowWelsh(requiredWelshPages)
//      addFoodPurchaseFlowWelsh(requiredWelshPagesEstonia)
//      duplicateVRNFlowWelsh(requiredWelshPagesEstonia)
//      addPurchaseCurrencyFlowWelsh(requiredWelshPagesEstonia)
//      vatWarningsPurchaseFlowWelsh(requiredWelshPagesEstonia)
//      checkYourPurchaseDetailsWelsh(requiredWelshPagesEstonia)
//      savePurchase()
//      summaryFlowYesWelsh(requiredWelshPagesEstonia)

//  Not yet Welsh enabled
//      addImportFlow()
//      addFoodImportFlow()
//      addSADFlow(sadRefData)
//      addImportCurrencyFlow()
//      addImportAmountFlow()
//
//      changeImportJourney()
//      saveImport()
//      summaryFlowNo()
//
//      startBankDetailsFlow()
//      addBankDetails(initialBankDetails)
//      saveBankDetails()
//      changeBankDetailsAfterSave(changedBankDetails)
//      saveBankDetails()
//
//      startSupportingDocumentsFlow()
//      addSupportingDocuments(supportingDocumentsYes)

      //      startSubmissionFlow() // To be enabled after Supporting Documents is complete
      clickSignOut(Driver.instance)
    }

    Scenario("02 - Validate Welsh content for Germany - Required content", Welsh) {
      loginAndManageClaim("999900001")
      addClaimDetails(germanyClaim)
      saveClaimDetails()

      startPurchaseFlowWelsh(requiredWelshPagesGermany)
      addOtherPurchaseFlowWelsh(requiredWelshPagesGermany)
      duplicateTIDFlowWelsh(requiredWelshPagesGermany)

//      Not yet Welsh enabled
//      addPurchaseAmountFlow()
//
//      changeTaxIdDetails()
//      savePurchase()
//      summaryFlowYes()
//
//      addImportFlow()
//      addOtherImportFlow()
//      addSADFlow(sadDocumentData)
//      addImportAmountFlow()
//      saveImport()
//      summaryFlowNo()
//
//      startBankDetailsFlow()
//      addBankDetails(initialBankDetails)
//      saveBankDetails()
//
//      startSupportingDocumentsFlow()
//      addSupportingDocuments(supportingDocumentsNo)
//
//      startSubmissionFlow()
      clickSignOut(Driver.instance)
    }
  }
}
