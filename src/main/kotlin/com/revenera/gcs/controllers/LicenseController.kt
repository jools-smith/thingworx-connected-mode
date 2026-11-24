package com.revenera.gcs.controllers

import IdentityClient
import com.flexnet.licensing.client.ILicensing
import com.flexnet.licensing.client.LicensingFactory
import com.flexnet.lm.net.Comm
import com.revenera.gcs.controllers.model.ActivationRequest
import com.revenera.gcs.controllers.model.HostId
import com.revenera.gcs.controllers.model.LicenseFeature
import com.revenera.gcs.controllers.model.PreviewRequest
import com.revenera.gcs.controllers.model.PreviewResponse
import jakarta.annotation.PostConstruct
import jakarta.annotation.PreDestroy
import org.slf4j.LoggerFactory
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.client.RestClient

@RestController
@RequestMapping("/thingworx")
class LicenseController(
    val properties: ApplicationProperties) {
    private val logger = LoggerFactory.getLogger(LicenseController::class.java)

    private val soapClient = SoapClient(
        properties.soapAction,
        properties.accessToken
    )

    private val urlManager = UrlManager(
        properties.producer
    )

    @GetMapping("/account/{accountId}")
    fun getAccountDetails(@PathVariable accountId: String): Any {

        val envelope =
            """
            <?xml version="1.0" encoding="utf-8"?>
            <soapenv:Envelope
                xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                xmlns:urn="urn:v10.fne.webservices.operations.flexnet.com">
              <soapenv:Header/>
              <soapenv:Body>
                <urn:getAutoProvisionedServerRequest>
                  <urn:acctName>$accountId</urn:acctName>
                </urn:getAutoProvisionedServerRequest>
              </soapenv:Body>
            </soapenv:Envelope>
            """

        val response = soapClient.call(
            urlManager.soap(properties.manageDeviceService), envelope)

        logger.info("Status: ${response.statusCode}")
        logger.info("Content-Type: ${response.headers.contentType}")

        return ResponseEntity
            .ok()
            .contentType(MediaType.APPLICATION_XML)
            .body(response.body)
    }

    @GetMapping("/server/{clsid}/hostid/{hostid}")
    fun getFeatures(@PathVariable clsid: String, @PathVariable hostid: String): Any {

        val payload = PreviewRequest(
            hostId = HostId(
                value = hostid
            )
        )

        val client = RestClient.create(urlManager.cmapi(clsid))

        val response = client.post()
            .uri("/preview_request")
            .header("Authorization", "Bearer ${properties.serverJwt}")
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON)
            .body(payload)
            .retrieve()
            .toEntity(PreviewResponse::class.java)

        logger.info("Status: {}", response.statusCode)
        logger.info("Response: {}", response.body)

        return ResponseEntity
            .ok()
            .contentType(MediaType.APPLICATION_JSON)
            .body(response)
    }

    @PostMapping("/server/{clsid}/hostid/{hostid}")
    fun activateFeatures(
        @RequestBody features: List<LicenseFeature>,
        @PathVariable clsid: String,
        @PathVariable hostid: String): Any {

        val payload = ActivationRequest(
            hostId = HostId(
                value = hostid
            ),
            borrowInterval = "30d",
            incremental = false,
            partial = false,
            features = features
        )

        val client = RestClient.create(urlManager.cmapi(clsid))

        val response = client.post()
            .uri("/access_request")
            .header("Authorization", "Bearer ${properties.serverJwt}")
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON)
            .body(payload)
            .retrieve()
            .toEntity(Any::class.java)

        logger.info("Status: {}", response.statusCode)
        logger.info("Response: {}", response.body)

        return ResponseEntity
            .ok()
            .contentType(MediaType.APPLICATION_JSON)
            .body(response)
    }

    private fun <T> withLicensing(
        hostId: String,
        block: (ILicensing) -> T): T {

        val licensing = LicensingFactory.getLicensing(
            IdentityClient.IDENTITY_DATA,
            null,
            hostId
        )

        licensing.licenseManager.setHostName("Test")
        licensing.licenseManager.setHostType("FLX_CLIENT")

        licensing.use { licensing ->
            return block(licensing)
        }
    }

    @PostMapping("/server/{clsid}/hostid/{hostid}/license")
    fun postLicense(
        @PathVariable clsid: String,
        @PathVariable hostid: String): ByteArray = withLicensing(hostid) { licensing ->

        val options = licensing.licenseManager
            .createCapabilityRequestOptions()
            .apply {
                setIncremental(true)
            }

        val request = licensing.licenseManager
            .generateCapabilityRequest(options)

        Comm
            .getHttpInstance(urlManager.server(clsid))
            .sendBinaryMessage(request)
    }


    @GetMapping("/server/{clsid}/hostid/{hostid}")
    fun getLicense(
        @PathVariable clsid: String,
        @PathVariable hostid: String): Any = withLicensing(hostid) { licensing ->

        licensing.version
    }

    @PostConstruct
    fun postConstruct() {
        logger.info("Starting ${LicenseController::class.java}")
        logger.info("Token: ${soapClient.accessToken}")
        logger.info("Soap Action: ${soapClient.soapAction}")
        logger.info("MDS: ${properties.manageDeviceService}")
        logger.info("MDS: ${properties.entitlementOrderService}")
    }

    @PreDestroy
    fun preDestroy() {
        logger.info("Stopping ${LicenseController::class.java}")
    }
}