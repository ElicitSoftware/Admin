package com.elicitsoftware.admin.flow;

/*-
 * ***LICENSE_START***
 * Elicit Admin
 * %%
 * Copyright (C) 2025 - 2026 Elicit Software LLC
 * %%
 * PolyForm Noncommercial License 1.0.0
 * <https://polyformproject.org/licenses/noncommercial/1.0.0>
 * ***LICENSE_END***
 */


import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import com.elicitsoftware.security.ProxyHeader;
import com.elicitsoftware.security.ProxySignOutResource;
import com.vaadin.flow.server.VaadinSession;
import jakarta.inject.Inject;
import jakarta.annotation.security.PermitAll;

/**
 * A specialized logout view that facilitates OIDC-based authentication logout flow.
 * This view serves as an intermediary component in the Quarkus OIDC integration
 * and is not directly displayed to users during normal operation.
 * 
 * <p>The primary purpose of this view is to handle user logout by properly
 * terminating both the Vaadin session and the OIDC authentication session.
 * When users navigate to this view, it automatically initiates the logout
 * process and redirects them appropriately.</p>
 * 
 * <p>Key characteristics:</p>
 * <ul>
 *   <li>Acts as a dummy view that is never actually shown to users</li>
 *   <li>Handles session termination for both Vaadin and OIDC</li>
 *   <li>Coordinates logout with the OIDC provider</li>
 *   <li>Accessible to all users (no authentication required)</li>
 * </ul>
 * 
 * <p>The logout process follows these steps:</p>
 * <ol>
 *   <li>User navigates to the logout URL or clicks a logout link</li>
 *   <li>This view closes the Vaadin session</li>
 *   <li>Browser is redirected to the OIDC logout endpoint</li>
 *   <li>OIDC provider handles session termination and may redirect back</li>
 *   <li>User is ultimately forwarded to the application root</li>
 * </ol>
 * 
 * @author Elicit Software
 * @see VaadinSession
 */
@Route("logout")
@PermitAll
public class LogoutView extends VerticalLayout implements BeforeEnterObserver {

    /** Sign-in through a trusted proxy (UC-033); null when the view is built outside CDI. */
    @Inject
    ProxyHeader proxyHeader;

    /**
     * Constructs a new LogoutView.
     * 
     * <p>Initializes the view with a simple logout message. However, this content
     * is typically never displayed to users as the view immediately processes
     * the logout sequence in the {@link #beforeEnter(BeforeEnterEvent)} method.</p>
     * 
     * <p>The message "Admin Logout :-)" serves as a placeholder and debugging aid
     * to identify this view during development, though users will not see it
     * due to immediate redirects.</p>
     */
    public LogoutView() {
        add(getTranslation("logoutView.signingOut"));
    }

    /**
     * Handles the logout process by terminating sessions and redirecting the user.
     * 
     * <p>This method is called before the user enters this view and serves as the core
     * functionality for the logout process. It performs the following sequence:</p>
     * 
     * <ol>
     *   <li><strong>Close Vaadin Session:</strong> Terminates the current Vaadin session,
     *       which invalidates server-side state and removes user data</li>
     *   <li><strong>OIDC Logout Redirect:</strong> Redirects the browser to the "/logout"
     *       endpoint, which is handled by the Quarkus OIDC extension to properly
     *       terminate the OIDC authentication session</li>
     *   <li><strong>Fallback Navigation:</strong> Forwards to the application root "/"
     *       as a fallback destination</li>
     * </ol>
     * 
     * <p>The combination of closing the Vaadin session and redirecting to the OIDC
     * logout endpoint ensures that both client-side and server-side authentication
     * state is properly cleaned up. This prevents security issues and ensures that
     * subsequent access attempts require fresh authentication.</p>
     * 
     * <p><strong>Note:</strong> The order of operations is important - the Vaadin session
     * is closed first to ensure proper cleanup, then the OIDC logout is initiated
     * through the browser redirect.</p>
     * 
     * @param event the BeforeEnterEvent containing navigation information
     * @see BeforeEnterObserver#beforeEnter(BeforeEnterEvent)
     * @see VaadinSession#close()
     */
    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (proxyHeader != null && proxyHeader.isEnabled()) {
            // UC-033 A4: there is no identity provider to sign out of, and the proxy in front keeps
            // sending its header; the sign-out page marks this browser so that header is ignored,
            // or hands over to the gatekeeper's own sign-out.
            VaadinSession.getCurrent().close();
            com.vaadin.flow.component.UI.getCurrent().getPage().setLocation(ProxySignOutResource.SIGN_OUT_PATH);
            return;
        }
        VaadinSession.getCurrent().close();
        // setLocation already triggers a full browser navigation away from this view,
        // so no event.forwardTo(...) is needed (or reachable) afterward.
        com.vaadin.flow.component.UI.getCurrent().getPage().setLocation("/logout");
    }
}
