package org.example.services;
import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.models.User;
import org.example.testutils.ReviewServiceTestUtils;
import org.json.JSONObject;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ProfileServiceTest {

    ProfileService mockedProfileService = mock(ProfileService.class);

    @Test
    public void testStoreUserReviews() {
        String testReviews = "[{\"id\":1,\"name\":\"Archer track\",\"username\":\"testUser\",\"stars\":3,\"image\":\"testimage.jpg\",\"text\":\"Some descriptive text\",\"track\":1,\"liked\":true,\"flagged\":false,\"hidden\":false}," +
                "{\"id\":2,\"name\":\"Archer track\",\"username\":\"testUser\",\"stars\":3,\"image\":\"testimage.jpg\",\"text\":\"Some descriptive text\",\"track\":1,\"liked\":true,\"flagged\":false,\"hidden\":true}]";

        User testUser = ReviewServiceTestUtils.defaultUser();

        SystemManager mockedSystemManager = mock(SystemManager.class);

        Mockito.when(mockedSystemManager.getUser()).thenReturn(testUser);

        try (MockedStatic<SupabaseAuthHelper> mockSupabaseAuthHelper = Mockito.mockStatic(SupabaseAuthHelper.class)) {

            mockSupabaseAuthHelper.when(() -> SupabaseAuthHelper.javaGetUserReviews(testUser.getId())).thenReturn(testReviews);

            Assertions.assertEquals(2, mockedProfileService.getUserReviews().size());
        }


    }

}
