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

import org.scalatest.featurespec.AnyFeatureSpec
import org.scalatest.matchers.should.Matchers
import org.scalatest.{Assertion, Canceled, Outcome}
import play.api.libs.json.{JsObject, Json}
import play.api.libs.ws.StandaloneWSResponse
import uk.gov.hmrc.ui.conf.TestConfiguration
import uk.gov.hmrc.ui.helpers.{AuthSessionSupport, InternalAuthTokenSetup}

import scala.concurrent.Await
import scala.concurrent.duration.*

class ClientDetailsSpec extends AnyFeatureSpec with Matchers with AuthSessionSupport with InternalAuthTokenSetup {
  private val asaPath = "agent-services"
  private val btaPath = "business-tax-account"
  private val timeout = 30.seconds

  private val zReference                   = "Z1234"
  private val invalidZReference            = "z1234"
  private val notFoundZReference           = "Z0404"
  private val upstreamErrorZReference      = "Z0500"
  private val serviceUnavailableZReference = "Z0503"
  private val companyName                  = "Test Isa Manager Ltd"
  private val fcaNumber                    = "123456"

  private val organisationDetailsField    = "organisationDetails"
  private val fcaNumberField              = "fcaNumber"
  private val errorCodeField              = "code"
  private val errorMessageField           = "message"
  private val missingClientDetailsMessage = "Required client details are missing"

  private val okStatus                  = 200
  private val badRequestStatus          = 400
  private val unauthorizedStatus        = 401
  private val forbiddenStatus           = 403
  private val notFoundStatus            = 404
  private val internalServerErrorStatus = 500

  private lazy val internalAuthToken = Some(ensureAsaInternalAuthToken())

  override protected def withFixture(test: NoArgTest): Outcome =
    if (TestConfiguration.env == "local") {
      super.withFixture(test)
    } else {
      Canceled("Client-details tests require the local disa-account services")
    }

  Feature("Agent Services Account (ASA) client details") {
    Scenario("Returns only the company name and FCA number to an authorised service") {
      assertJsonResponse(
        clientDetails(asaPath, zReference, internalAuthToken),
        okStatus,
        Json.obj("businessName" -> companyName, fcaNumberField -> fcaNumber)
      )
    }

    Scenario(s"Returns $unauthorizedStatus when the internal-auth token is missing") {
      clientDetails(asaPath, zReference, None).status shouldBe unauthorizedStatus
    }

    Seq(
      (
        "the Z-Ref format is invalid",
        invalidZReference,
        badRequestStatus,
        "Invalid Z-Ref: expected Z followed by four or six digits"
      ),
      ("the client is not registered", notFoundZReference, notFoundStatus, "Client not found in ETMP"),
      ("the company name is missing", "Z0501", internalServerErrorStatus, missingClientDetailsMessage),
      ("the FCA number is missing", "Z0502", internalServerErrorStatus, missingClientDetailsMessage),
      (
        "ETMP returns an error",
        upstreamErrorZReference,
        internalServerErrorStatus,
        "Error retrieving client details from ETMP"
      )
    ).foreach { case (reason, reference, status, message) =>
      Scenario(s"Returns $status when $reason") {
        assertJsonResponse(
          clientDetails(asaPath, reference, internalAuthToken),
          status,
          Json.obj(errorMessageField -> message)
        )
      }
    }
  }

  Feature("Business Tax Account (BTA) client details") {
    Scenario("Returns registration details for the organisation's active DISA enrolment") {
      val token    = createOrganisationUserBearerToken(zReference)
      val response = clientDetails(btaPath, zReference, Some(token))
      response.status shouldBe okStatus
      val details = Json.parse(response.body)
      (details \ organisationDetailsField \ "zRefNumber").as[String]   shouldBe zReference
      (details \ organisationDetailsField \ fcaNumberField).as[String] shouldBe fcaNumber
      (details \ "businessVerification" \ "companyName").as[String]    shouldBe companyName
      (details \ "isaProductsChangeUnderReview").as[Boolean]           shouldBe false
    }

    Scenario(s"Returns $unauthorizedStatus when the bearer token is missing") {
      assertJsonResponse(
        clientDetails(btaPath, zReference, None),
        unauthorizedStatus,
        Json.obj(errorCodeField -> "UNAUTHORIZED", errorMessageField -> "Authentication is required")
      )
    }

    Scenario(s"Returns $unauthorizedStatus for an individual with a matching DISA enrolment") {
      val token = createIndividualUserBearerToken(zReference)
      assertJsonResponse(
        clientDetails(btaPath, zReference, Some(token)),
        unauthorizedStatus,
        Json.obj(errorCodeField -> "USER_IS_NOT_AN_ORGANISATION", errorMessageField -> "User is not an Organisation")
      )
    }

    Seq(
      ("the enrolment is for a different Z-Reference", "Z5678", activeEnrolmentState),
      ("the matching enrolment is inactive", zReference, "NotYetActivated")
    ).foreach { case (reason, requestedReference, enrolmentState) =>
      Scenario(s"Returns $forbiddenStatus when $reason") {
        val token = createOrganisationUserBearerToken(zReference, enrolmentState = enrolmentState)
        assertJsonResponse(
          clientDetails(btaPath, requestedReference, Some(token)),
          forbiddenStatus,
          Json.obj(
            errorCodeField    -> "DISA_ENROLMENT_NOT_FOUND",
            errorMessageField -> "An active DISA enrolment matching the requested Z-Reference is required"
          )
        )
      }
    }

    Seq(
      (invalidZReference, zReference, badRequestStatus, "INVALID_ZREFERENCE_FORMAT", "Z-Reference format is invalid"),
      (
        notFoundZReference,
        notFoundZReference,
        notFoundStatus,
        "CLIENT_DETAILS_NOT_FOUND",
        "Client details were not found"
      ),
      (
        upstreamErrorZReference,
        upstreamErrorZReference,
        internalServerErrorStatus,
        "INTERNAL_SERVER_ERROR",
        "Internal server error"
      ),
      (
        serviceUnavailableZReference,
        serviceUnavailableZReference,
        503,
        "SERVICE_UNAVAILABLE",
        "Service is currently unavailable"
      )
    ).foreach { case (requestedReference, enrolledReference, status, code, message) =>
      Scenario(s"Returns $status ($code) for $requestedReference") {
        val token = createOrganisationUserBearerToken(enrolledReference)
        assertJsonResponse(
          clientDetails(btaPath, requestedReference, Some(token)),
          status,
          Json.obj(errorCodeField -> code, errorMessageField -> message)
        )
      }
    }
  }

  private def clientDetails(account: String, reference: String, authorization: Option[String]): StandaloneWSResponse = {
    val baseUrl = TestConfiguration.url("disa-account")
    val headers = authorization.toSeq.map(authorizationHeader -> _)
    Await.result(
      mkRequest(s"$baseUrl/client-details/$account/$reference")
        .withHttpHeaders(headers*)
        .withFollowRedirects(false)
        .withRequestTimeout(timeout)
        .get(),
      timeout
    )
  }

  private def assertJsonResponse(response: StandaloneWSResponse, status: Int, body: JsObject): Assertion = {
    response.status           shouldBe status
    Json.parse(response.body) shouldBe body
  }
}
