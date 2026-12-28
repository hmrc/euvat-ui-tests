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

  Feature("Validate Welsh content - Incorrect format") {

    Scenario("01 - Validate Welsh content", Welsh) {
      loginAndManageClaim("999900001")
      addClaimDetailsWelshFormat(croatiaClaim, formatWelshPages)
      saveClaimDetails()

      startPurchaseFlow()
      addFoodPurchaseFlow(croatiaClaim)
      addStandardInvoiceFlowWelshFormat(formatWelshPages)
      addPurchaseAmountFlowWelshFormat(formatWelshPages)

      clickSignOut(Driver.instance)
    }

    Scenario("02 - Validate Welsh content for Germany - Incorrect format", Welsh) {
      loginAndManageClaim("999900001")
      addClaimDetails(germanyClaim)
      saveClaimDetails()

      //      Not yet Welsh enabled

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
