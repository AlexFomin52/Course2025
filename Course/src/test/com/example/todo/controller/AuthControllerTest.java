package com.example.todo.controller;

import com.example.todo.dto.LoginRequest;
import com.example.todo.model.User;
import com.example.todo.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletResponse;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private Model model;

    @Mock
    private HttpServletResponse response;

    @InjectMocks
    private AuthController authController;

    private MockHttpSession session;
    private User testUser;

    @BeforeEach
    void setUp() {
        session = new MockHttpSession();
        testUser = new User("testuser", "password");
        testUser.setId(1L);
    }

    @Test
    void whenHomeWithUserInSession_thenRedirectToLists() {
        // given
        session.setAttribute("user", testUser);

        // when
        String viewName = authController.home(session, model);

        // then
        assertThat(viewName).isEqualTo("redirect:/lists");
    }

    @Test
    void whenHomeWithoutUserInSession_thenRedirectToLogin() {
        // when
        String viewName = authController.home(session, model);

        // then
        assertThat(viewName).isEqualTo("redirect:/login");
    }

    @Test
    void whenLoginPage_thenReturnLoginView() {
        // when
        String viewName = authController.loginPage();

        // then
        assertThat(viewName).isEqualTo("login");
    }

    @Test
    void whenLoginWithValidCredentials_thenSetSessionAndRedirectToLists() {
        // given
        LoginRequest loginRequest = new LoginRequest("testuser", "password");
        when(userService.validateUser("testuser", "password")).thenReturn(true);
        when(userService.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        // when
        String viewName = authController.login(loginRequest, session, response, model);

        // then
        assertThat(viewName).isEqualTo("redirect:/lists");
        assertThat(session.getAttribute("user")).isEqualTo(testUser);
        verify(response).addCookie(any(Cookie.class));
    }

    @Test
    void whenLoginWithInvalidCredentials_thenReturnLoginWithError() {
        // given
        LoginRequest loginRequest = new LoginRequest("testuser", "wrongpassword");
        when(userService.validateUser("testuser", "wrongpassword")).thenReturn(false);

        // when
        String viewName = authController.login(loginRequest, session, response, model);

        // then
        assertThat(viewName).isEqualTo("login");
        verify(model).addAttribute("error", "Invalid username or password");
        verify(model).addAttribute(eq("loginRequest"), any(LoginRequest.class));
        assertThat(session.getAttribute("user")).isNull();
    }

    @Test
    void whenRegisterPage_thenReturnRegisterView() {
        // when
        String viewName = authController.registerPage(model);

        // then
        assertThat(viewName).isEqualTo("register");
        verify(model).addAttribute(eq("user"), any(User.class));
    }

    @Test
    void whenRegisterNewUser_thenRedirectToLoginWithSuccess() {
        // given
        User newUser = new User("newuser", "password");
        when(userService.register(any(User.class))).thenReturn(newUser);

        // when
        String viewName = authController.register(newUser, "password", model);

        // then
        assertThat(viewName).isEqualTo("login");
        verify(model).addAttribute("success", "Registration successful. Please login.");
        verify(model).addAttribute(eq("loginRequest"), any(LoginRequest.class));
        verify(userService).register(newUser);
    }

    @Test
    void whenRegisterWithPasswordMismatch_thenReturnRegisterWithError() {
        // given
        User newUser = new User("newuser", "password");

        // when
        String viewName = authController.register(newUser, "differentpassword", model);

        // then
        assertThat(viewName).isEqualTo("register");
        verify(model).addAttribute("error", "Passwords do not match");
        verify(model).addAttribute(eq("user"), any(User.class));
        verify(userService, never()).register(any(User.class));
    }

    @Test
    void whenRegisterWithShortPassword_thenReturnRegisterWithError() {
        // given
        User newUser = new User("newuser", "123");

        // when
        String viewName = authController.register(newUser, "123", model);

        // then
        assertThat(viewName).isEqualTo("register");
        verify(model).addAttribute("error", "Password must be at least 4 characters long");
        verify(model).addAttribute(eq("user"), any(User.class));
        verify(userService, never()).register(any(User.class));
    }

    @Test
    void whenRegisterWithExistingUsername_thenReturnRegisterWithError() {
        // given
        User newUser = new User("existinguser", "password");
        when(userService.register(any(User.class)))
            .thenThrow(new IllegalArgumentException("Username already exists"));

        // when
        String viewName = authController.register(newUser, "password", model);

        // then
        assertThat(viewName).isEqualTo("register");
        verify(model).addAttribute("error", "Username already exists");
        verify(model).addAttribute(eq("user"), any(User.class));
    }

    @Test
    void whenLogout_thenInvalidateSessionAndClearCookie() {
        // given
        session.setAttribute("user", testUser);

        // when
        String viewName = authController.logout(session, response);

        // then
        assertThat(viewName).isEqualTo("redirect:/login");
        assertThat(session.isInvalid()).isTrue();
        verify(response).addCookie(any(Cookie.class));
    }
}