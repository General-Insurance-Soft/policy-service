package app.g_agent.policy_service.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import app.g_agent.policy_service.model.Policy;
import app.g_agent.policy_service.repository.PolicyDocumentRepository;
import app.g_agent.policy_service.repository.PolicyRepository;
import jakarta.servlet.http.HttpServletRequest;

@ExtendWith(MockitoExtension.class)
class PolicyExpiryReminderTest {

    @Mock
    private PolicyRepository repository;
    @Mock
    private PolicyDocumentRepository documentRepository;
    @Mock
    private JwtService jwtService;
    @Mock
    private HttpServletRequest request;

    private PolicyService service;

    @BeforeEach
    void setUp() {
        service = new PolicyService(repository, documentRepository, jwtService);
    }

    @Test
    void retrievesExpiringPoliciesForTheAuthenticatedOrganization() throws Exception {
        LocalDate expiry = LocalDate.of(2026, 12, 24);
        Policy policy = new Policy();
        policy.setId(15L);
        policy.setContactId(21L);
        policy.setPolicyNumber("POL-15");
        policy.setEndDate(expiry);
        when(jwtService.getJWT(request)).thenReturn("token");
        when(jwtService.getTokenValue("token", "organization-id")).thenReturn(7L);
        when(repository.findByCompanyIdAndEndDate(7L, expiry)).thenReturn(List.of(policy));

        var result = service.getPoliciesExpiringOn(request, expiry);

        assertEquals(1, result.size());
        assertEquals(15L, result.get(0).getId());
        assertEquals(21L, result.get(0).getContactId());
        assertEquals("POL-15", result.get(0).getPolicyNumber());
        assertEquals(expiry, result.get(0).getEndDate());
        verify(repository).findByCompanyIdAndEndDate(7L, expiry);
    }

    @Test
    void propagatesMissingAuthenticationWithoutQueryingPolicies() throws Exception {
        when(jwtService.getJWT(request)).thenThrow(new Exception("No JWT token passed"));

        assertThrows(Exception.class, () -> service.getPoliciesExpiringOn(request, LocalDate.of(2026, 12, 24)));
        verifyNoInteractions(repository);
    }

    @Test
    void countsExpiringPoliciesWithinTheRequestedOrganizationAndRange() throws Exception {
        LocalDate from = LocalDate.of(2026, 12, 24);
        LocalDate to = from.plusDays(14);
        when(jwtService.getJWT(request)).thenReturn("token");
        when(jwtService.getTokenValue("token", "organization-id")).thenReturn(7L);
        when(repository.countByCompanyIdAndStartDateLessThanEqualAndEndDateBetween(7L, to, from, to))
                .thenReturn(3L);

        assertEquals(3L, service.countPoliciesExpiringBetween(request, from, to));
    }
}
