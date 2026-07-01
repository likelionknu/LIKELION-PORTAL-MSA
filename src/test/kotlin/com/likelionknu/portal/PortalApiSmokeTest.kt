package com.likelionknu.portal

import com.fasterxml.jackson.databind.ObjectMapper
import com.likelionknu.portal.client.AuthFeignClient
import com.likelionknu.portal.client.dto.AuthApiResponse
import com.likelionknu.portal.client.dto.AuthUserDto
import com.likelionknu.portal.user.data.entity.PortalUser
import com.likelionknu.portal.user.data.repository.PortalUserRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PortalApiSmokeTest {

    @Autowired lateinit var mockMvc: MockMvc
    @Autowired lateinit var objectMapper: ObjectMapper
    @Autowired lateinit var portalUserRepository: PortalUserRepository

    @MockitoBean lateinit var authFeignClient: AuthFeignClient

    private val adminEmail = "admin@test.com"
    private val memberEmail = "member@test.com"
    private val otherEmail = "other@test.com"

    @BeforeEach
    fun setUp() {
        portalUserRepository.save(PortalUser(authEmail = adminEmail))
        portalUserRepository.save(PortalUser(authEmail = memberEmail))
        portalUserRepository.save(PortalUser(authEmail = otherEmail))

        Mockito.`when`(authFeignClient.getUserDetail(adminEmail))
            .thenReturn(AuthApiResponse(success = true, data = AuthUserDto(userRole = "ADMIN", email = adminEmail)))
        Mockito.`when`(authFeignClient.getUserDetail(memberEmail))
            .thenReturn(AuthApiResponse(success = true, data = AuthUserDto(userRole = "MEMBER", email = memberEmail)))
    }

    private fun createNoticeAsAdmin(title: String = "테스트 공지"): Long {
        val body = objectMapper.writeValueAsString(mapOf("title" to title, "contentMd" to "본문", "isPinned" to false))
        val res = mockMvc.perform(
            post("/v1/notices").header("X-User-Email", adminEmail)
                .contentType(MediaType.APPLICATION_JSON).content(body)
        ).andExpect(status().isOk).andReturn()
        return objectMapper.readTree(res.response.contentAsByteArray).get("data").get("id").asLong()
    }

    @Test
    fun `설정 조회는 기본값을 만들고 수정이 반영된다`() {
        mockMvc.perform(get("/v1/users/settings").header("X-User-Email", memberEmail))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.theme").value("SYSTEM"))
            .andExpect(jsonPath("$.data.language").value("ko"))

        val body = objectMapper.writeValueAsString(
            mapOf("theme" to "DARK", "language" to "en", "notifyNotice" to false, "notifyProject" to true, "notifyEmail" to true)
        )
        mockMvc.perform(
            put("/v1/users/settings").header("X-User-Email", memberEmail)
                .contentType(MediaType.APPLICATION_JSON).content(body)
        ).andExpect(status().isOk)
            .andExpect(jsonPath("$.data.theme").value("DARK"))
            .andExpect(jsonPath("$.data.notifyNotice").value(false))
    }

    @Test
    fun `관리자만 공지를 작성할 수 있다`() {
        createNoticeAsAdmin()

        val body = objectMapper.writeValueAsString(mapOf("title" to "차단", "contentMd" to "x", "isPinned" to false))
        mockMvc.perform(
            post("/v1/notices").header("X-User-Email", memberEmail)
                .contentType(MediaType.APPLICATION_JSON).content(body)
        ).andExpect(status().isForbidden)
    }

    @Test
    fun `공지 작성 시 작성자를 제외한 유저에게 알림이 fan-out 된다`() {
        createNoticeAsAdmin()

        // 다른 유저는 알림 1개 수신
        mockMvc.perform(get("/v1/notifications").header("X-User-Email", otherEmail))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.unreadCount").value(1))
            .andExpect(jsonPath("$.data.notifications[0].type").value("NOTICE"))

        // 작성자(관리자)는 제외 → 알림 없음
        mockMvc.perform(get("/v1/notifications").header("X-User-Email", adminEmail))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.unreadCount").value(0))
    }

    @Test
    fun `공지 상세 재조회 시 조회수는 중복 증가하지 않는다`() {
        val id = createNoticeAsAdmin()

        mockMvc.perform(get("/v1/notices/$id").header("X-User-Email", otherEmail))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.views").value(1))

        mockMvc.perform(get("/v1/notices/$id").header("X-User-Email", otherEmail))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.views").value(1))
    }

    @Test
    fun `문서 삭제는 소프트 삭제이며 목록과 상세에서 사라진다`() {
        val body = objectMapper.writeValueAsString(
            mapOf("title" to "규칙", "category" to "REGULATION", "bodyMd" to "본문", "pinned" to false)
        )
        val res = mockMvc.perform(
            post("/v1/documents").header("X-User-Email", adminEmail)
                .contentType(MediaType.APPLICATION_JSON).content(body)
        ).andExpect(status().isOk).andReturn()
        val id = objectMapper.readTree(res.response.contentAsByteArray).get("data").get("id").asLong()

        mockMvc.perform(get("/v1/documents"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.length()").value(1))

        mockMvc.perform(delete("/v1/documents/$id").header("X-User-Email", adminEmail))
            .andExpect(status().isOk)

        mockMvc.perform(get("/v1/documents"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.length()").value(0))

        mockMvc.perform(get("/v1/documents/$id"))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `프로젝트 등록 후 숨기면 목록에서 제외된다`() {
        val body = objectMapper.writeValueAsString(
            mapOf("title" to "프로젝트", "summary" to "요약", "category" to "WEB", "tags" to listOf("React"))
        )
        val res = mockMvc.perform(
            post("/v1/projects").header("X-User-Email", memberEmail)
                .contentType(MediaType.APPLICATION_JSON).content(body)
        ).andExpect(status().isOk).andReturn()
        val id = objectMapper.readTree(res.response.contentAsByteArray).get("data").get("id").asLong()

        mockMvc.perform(get("/v1/projects"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.content.length()").value(1))

        mockMvc.perform(put("/v1/projects/$id/hide").header("X-User-Email", adminEmail))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.hidden").value(true))

        mockMvc.perform(get("/v1/projects"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.content.length()").value(0))
    }
}
