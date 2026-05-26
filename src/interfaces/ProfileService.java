package interfaces;

import java.util.UUID;

public interface ProfileService {
    void showProfile(UUID userUUID);
    void editProfile(UUID userId, String fieldName, String yangiMalumot);
}
