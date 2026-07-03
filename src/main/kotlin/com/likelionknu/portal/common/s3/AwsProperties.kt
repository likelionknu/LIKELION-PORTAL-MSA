package com.likelionknu.portal.common.s3

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "cloud.aws")
data class AwsProperties(
    val region: String = "",
    val s3: S3 = S3(),
    val credentials: Credentials = Credentials(),
) {
    data class S3(val bucket: String = "")

    data class Credentials(
        val accessKey: String = "",
        val secretKey: String = "",
    )
}
