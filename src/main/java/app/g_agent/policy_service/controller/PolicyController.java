package app.g_agent.policy_service.controller;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.util.MultiValueMap;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import app.g_agent.policy_service.commons.Message;
import app.g_agent.policy_service.dto.PolicyDto;
import app.g_agent.policy_service.dto.PolicySearchResultDto;
import app.g_agent.policy_service.service.PolicyService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/policy")
@Validated
public class PolicyController {

    private static final Logger logger = LoggerFactory.getLogger(PolicyController.class);

    @Autowired
    PolicyService policyService;

    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> createPolicy(HttpServletRequest request,
            @RequestPart("data") @Valid PolicyDto data,
            @RequestPart("files") List<MultipartFile> files) {
        Message message = new Message();

        try {
            policyService.createPolicy(request, data, files);
        } catch (Exception ex) {
            message.setName("Error");
            message.setMessage(ex.getMessage());
            return ResponseEntity.status(403).body(message);
        }
        message.setName("Success");
        message.setMessage("Policy created successfully");
        return ResponseEntity.ok(message);
    }

    @PutMapping(value = "/update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updatePolicy(
            HttpServletRequest request,
            @RequestParam Long id,
            @RequestPart("data") @Valid PolicyDto data,
            @RequestPart("files") List<MultipartFile> files) {
        try {
            return policyService.updatePolicy(request, data, files, id);
        } catch (Exception ex) {
            return ResponseEntity.status(501).body("Error: " + ex.getMessage());
        }
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> deletePolicy(HttpServletRequest request, @RequestParam Long id) {
        Message message = new Message();

        try {
            policyService.deletePolicy(request, id);
        } catch (Exception ex) {
            message.setName("Error");
            message.setMessage(ex.getMessage());
            return ResponseEntity.status(403).body(message);
        }
        message.setName("Success");
        message.setMessage("Policy deleted successfully");
        return ResponseEntity.ok(message);
    }

    @GetMapping("/get")
    public ResponseEntity<?> getPolicy(HttpServletRequest request, @RequestParam Long id) {
        Message message = new Message();

        try {
            return ResponseEntity.ok(policyService.getPolicyByIdandOrg(request, id));
        } catch (Exception ex) {
            message.setName("Error");
            message.setMessage(ex.getMessage());
            return ResponseEntity.status(403).body(message);
        }
    }

    @GetMapping("/get-policies")
    public ResponseEntity<?> getProposals(
            HttpServletRequest request,
            @RequestHeader MultiValueMap<String, String> headers,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Message message = new Message();

        try {
            return ResponseEntity.ok(policyService.getPolicys(request, headers, page, size));
        } catch (Exception ex) {
            message.setMessage(ex.getMessage());
            return ResponseEntity.status(403).body(message);
        }
    }

    @GetMapping("/get-by-contact")
    public ResponseEntity<?> getPolicyByContact(HttpServletRequest request, @RequestParam Long id) {
        Message message = new Message();

        try {
            return ResponseEntity.ok(policyService.getPolicyByContact(request, id));
        } catch (Exception ex) {
            message.setMessage(ex.getMessage());
            return ResponseEntity.status(403).body(message);
        }
    }

    @GetMapping("/active-contact-ids")
    public ResponseEntity<?> getActivePolicyContactIds(HttpServletRequest request) {
        Message message = new Message();
        try {
            return ResponseEntity.ok(policyService.getActivePolicyContactIds(request));
        } catch (Exception ex) {
            message.setMessage(ex.getMessage());
            return ResponseEntity.status(403).body(message);
        }
    }

    @GetMapping("/reminders/expiring")
    public ResponseEntity<?> getPoliciesExpiringOn(
            HttpServletRequest request,
            @RequestParam LocalDate endDate) {
        try {
            return ResponseEntity.ok(policyService.getPoliciesExpiringOn(request, endDate));
        } catch (Exception ex) {
            Message message = new Message();
            message.setName("Error");
            message.setMessage(ex.getMessage());
            return ResponseEntity.status(403).body(message);
        }
    }

    @GetMapping("/reminders/expiring-count")
    public ResponseEntity<?> getExpiringPolicyCount(
            HttpServletRequest request,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        if (to.isBefore(from)) {
            return ResponseEntity.badRequest().body("The end date must not precede the start date.");
        }
        try {
            return ResponseEntity.ok(policyService.countPoliciesExpiringBetween(request, from, to));
        } catch (Exception ex) {
            Message message = new Message();
            message.setName("Error");
            message.setMessage(ex.getMessage());
            return ResponseEntity.status(403).body(message);
        }
    }

    @GetMapping("/dashboard-metrics")
    public ResponseEntity<?> getDashboardPolicyMetrics(
            HttpServletRequest request,
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            Message message = new Message();
            message.setName("Error");
            message.setMessage("The start date must not be after the end date");
            return ResponseEntity.badRequest().body(message);
        }
        try {
            return ResponseEntity.ok(policyService.getDashboardPolicyMetrics(request, from, to));
        } catch (Exception ex) {
            Message message = new Message();
            message.setName("Error");
            message.setMessage(ex.getMessage());
            return ResponseEntity.status(403).body(message);
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<PolicySearchResultDto>> searchPolicy(HttpServletRequest request,
            @RequestHeader MultiValueMap<String, String> headers,
            @RequestParam(required = false) String keyword) {
        List<PolicySearchResultDto> results = new ArrayList<>();
        try {
            results = policyService.searchPolicies(request, headers, keyword);
        } catch (Exception e) {
            logger.info("Error searching policies " + e.getMessage());
        }
        return ResponseEntity.ok(results);
    }
}