package com.likelionknu.portal.common.s3

import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Configuration

/** cloud.aws.* 프로퍼티 바인딩만 활성화한다. S3Client는 실제 업로드 시점에 생성한다. */
@Configuration
@EnableConfigurationProperties(AwsProperties::class)
class S3Config
