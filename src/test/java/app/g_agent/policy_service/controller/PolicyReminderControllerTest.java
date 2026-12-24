package app.g_agent.policy_service.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import app.g_agent.policy_service.service.PolicyService;

class PolicyReminderControllerTest {
	private PolicyService service;
	private MockMvc mvc;

	@BeforeEach
	void setup() {
		service = org.mockito.Mockito.mock(PolicyService.class);
		PolicyController controller = new PolicyController();
		ReflectionTestUtils.setField(controller, "policyService", service);
		mvc = MockMvcBuilders.standaloneSetup(controller).build();
	}

	@Test
	void countsIsoDateRange() throws Exception {
		LocalDate from = LocalDate.of(2026, 12, 24);
		LocalDate to = from.plusDays(14);
		when(service.countPoliciesExpiringBetween(any(), eq(from), eq(to))).thenReturn(3L);
		mvc.perform(get("/api/v1/policy/reminders/expiring-count")
				.param("from", from.toString()).param("to", to.toString()))
				.andExpect(status().isOk()).andExpect(content().string("3"));
	}

	@Test
	void rejectsInvertedDateRange() throws Exception {
		mvc.perform(get("/api/v1/policy/reminders/expiring-count")
				.param("from", "2026-12-25").param("to", "2026-12-24"))
				.andExpect(status().isBadRequest());
		verifyNoInteractions(service);
	}
}
