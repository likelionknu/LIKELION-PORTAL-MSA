package com.likelionknu.portal.project.service

import com.likelionknu.portal.common.exception.BadRequestException
import com.likelionknu.portal.common.s3.AwsProperties
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.core.sync.RequestBody
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.PutObjectRequest
import java.util.UUID

/**
 * 프로젝트 대표 이미지를 S3에 업로드하고 최종 URL을 돌려준다.
 * 프론트가 이 URL을 thumbnailUrl 로 등록/수정 요청에 담아 보낸다.
 */
@Service
class ProjectImageService(
    private val awsProperties: AwsProperties,
) {

    // AWS 키가 없어도 앱이 뜨도록, 실제 업로드 시점에 생성한다.
    private val s3Client: S3Client by lazy {
        S3Client.builder()
            .region(Region.of(awsProperties.region))
            .credentialsProvider(
                StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(
                        awsProperties.credentials.accessKey,
                        awsProperties.credentials.secretKey,
                    )
                )
            )
            .build()
    }

    companion object {
        private val ALLOWED_CONTENT_TYPES = setOf("image/png", "image/jpeg", "image/jpg")
        private const val MAX_SIZE_BYTES = 5L * 1024 * 1024 // 5MB
        private const val KEY_PREFIX = "project-thumbnails/" // 이캠 파일과 분리
    }

    fun upload(file: MultipartFile): String {
        if (file.isEmpty) {
            throw BadRequestException("업로드할 파일이 비어 있습니다.")
        }
        val contentType = file.contentType ?: ""
        if (contentType !in ALLOWED_CONTENT_TYPES) {
            throw BadRequestException("이미지는 png/jpg만 업로드할 수 있습니다.")
        }
        if (file.size > MAX_SIZE_BYTES) {
            throw BadRequestException("이미지는 5MB 이하여야 합니다.")
        }

        val key = KEY_PREFIX + UUID.randomUUID() + extractExtension(file.originalFilename)
        val bucket = awsProperties.s3.bucket

        val putRequest = PutObjectRequest.builder()
            .bucket(bucket)
            .key(key)
            .contentType(contentType)
            .build()

        s3Client.putObject(putRequest, RequestBody.fromInputStream(file.inputStream, file.size))

        return "https://%s.s3.%s.amazonaws.com/%s".format(bucket, awsProperties.region, key)
    }

    private fun extractExtension(fileName: String?): String {
        if (fileName.isNullOrBlank()) return ""
        val index = fileName.lastIndexOf(".")
        return if (index == -1) "" else fileName.substring(index).lowercase()
    }
}
