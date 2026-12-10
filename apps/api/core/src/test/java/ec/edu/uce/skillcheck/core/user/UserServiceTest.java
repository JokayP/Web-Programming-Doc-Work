package ec.edu.uce.skillcheck.core.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class UserServiceTest {

    private final UserEntitlementRepository entitlements = mock(UserEntitlementRepository.class);
    private final UserPreferencesRepository preferences = mock(UserPreferencesRepository.class);
    private final UserService service = new UserService(entitlements, preferences);

    @Test
    void createsDefaultRowsOnFirstAccess() {
        when(entitlements.findById("user-1")).thenReturn(Optional.empty());
        when(entitlements.save(any(UserEntitlement.class))).thenAnswer(i -> i.getArgument(0));
        when(preferences.findById("user-1")).thenReturn(Optional.empty());
        when(preferences.save(any(UserPreferences.class))).thenAnswer(i -> i.getArgument(0));

        MeResponse response = service.getMe("user-1", "learner@skillcheck.test", "Learner", List.of("USER"));

        assertThat(response.entitlement()).isEqualTo("FREE");
        assertThat(response.preferences().preferredLanguage()).isEqualTo("ES");
        assertThat(response.preferences().audioRetentionDays()).isEqualTo(7);
        assertThat(response.preferences().weeklyReportOptIn()).isFalse();
        verify(entitlements).save(any(UserEntitlement.class));
        verify(preferences).save(any(UserPreferences.class));
    }

    @Test
    void secondAccessDoesNotDuplicateRows() {
        UserEntitlement entitlement = new UserEntitlement("user-1");
        UserPreferences userPreferences = new UserPreferences("user-1");
        when(entitlements.findById("user-1")).thenReturn(Optional.of(entitlement));
        when(preferences.findById("user-1")).thenReturn(Optional.of(userPreferences));

        service.getMe("user-1", "learner@skillcheck.test", "Learner", List.of("USER"));

        verify(entitlements, never()).save(any(UserEntitlement.class));
        verify(preferences, never()).save(any(UserPreferences.class));
    }

    @Test
    void updatesPreferencesForExistingUser() {
        UserPreferences userPreferences = new UserPreferences("user-1");
        when(entitlements.findById("user-1")).thenReturn(Optional.of(new UserEntitlement("user-1")));
        when(preferences.findById("user-1")).thenReturn(Optional.of(userPreferences));
        when(preferences.save(userPreferences)).thenReturn(userPreferences);

        MeResponse response = service.updatePreferences(
                "user-1", "learner@skillcheck.test", "Learner", List.of("USER"),
                new UserPreferencesRequest("EN", 14, true));

        assertThat(response.preferences().preferredLanguage()).isEqualTo("EN");
        assertThat(response.preferences().audioRetentionDays()).isEqualTo(14);
        assertThat(response.preferences().weeklyReportOptIn()).isTrue();
    }
}
