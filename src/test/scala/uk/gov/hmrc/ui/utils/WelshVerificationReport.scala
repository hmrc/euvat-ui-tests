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

package uk.gov.hmrc.ui.utils

import scala.collection.mutable.ListBuffer

final case class WelshVerificationResult(
                                          sheetName: String,
                                          key: String,
                                          expected: String,
                                          actual: String,
                                          status: String,
                                          notes: String,
                                          screenshotPath: String = ""
                                        )

object WelshVerificationReport {

  private val results = ListBuffer.empty[WelshVerificationResult]

  def add(result: WelshVerificationResult): Unit =
    results += result

  def all: List[WelshVerificationResult] =
    results.toList

  def clear(): Unit =
    results.clear()

  def hasFailures: Boolean =
    results.exists(_.status != "PASS")
}