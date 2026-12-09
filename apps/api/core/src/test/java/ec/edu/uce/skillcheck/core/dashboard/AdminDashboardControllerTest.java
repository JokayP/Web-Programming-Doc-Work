package ec.edu.uce.skillcheck.core.dashboard;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AdminDashboardController.class)
class AdminDashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DashboardService dashboardService;

    @Test
    void returnsOnlyAggregates() throws Exception {
        given(dashboardService.adminSummary()).willReturn(new AdminDashboardSummaryResponse(
                7,
                31,
                Map.of("SCORED", 25, "FAILED", 6),
                Map.of("ES", 68.2)));

        mockMvc.perform(get("/api/v1/admin/dashboard/summary").principal(() -> "admin-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usersTotal").value(7))
                .andExpect(jsonPath("$.attemptsTotal").value(31))
                .andExpect(jsonPath("$.attemptsByStatus.SCORED").value(25))
                .andExpect(jsonPath("$.avgScoreByLanguage.ES").value(68.2))
                .andExpect(jsonPath("$.transcript").doesNotExist())
                .andExpect(jsonPath("$.audioObjectKey").doesNotExist());

        verify(dashboardService).adminSummary();
    }
}
