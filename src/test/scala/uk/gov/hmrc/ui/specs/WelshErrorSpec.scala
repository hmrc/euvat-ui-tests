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
import uk.gov.hmrc.ui.flows.TestData.{austriaClaim, croatiaClaim, requiredWelshPagesAustria}
import uk.gov.hmrc.ui.flows.{ClaimFlows, ClaimFlowsWelsh}
import uk.gov.hmrc.ui.tags.*
import uk.gov.hmrc.ui.utils.{DatabaseHelper, MongoHelper}

class WelshErrorSpec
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
    with ClaimFlowsWelsh {

  override def beforeEach(): Unit = {
    super.beforeEach()
    dropMongoCollections()
    cleanupDatabaseIfNotStub()
  }

  Feature("Error and warning message validation check - New claim") {

    Scenario("01 - Validate start date is before end date", Welsh) {
      loginAndOpenClaim("999900002")
      addClaimDetailsErrors(croatiaClaim)
      validateStartDateBeforeEndDate(croatiaClaim, requiredWelshPagesAustria)
      clickSignOut(Driver.instance)
    }

    Scenario("01 - Validate refund dates in same calendar year", Welsh) {
      loginAndOpenClaim("999900002")
      addClaimDetailsErrors(croatiaClaim)
      validateSameCalendarYear(croatiaClaim, requiredWelshPagesAustria)
      clickSignOut(Driver.instance)
    }

//    Scenario("01 - Validate 30th September Rule", Welsh) {
//      loginAndOpenClaim("999900002")
//      addClaimDetailsErrors(croatiaClaim)
//      validate30thSeptemberRule(croatiaClaim, requiredWelshPagesAustria)
//      clickSignOut(Driver.instance)
//    }

//    Scenario("01 - Refund period end date must be in past", Welsh) {
//      loginAndOpenClaim("999900002")
//      addClaimDetailsErrors(croatiaClaim)
//      validateEndDateInPast(croatiaClaim, requiredWelshPagesAustria)
//      clickSignOut(Driver.instance)
//    }

    Scenario("02 - Validate a duplicate draft refund from the EU member state page in Welsh", Welsh) {
      loginAndOpenClaim("999900003")
      addClaimDetailsWelshDuplicateDraft(austriaClaim, requiredWelshPagesAustria)
      clickSignOut(Driver.instance)
    }

    Scenario("01 - Validate start date if registered for VAT during the first quarter", Welsh) {
      loginAndOpenClaim("999900002")
      addClaimDetailsErrors(croatiaClaim)
      validateStartDateFirstQuarter(croatiaClaim, requiredWelshPagesAustria)
      clickSignOut(Driver.instance)
    }

    Scenario("03 - Validate start date if not registered for VAT during the first quarter", Welsh) {
      //      VatRegDate (01/05/2026) VatDeregDate (31/07/2026)
      loginAndOpenClaim("999900004")
      addClaimDetailsErrors(croatiaClaim)
      validateVATRegDateNotFirstQuarter(croatiaClaim, requiredWelshPagesAustria)
      clickSignOut(Driver.instance)
    }

    Scenario("04 - Validate VAT deregistration date", Welsh) {
      //      VatRegDate (01/05/2026) VatDeregDate (31/07/2026)
      loginAndOpenClaim("999900004")
      addClaimDetailsErrors(croatiaClaim)
      validateVATDeregistrationDate(croatiaClaim, requiredWelshPagesAustria)
      clickSignOut(Driver.instance)
    }
  }
}
