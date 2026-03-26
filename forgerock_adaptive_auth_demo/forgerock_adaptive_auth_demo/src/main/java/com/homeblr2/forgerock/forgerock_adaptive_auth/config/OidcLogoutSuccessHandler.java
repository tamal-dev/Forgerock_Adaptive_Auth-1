package com.homeblr2.forgerock.forgerock_adaptive_auth.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizedClientRepository;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.web.util.UriComponentsBuilder;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Custom OIDC Logout Success Handler
 *
 * This handler redirects the user to the OpenAM end_session_endpoint after logout,
 * ensuring complete session cleanup at both the application and OpenAM levels.
 */
public class OidcLogoutSuccessHandler implements LogoutSuccessHandler {

    private final ClientRegistrationRepository clientRegistrationRepository;
    private final OAuth2AuthorizedClientRepository authorizedClientRepository;

    public OidcLogoutSuccessHandler(ClientRegistrationRepository clientRegistrationRepository,
                                    OAuth2AuthorizedClientRepository authorizedClientRepository) {
        this.clientRegistrationRepository = clientRegistrationRepository;
        this.authorizedClientRepository = authorizedClientRepository;
    }

    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response,
                               Authentication authentication) throws IOException, ServletException {

        String idTokenHint = null;

        // Retrieve the raw signed JWT ID token using the OidcUser API.
        // OidcUser.getIdToken().getTokenValue() is the correct Spring Security
        // method - it returns the full JWT string (xxxxx.yyyyy.zzzzz) as issued
        // by OpenAM, which is what end_session_endpoint requires as id_token_hint.
        if (authentication instanceof OAuth2AuthenticationToken) {
            OAuth2AuthenticationToken oauth2Token = (OAuth2AuthenticationToken) authentication;
            if (oauth2Token.getPrincipal() instanceof OidcUser) {
                OidcUser oidcUser = (OidcUser) oauth2Token.getPrincipal();
                idTokenHint = oidcUser.getIdToken().getTokenValue();
            }
        }

        // Get the OpenAM client registration
        ClientRegistration clientRegistration = this.clientRegistrationRepository.findByRegistrationId("openam");

        if (clientRegistration != null && clientRegistration.getProviderDetails().getConfigurationMetadata() != null) {
            // Get the end_session_endpoint from OIDC discovery
            String endSessionEndpoint = (String) clientRegistration.getProviderDetails()
                .getConfigurationMetadata().get("end_session_endpoint");

            if (endSessionEndpoint != null) {
                // Build the logout URL with id_token_hint and post_logout_redirect_uri
                UriComponentsBuilder logoutUrlBuilder = UriComponentsBuilder.fromUriString(endSessionEndpoint)
                    .queryParam("post_logout_redirect_uri", getPostLogoutRedirectUri(request));

                // Add id_token_hint if available
                if (idTokenHint != null && !idTokenHint.isEmpty()) {
                    logoutUrlBuilder.queryParam("id_token_hint", idTokenHint);
                }

                String logoutUrl = logoutUrlBuilder.toUriString();

                // Redirect to OpenAM logout endpoint
                response.sendRedirect(logoutUrl);
                return;
            }
        }

        // Fallback if OIDC discovery fails
        String fallbackLogoutUrl = "https://openam73oel79.homeblr2.com:8181/openam/oauth2/connect/endSession"
            + "?post_logout_redirect_uri=" + getPostLogoutRedirectUri(request);

        if (idTokenHint != null && !idTokenHint.isEmpty()) {
            fallbackLogoutUrl = "https://openam73oel79.homeblr2.com:8181/openam/oauth2/connect/endSession"
                + "?id_token_hint=" + idTokenHint
                + "&post_logout_redirect_uri=" + getPostLogoutRedirectUri(request);
        }

        response.sendRedirect(fallbackLogoutUrl);
    }

    /**
     * Get the post-logout redirect URI
     */
    private String getPostLogoutRedirectUri(HttpServletRequest request) {
        return UriComponentsBuilder.fromHttpUrl(getBaseUrl(request))
            .path("/login")
            .encode()
            .build()
            .toUriString();
    }

    /**
     * Get the base URL of the application
     */
    private String getBaseUrl(HttpServletRequest request) {
        String scheme = request.getScheme();
        String serverName = request.getServerName();
        int serverPort = request.getServerPort();

        // Build base URL: scheme://host:port
        StringBuilder url = new StringBuilder();
        url.append(scheme).append("://").append(serverName);

        // Add port if not default
        if ((scheme.equals("https") && serverPort != 443) ||
            (scheme.equals("http") && serverPort != 80)) {
            url.append(":").append(serverPort);
        }

        return url.toString();
    }
}








