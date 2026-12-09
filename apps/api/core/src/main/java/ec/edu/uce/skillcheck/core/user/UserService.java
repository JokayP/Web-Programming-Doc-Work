package ec.edu.uce.skillcheck.core.user;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reads and writes the profile of the authenticated Keycloak subject.
 *
 * <p>The entitlement and preference rows are created on first access so the endpoint is
 * idempotent: calling {@code GET /me} twice leaves exactly one row per table.</p>
 */
@Service
public class UserService {

    private final UserEntitlementRepository entitlementRepository;
    private final UserPreferencesRepository preferencesRepository;

    public UserService(
            UserEntitlementRepository entitlementRepository,
            UserPreferencesRepository preferencesRepository) {
        this.entitlementRepository = entitlementRepository;
        this.preferencesRepository = preferencesRepository;
    }

    @Transactional
    public MeResponse getMe(String userId, String email, String displayName, List<String> roles) {
        UserEntitlement entitlement = entitlementRepository.findById(userId)
                .orElseGet(() -> entitlementRepository.save(new UserEntitlement(userId)));
        UserPreferences preferences = preferencesRepository.findById(userId)
                .orElseGet(() -> preferencesRepository.save(new UserPreferences(userId)));

        return new MeResponse(
                userId,
                email,
                displayName,
                roles,
                entitlement.getPlan().name(),
                new MeResponse.Preferences(
                        preferences.getPreferredLanguage(),
                        preferences.getAudioRetentionDays(),
                        preferences.isWeeklyReportOptIn()));
    }

    @Transactional
    public MeResponse updatePreferences(
            String userId,
            String email,
            String displayName,
            List<String> roles,
            UserPreferencesRequest request) {
        MeResponse current = getMe(userId, email, displayName, roles);

        UserPreferences preferences = preferencesRepository.findById(userId)
                .orElseThrow();
        preferences.update(
                request.preferredLanguage(),
                request.audioRetentionDays(),
                request.weeklyReportOptIn());
        preferencesRepository.save(preferences);

        return new MeResponse(
                current.id(),
                current.email(),
                current.displayName(),
                current.roles(),
                current.entitlement(),
                new MeResponse.Preferences(
                        preferences.getPreferredLanguage(),
                        preferences.getAudioRetentionDays(),
                        preferences.isWeeklyReportOptIn()));
    }
}
